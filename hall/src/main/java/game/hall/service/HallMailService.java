package game.hall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import game.hall.entity.res.MailClaimVO;
import game.hall.entity.res.MailSummaryVO;
import game.hall.entity.res.MailVO;

public interface HallMailService {
    MailSummaryVO summary(Long userId);
    IPage<MailVO> page(Long userId, Integer category, Integer page, Integer size, String language);
    MailVO detail(Long userId, Long mailId, String language);
    MailClaimVO claim(Long userId, Long mailId);
    MailClaimVO claimAll(Long userId);
    int delete(Long userId, Integer category, boolean readOnly);
}
