package game.hall.asset;

import game.hall.service.impl.WithdrawalStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HallAssetTaskCompletionService {
    private final HallAssetTaskMapper taskMapper;
    private final WithdrawalOrderStatusMapper withdrawalMapper;

    public HallAssetTaskCompletionService(HallAssetTaskMapper taskMapper,
                                          WithdrawalOrderStatusMapper withdrawalMapper) {
        this.taskMapper = taskMapper;
        this.withdrawalMapper = withdrawalMapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(HallAssetTask task) {
        if (task.getBizType() == HallAssetBizType.WITHDRAWAL.code()) {
            withdrawalMapper.markReserved(Long.valueOf(task.getBizId()),
                    WithdrawalStatus.PENDING_ASSET.getCode(), WithdrawalStatus.PENDING_REVIEW.getCode());
        }
        taskMapper.complete(task.getId());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void insufficient(HallAssetTask task) {
        if (task.getBizType() == HallAssetBizType.WITHDRAWAL.code()) {
            withdrawalMapper.markFailed(Long.valueOf(task.getBizId()),
                    WithdrawalStatus.PENDING_ASSET.getCode(), WithdrawalStatus.FAILED.getCode());
        }
        taskMapper.fail(task.getId(), "Insufficient coins");
    }
}
