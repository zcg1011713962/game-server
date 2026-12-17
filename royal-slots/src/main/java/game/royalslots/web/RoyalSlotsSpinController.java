package game.royalslots.web;

import game.common.context.UserContext;
import game.common.protocol.ServerMsg;
import game.royalslots.service.RoyalSlotsSpinService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/slots/royal")
public class RoyalSlotsSpinController {
    private final RoyalSlotsSpinService spins;

    public RoyalSlotsSpinController(RoyalSlotsSpinService spins) { this.spins = spins; }

    @PostMapping("/spin")
    public ServerMsg spin(@RequestBody SpinRequest request) {
        try {
            var result = spins.spin(UserContext.getUserId(), request);
            if (Integer.valueOf(2).equals(result.get("status"))) return ServerMsg.error(6002, "Insufficient coins");
            return ServerMsg.ok(result);
        } catch (IllegalArgumentException exception) {
            return ServerMsg.error(1001, exception.getMessage());
        } catch (RuntimeException exception) {
            log.error("Royal Slots spin failed", exception);
            return ServerMsg.error(1003, "Spin is temporarily unavailable");
        }
    }

    @GetMapping("/spin/{requestId}")
    public ServerMsg round(@PathVariable("requestId") String requestId) {
        try {
            return ServerMsg.ok(spins.getRound(UserContext.getUserId(), requestId));
        } catch (IllegalArgumentException exception) {
            return ServerMsg.error(1001, exception.getMessage());
        } catch (RuntimeException exception) {
            log.error("Royal Slots round lookup failed", exception);
            return ServerMsg.error(1003, "Spin is temporarily unavailable");
        }
    }

    @GetMapping("/state")
    public ServerMsg state() {
        try {
            return ServerMsg.ok(spins.state(UserContext.getUserId()));
        } catch (RuntimeException exception) {
            log.error("Royal Slots state failed", exception);
            return ServerMsg.error(1003, "Game state is temporarily unavailable");
        }
    }

    @GetMapping("/history")
    public ServerMsg history(@RequestParam(value = "current", defaultValue = "1") int current,
                             @RequestParam(value = "size", defaultValue = "20") int size) {
        try {
            return ServerMsg.ok(spins.history(UserContext.getUserId(), current, size));
        } catch (IllegalArgumentException exception) {
            return ServerMsg.error(1001, exception.getMessage());
        } catch (RuntimeException exception) {
            log.error("Royal Slots history failed", exception);
            return ServerMsg.error(1003, "Spin history is temporarily unavailable");
        }
    }
}
