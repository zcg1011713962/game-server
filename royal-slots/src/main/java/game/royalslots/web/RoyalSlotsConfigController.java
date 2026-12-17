package game.royalslots.web;

import game.common.protocol.ServerMsg;
import game.royalslots.service.RoyalSlotsConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/slots/royal")
public class RoyalSlotsConfigController {
    private final RoyalSlotsConfigService configService;

    public RoyalSlotsConfigController(RoyalSlotsConfigService configService) {
        this.configService = configService;
    }

    @GetMapping("/paytable")
    public ServerMsg paytable() {
        try {
            return ServerMsg.ok(configService.paytable());
        } catch (RuntimeException exception) {
            log.error("Failed to load Royal Slots paytable", exception);
            return ServerMsg.error(1003, "Game configuration is unavailable");
        }
    }
}
