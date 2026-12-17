package game.hall.service;

import game.hall.mybatis.domain.DbHallWithdrawalOrder;

import java.util.List;
import java.util.Map;

public interface HallWithdrawalService {
    Map<String, Object> getConfig(Long userId);
    Map<String, Object> quote(Long userId, Long coins, String address);
    DbHallWithdrawalOrder create(Long userId, String requestId, Long coins, String address);
    List<DbHallWithdrawalOrder> history(Long userId, Integer page);
}
