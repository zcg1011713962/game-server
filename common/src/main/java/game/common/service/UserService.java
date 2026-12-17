package game.common.service;

import game.common.entity.User;

public interface UserService {
    User getUserById(Long userId);

    Long changeRoomCard(Long userId, long change);

    void refreshUserCache(Long userId);


}
