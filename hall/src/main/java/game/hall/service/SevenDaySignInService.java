package game.hall.service;

import java.util.Map;

public interface SevenDaySignInService {
    Map<String, Object> getStatus(Long userId, Long activityId);

    Map<String, Object> claim(Long userId, Long activityId);
}
