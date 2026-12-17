package game.asset.service.impl;

import game.asset.api.BalanceResponse;
import game.asset.api.SettleRequest;
import game.asset.api.SettleResponse;
import game.asset.mapper.AssetMapper;
import game.asset.model.AssetOperation;
import game.asset.model.AssetBizType;
import game.asset.service.AssetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetServiceImpl implements AssetService {
    private final AssetMapper mapper;

    public AssetServiceImpl(AssetMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public BalanceResponse balance(Long userId) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("Invalid user ID");
        Long balance = mapper.balance(userId);
        if (balance == null) throw new IllegalArgumentException("User does not exist");
        return new BalanceResponse(userId, balance);
    }

    @Override
    @Transactional
    public SettleResponse settle(SettleRequest request) {
        if (request == null || request.userId() == null || request.userId() <= 0
                || request.bizType() == null || !AssetBizType.valid(request.bizType())
                || request.bizId() == null || request.bizId().isBlank() || request.bizId().length() > 128
                || request.debit() == null || request.debit() < 0
                || request.credit() == null || request.credit() < 0
                || (request.debit() == 0 && request.credit() == 0)) {
            throw new IllegalArgumentException("Invalid asset operation");
        }
        Long balance = mapper.lockBalance(request.userId());
        if (balance == null) throw new IllegalArgumentException("User does not exist");
        AssetOperation existing = mapper.findOperation(request.bizType(), request.bizId());
        if (existing != null) {
            if (!existing.getUserId().equals(request.userId())
                    || !existing.getDebit().equals(request.debit())
                    || !existing.getCredit().equals(request.credit())) {
                throw new IllegalStateException("Idempotency key conflict");
            }
            return new SettleResponse(request.userId(), existing.getBalanceAfter(),
                    existing.getDebit(), existing.getCredit(), true);
        }
        if (balance < request.debit()) throw new IllegalStateException("Insufficient coins");
        long after;
        try {
            after = Math.addExact(Math.subtractExact(balance, request.debit()), request.credit());
        } catch (ArithmeticException ex) {
            throw new IllegalStateException("Coin balance overflow");
        }
        if (mapper.setBalance(request.userId(), after) != 1) throw new IllegalStateException("Balance update failed");
        AssetOperation operation = new AssetOperation();
        operation.setUserId(request.userId());
        operation.setBizType(request.bizType());
        operation.setBizId(request.bizId());
        operation.setDebit(request.debit());
        operation.setCredit(request.credit());
        operation.setBalanceAfter(after);
        mapper.insertOperation(operation);
        return new SettleResponse(request.userId(), after, request.debit(), request.credit(), false);
    }
}