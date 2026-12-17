package game.hall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import game.common.service.UserService;
import game.hall.asset.HallAssetBizType;
import game.hall.asset.HallAssetTaskService;
import game.hall.entity.res.MailClaimVO;
import game.hall.entity.res.MailSummaryVO;
import game.hall.entity.res.MailVO;
import game.hall.exception.HallException;
import game.hall.mybatis.domain.DbMail;
import game.hall.mybatis.domain.DbMailUserState;
import game.hall.mybatis.mapper.DbMailMapper;
import game.hall.mybatis.mapper.DbMailUserStateMapper;
import game.hall.service.HallMailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class HallMailServiceImpl implements HallMailService {
    private static final int INBOX = 1;
    private static final int SYSTEM = 2;
    private static final int PERSONAL = 1;
    private static final int ACTIVE = 1;
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired private DbMailMapper mailMapper;
    @Autowired private DbMailUserStateMapper stateMapper;
    @Autowired private UserService userService;
    @Autowired private HallAssetTaskService assetTaskService;

    @Override
    public MailSummaryVO summary(Long userId) {
        Date now = new Date();
        MailSummaryVO vo = new MailSummaryVO();
        vo.setInboxCount(mailMapper.countVisible(userId, INBOX, now));
        vo.setSystemCount(mailMapper.countVisible(userId, SYSTEM, now));
        vo.setUnreadCount(mailMapper.countUnread(userId, now));
        vo.setUnclaimedCount(mailMapper.countUnclaimed(userId, now));
        vo.setRedDot(vo.getUnreadCount() > 0 || vo.getUnclaimedCount() > 0);
        return vo;
    }

    @Override
    public IPage<MailVO> page(Long userId, Integer category, Integer page, Integer size, String language) {
        int selectedCategory = checkCategory(category);
        int pageNumber = page == null ? 1 : Math.max(1, page);
        int pageSize = size == null ? 20 : Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        Date now = new Date();
        long total = mailMapper.countVisible(userId, selectedCategory, now);
        long offset = ((long) pageNumber - 1) * pageSize;
        List<DbMail> mails = offset >= total ? new ArrayList<>()
                : mailMapper.pageVisible(userId, selectedCategory, now, offset, pageSize);
        Map<Long, DbMailUserState> states = states(userId, mails);
        Page<MailVO> result = new Page<>(pageNumber, pageSize, total);
        result.setRecords(mails.stream().map(mail -> convert(mail, states.get(mail.getId()), language, false))
                .collect(Collectors.toList()));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MailVO detail(Long userId, Long mailId, String language) {
        DbMail mail = visible(userId, mailId);
        lockUser(userId);
        DbMailUserState state = lockedState(userId, mailId);
        if (state.getDeletedAt() != null) throw new HallException("Mail was deleted");
        if (state.getReadAt() == null) {
            state.setReadAt(new Date());
            stateMapper.updateById(state);
        }
        return convert(mail, state, language, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MailClaimVO claim(Long userId, Long mailId) {
        DbMail mail = visible(userId, mailId);
        lockUser(userId);
        long coins = claimLocked(userId, mail);
        return claimResult(coins > 0 ? 1L : 0L, coins, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MailClaimVO claimAll(Long userId) {
        lockUser(userId);
        List<DbMail> mails = mailMapper.listClaimable(userId, new Date());
        long count = 0;
        long coins = 0;
        for (DbMail mail : mails) {
            long received = claimLocked(userId, mail);
            if (received > 0) {
                count++;
                coins = Math.addExact(coins, received);
            }
        }
        return claimResult(count, coins, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long userId, Integer category, boolean readOnly) {
        int selectedCategory = checkCategory(category);
        lockUser(userId);
        List<DbMail> mails = mailMapper.listDeletable(userId, selectedCategory, readOnly, new Date());
        int deleted = 0;
        for (DbMail mail : mails) {
            DbMailUserState state = lockedState(userId, mail.getId());
            if (state.getDeletedAt() != null || (readOnly && state.getReadAt() == null)
                    || (mail.getRewardCoins() > 0 && state.getClaimedAt() == null)) continue;
            state.setDeletedAt(new Date());
            stateMapper.updateById(state);
            deleted++;
        }
        return deleted;
    }

    private long claimLocked(Long userId, DbMail mail) {
        if (mail.getRewardCoins() == null || mail.getRewardCoins() <= 0) return 0;
        DbMailUserState state = lockedState(userId, mail.getId());
        if (state.getDeletedAt() != null) throw new HallException("Mail was deleted");
        if (state.getClaimedAt() != null) return 0;
        Date now = new Date();
        state.setReadAt(state.getReadAt() == null ? now : state.getReadAt());
        state.setClaimedAt(now);
        stateMapper.updateById(state);
        assetTaskService.enqueue(userId, HallAssetBizType.MAIL,
                userId + ":" + mail.getId(), 0, mail.getRewardCoins());
        return mail.getRewardCoins();
    }

    private MailClaimVO claimResult(Long count, Long coins, Long userId) {
        MailClaimVO result = new MailClaimVO();
        result.setClaimedCount(count);
        result.setRewardCoins(coins);
        result.setGold(userService.getUserById(userId).getGold());
        return result;
    }

    private DbMail visible(Long userId, Long mailId) {
        if (mailId == null || mailId <= 0) throw new HallException("Mail ID is required");
        DbMail mail = mailMapper.selectById(mailId);
        Date now = new Date();
        if (mail == null || mail.getStatus() != ACTIVE || mail.getPublishAt().after(now)
                || (mail.getExpireAt() != null && !mail.getExpireAt().after(now))
                || (mail.getScopeType() == PERSONAL && !userId.equals(mail.getTargetUserId()))) {
            throw new HallException("Mail does not exist");
        }
        DbMailUserState state = stateMapper.selectOne(Wrappers.<DbMailUserState>lambdaQuery()
                .eq(DbMailUserState::getUserId, userId).eq(DbMailUserState::getMailId, mailId));
        if (state != null && state.getDeletedAt() != null) throw new HallException("Mail was deleted");
        return mail;
    }

    private void lockUser(Long userId) {
        if (mailMapper.lockUser(userId) == null) throw new HallException("User does not exist");
    }

    private DbMailUserState lockedState(Long userId, Long mailId) {
        DbMailUserState state = stateMapper.selectForUpdate(userId, mailId);
        if (state != null) return state;
        state = new DbMailUserState();
        state.setUserId(userId);
        state.setMailId(mailId);
        state.setCreatedAt(new Date());
        stateMapper.insert(state);
        return state;
    }

    private Map<Long, DbMailUserState> states(Long userId, List<DbMail> mails) {
        if (mails.isEmpty()) return java.util.Collections.emptyMap();
        List<Long> ids = mails.stream().map(DbMail::getId).collect(Collectors.toList());
        return stateMapper.selectList(Wrappers.<DbMailUserState>lambdaQuery()
                        .eq(DbMailUserState::getUserId, userId).in(DbMailUserState::getMailId, ids))
                .stream().collect(Collectors.toMap(DbMailUserState::getMailId, Function.identity()));
    }

    private MailVO convert(DbMail mail, DbMailUserState state, String language, boolean includeContent) {
        JSONObject translations = JSON.parseObject(mail.getContentJson());
        JSONObject localized = translations.getJSONObject(language == null ? "zh-CN" : language);
        if (localized == null) localized = translations.getJSONObject("zh-CN");
        if (localized == null) localized = translations.getJSONObject("en-US");
        MailVO vo = new MailVO();
        vo.setMailId(String.valueOf(mail.getId()));
        vo.setCategory(mail.getCategory());
        vo.setTitle(localized == null ? "" : localized.getString("title"));
        if (includeContent) vo.setContent(localized == null ? "" : localized.getString("content"));
        vo.setRewardCoins(mail.getRewardCoins());
        vo.setPublishAt(mail.getPublishAt().getTime());
        vo.setExpireAt(mail.getExpireAt() == null ? null : mail.getExpireAt().getTime());
        vo.setReadAt(state == null || state.getReadAt() == null ? null : state.getReadAt().getTime());
        vo.setClaimedAt(state == null || state.getClaimedAt() == null ? null : state.getClaimedAt().getTime());
        vo.setUnread(vo.getReadAt() == null);
        vo.setClaimable(mail.getRewardCoins() != null && mail.getRewardCoins() > 0 && vo.getClaimedAt() == null);
        return vo;
    }

    private int checkCategory(Integer category) {
        int value = category == null ? INBOX : category;
        if (value != INBOX && value != SYSTEM) throw new HallException("Invalid mail category");
        return value;
    }
}
