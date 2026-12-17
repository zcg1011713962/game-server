package game.hall.web;

import game.common.constant.ErrorCode;
import game.common.context.UserContext;
import game.common.protocol.ServerMsg;
import game.hall.exception.HallException;
import game.hall.service.HallMailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Supplier;

@RestController
@RequestMapping("/api/mail")
public class MailController {
    @Autowired private HallMailService mailService;

    @GetMapping("/summary")
    public ServerMsg summary() {
        return respond(() -> mailService.summary(UserContext.getUserId()));
    }

    @GetMapping("/list")
    public ServerMsg list(@RequestParam(name = "category", defaultValue = "1") Integer category,
                          @RequestParam(name = "page", defaultValue = "1") Integer page,
                          @RequestParam(name = "size", defaultValue = "20") Integer size,
                          @RequestParam(name = "language", defaultValue = "zh-CN") String language) {
        return respond(() -> mailService.page(UserContext.getUserId(), category, page, size, language));
    }

    @GetMapping("/{mailId}")
    public ServerMsg detail(@PathVariable("mailId") Long mailId,
                            @RequestParam(name = "language", defaultValue = "zh-CN") String language) {
        return respond(() -> mailService.detail(UserContext.getUserId(), mailId, language));
    }

    @PostMapping("/{mailId}/claim")
    public ServerMsg claim(@PathVariable("mailId") Long mailId) {
        return respond(() -> mailService.claim(UserContext.getUserId(), mailId));
    }

    @PostMapping("/claim-all")
    public ServerMsg claimAll() {
        return respond(() -> mailService.claimAll(UserContext.getUserId()));
    }

    @PostMapping("/delete-read")
    public ServerMsg deleteRead(@RequestParam(name = "category", defaultValue = "1") Integer category) {
        return respond(() -> mailService.delete(UserContext.getUserId(), category, true));
    }

    @PostMapping("/delete-all")
    public ServerMsg deleteAll(@RequestParam(name = "category", defaultValue = "1") Integer category) {
        return respond(() -> mailService.delete(UserContext.getUserId(), category, false));
    }

    private ServerMsg respond(Supplier<Object> action) {
        if (UserContext.getUserId() == null) return ServerMsg.error(ErrorCode.TOKEN_INVALID);
        try {
            return ServerMsg.ok(action.get());
        } catch (HallException ex) {
            return ServerMsg.error(ex.getCode(), ex.getMessage());
        }
    }
}
