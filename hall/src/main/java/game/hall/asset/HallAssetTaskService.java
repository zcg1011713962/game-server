package game.hall.asset;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class HallAssetTaskService {
    private final HallAssetTaskMapper mapper;
    private final HallAssetTaskProcessor processor;

    public HallAssetTaskService(HallAssetTaskMapper mapper, HallAssetTaskProcessor processor) {
        this.mapper = mapper;
        this.processor = processor;
    }

    public void enqueue(Long userId, HallAssetBizType type, String bizId, long debit, long credit) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Asset task requires a database transaction");
        }
        if (userId == null || type == null || bizId == null || bizId.isBlank()
                || debit < 0 || credit < 0 || (debit == 0 && credit == 0)) {
            throw new IllegalArgumentException("Invalid asset task");
        }
        HallAssetTask task = new HallAssetTask();
        task.setUserId(userId);
        task.setBizType(type.code());
        task.setBizId(bizId);
        task.setDebit(debit);
        task.setCredit(credit);
        mapper.insert(task);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { processor.process(task.getId()); }
        });
    }
}
