package game.hall.web;

import game.common.constant.ErrorCode;
import game.common.context.UserContext;
import game.common.protocol.ServerMsg;
import game.hall.entity.req.WithdrawalCreateReq;
import game.hall.entity.req.WithdrawalHistoryReq;
import game.hall.entity.req.WithdrawalQuoteReq;
import game.hall.exception.HallException;
import game.hall.mybatis.domain.DbHallWithdrawalOrder;
import game.hall.service.HallWithdrawalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/withdrawal")
public class WithdrawalController {
    private final HallWithdrawalService service;

    public WithdrawalController(HallWithdrawalService service) {
        this.service = service;
    }

    @PostMapping("/config")
    public ServerMsg config() {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        try {
            return ServerMsg.ok(service.getConfig(userId));
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Get withdrawal config failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }

    @PostMapping("/quote")
    public ServerMsg quote(@RequestBody WithdrawalQuoteReq req) {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        if (req == null) return ServerMsg.error(ErrorCode.PARAM_ERROR);
        try {
            return ServerMsg.ok(service.quote(userId, req.getCoins(), req.getAddress()));
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Quote withdrawal failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }

    @PostMapping("/create")
    public ServerMsg create(@RequestBody WithdrawalCreateReq req) {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        if (req == null) return ServerMsg.error(ErrorCode.PARAM_ERROR);
        try {
            return ServerMsg.ok(toResponse(service.create(userId, req.getRequestId(), req.getCoins(), req.getAddress())));
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Create withdrawal failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }

    @PostMapping("/history")
    public ServerMsg history(@RequestBody(required = false) WithdrawalHistoryReq req) {
        Long userId = UserContext.getUserId();
        if (userId == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        try {
            return ServerMsg.ok(service.history(userId, req == null ? null : req.getPage())
                    .stream().map(this::toResponse).toList());
        } catch (HallException e) {
            return ServerMsg.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Get withdrawal history failed, userId={}", userId, e);
            return ServerMsg.error(ErrorCode.SYSTEM_ERROR);
        }
    }

    private Map<String, Object> toResponse(DbHallWithdrawalOrder order) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", order.getId());
        result.put("coins", order.getCoins());
        result.put("grossUsdt", order.getGrossUsdt().toPlainString());
        result.put("feeUsdt", order.getFeeUsdt().toPlainString());
        result.put("netUsdt", order.getNetUsdt().toPlainString());
        result.put("address", order.getToAddress());
        result.put("network", "USDT-TRC20");
        result.put("status", order.getStatus());
        result.put("reviewRemark", order.getReviewRemark());
        result.put("createdAt", order.getCreatedAt());
        result.put("updatedAt", order.getUpdatedAt());
        return result;
    }
}
