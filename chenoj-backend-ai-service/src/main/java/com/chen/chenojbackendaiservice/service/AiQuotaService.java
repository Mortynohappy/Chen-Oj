package com.chen.chenojbackendaiservice.service;

import com.chen.chenojbackendaiservice.config.AiConfig;
import com.chen.chenojbackendaiservice.model.vo.AiQuotaVO;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.exception.BusinessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
public class AiQuotaService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String KEY_PREFIX = "chenoj:ai:quota:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private AiConfig aiConfig;

    public AiQuotaVO getQuota(long userId) {
        long used = getUsed(userId);
        long limit = aiConfig.getDailyLimit();
        return new AiQuotaVO(used, limit, Math.max(0, limit - used));
    }

    /**
     * 原子自增，超过每日上限就回退并抛错
     */
    public void checkAndIncrement(long userId) {
        String key = quotaKey(userId);
        Long used = stringRedisTemplate.opsForValue().increment(key);
        if (used != null && used == 1L) {
            stringRedisTemplate.expire(key, 2, TimeUnit.DAYS);
        }
        if (used != null && used > aiConfig.getDailyLimit()) {
            stringRedisTemplate.opsForValue().decrement(key);
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "今日 AI 提问次数已用完（每天 " + aiConfig.getDailyLimit() + " 次）");
        }
    }

    private long getUsed(long userId) {
        String value = stringRedisTemplate.opsForValue().get(quotaKey(userId));
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private String quotaKey(long userId) {
        return KEY_PREFIX + userId + ":" + LocalDate.now().format(DAY_FORMAT);
    }
}