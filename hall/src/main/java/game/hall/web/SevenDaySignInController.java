package game.hall.web;

import game.common.constant.ErrorCode;
import game.common.context.UserContext;
import game.common.protocol.ServerMsg;
import game.hall.entity.req.ActivitySignInReq;
import game.hall.exception.HallException;
import game.hall.service.SevenDaySignInService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/activity/sign-in")
public class SevenDaySignInController {
    @Autowired
    private SevenDaySignInService signInService;

    @PostMapping("/status")
    public ServerMsg status(@RequestBody(required = false) ActivitySignInReq request) {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        try {
            return ServerMsg.ok(signInService.getStatus(userId, request == null ? null : request.getActivityId()));
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Get sign-in status failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }

    @PostMapping("/claim")
    public ServerMsg claim(@RequestBody ActivitySignInReq request) {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        try {
            return ServerMsg.ok(signInService.claim(userId, request == null ? null : request.getActivityId()));
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Claim sign-in reward failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }
}
