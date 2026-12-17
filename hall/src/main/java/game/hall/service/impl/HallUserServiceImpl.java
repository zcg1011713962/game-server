package game.hall.service.impl;

import game.common.constant.PropCodeEnum;
import game.common.entity.User;
import game.common.service.RedisUserService;
import game.common.service.UserService;
import game.hall.mybatis.domain.DbUser;
import game.hall.mybatis.service.DbUserService;
import game.hall.service.UserBagService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class HallUserServiceImpl implements UserService {

    @Autowired
    private DbUserService dbUserService;

    @Autowired
    private UserBagService userBagService;

    @Autowired
    private RedisUserService redisUserService;

    @Override
    public User getUserById(Long userId) {
        long roomCard = userBagService.getPropCount(userId, PropCodeEnum.ROOM_CARD.getCode());
        DbUser dbUser = dbUserService.getById(userId);

        if (dbUser == null) {
            return null;
        }

        User user = convertToUser(dbUser);
        user.setRoomCard(roomCard);
        redisUserService.saveUser(user);
        return user;
    }

    @Override
    public void refreshUserCache(Long userId) {
        DbUser dbUser = dbUserService.getById(userId);

        if (dbUser == null) {
            return;
        }

        User user = convertToUser(dbUser);

        long roomCard = userBagService.getPropCount(
                userId,
                PropCodeEnum.ROOM_CARD.getCode()
        );

        user.setRoomCard(roomCard);

        redisUserService.saveUser(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long changeRoomCard(Long userId, long change) {
        if (userId == null || change == 0) {
            throw new RuntimeException("房卡变更参数错误");
        }

        long oldCount = userBagService.getPropCount(userId, PropCodeEnum.ROOM_CARD.getCode());
        long newCount = oldCount + change;

        if (newCount < 0) {
            throw new RuntimeException("房卡不足");
        }
        userBagService.changeProp(userId, PropCodeEnum.ROOM_CARD.getCode(), change);
        refreshUserCache(userId);
        return newCount;
    }

    private User convertToUser(DbUser dbUser) {
        User user = new User();
        BeanUtils.copyProperties(dbUser, user);
        return user;
    }

}
