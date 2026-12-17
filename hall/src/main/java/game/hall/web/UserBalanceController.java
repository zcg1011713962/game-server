package game.hall.web;

import game.common.constant.ErrorCode;
import game.common.context.UserContext;
import game.common.entity.User;
import game.common.protocol.ServerMsg;
import game.common.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserBalanceController {
    private final UserService userService;

    public UserBalanceController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/balance")
    public ServerMsg balance() {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        User user = userService.getUserById(userId);
        if (user == null) return ServerMsg.error(ErrorCode.PARAM_ERROR);
        return ServerMsg.ok(Map.of("gold", user.getGold()));
    }
}