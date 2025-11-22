// src/main/java/com/example/pointssystem/service/impl/PointAccountServiceImpl.java
package com.example.pointssystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pointssystem.entity.PointAccount;
import com.example.pointssystem.mapper.PointAccountMapper;
import com.example.pointssystem.service.PointAccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class PointAccountServiceImpl extends ServiceImpl<PointAccountMapper, PointAccount>
        implements PointAccountService {

    @Autowired
    private PointAccountMapper pointAccountMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String BALANCE_CACHE_PREFIX = "points:balance:";

    @Override
    @Transactional
    public boolean addPoints(Long userId, BigDecimal amount) {
        try {
            // 尝试从缓存获取用户积分账户
            String cacheKey = BALANCE_CACHE_PREFIX + userId;
            PointAccount account = (PointAccount) redisTemplate.opsForValue().get(cacheKey);

            if (account == null) {
                // 缓存未命中，从数据库查询
                QueryWrapper<PointAccount> wrapper = new QueryWrapper<>();
                wrapper.eq("user_id", userId);
                account = pointAccountMapper.selectOne(wrapper);

                if (account == null) {
                    // 创建新账户
                    account = new PointAccount();
                    account.setUserId(userId);
                    account.setBalance(BigDecimal.ZERO);
                    account.setVersion(0);
                    account.setCreateTime(System.currentTimeMillis());
                    account.setUpdateTime(System.currentTimeMillis());
                    pointAccountMapper.insert(account);
                }
            }

            // 使用乐观锁更新余额
            int result = pointAccountMapper.updateBalanceByVersion(userId, amount, account.getVersion());

            if (result > 0) {
                // 更新缓存
                account.setBalance(account.getBalance().add(amount));
                account.setUpdateTime(System.currentTimeMillis());
                redisTemplate.opsForValue().set(cacheKey, account, 30, TimeUnit.MINUTES);
                log.info("用户 {} 成功增加积分: {}, 当前余额: {}", userId, amount, account.getBalance());
                return true;
            } else {
                log.warn("用户 {} 增加积分失败，版本号不匹配", userId);
                return false;
            }
        } catch (Exception e) {
            log.error("用户 {} 增加积分时发生异常", userId, e);
            throw new RuntimeException("积分增加失败", e);
        }
    }

    @Override
    @Transactional
    public boolean deductPoints(Long userId, BigDecimal amount) {
        try {
            // 尝试从缓存获取用户积分账户
            String cacheKey = BALANCE_CACHE_PREFIX + userId;
            PointAccount account = (PointAccount) redisTemplate.opsForValue().get(cacheKey);

            if (account == null) {
                // 缓存未命中，从数据库查询
                QueryWrapper<PointAccount> wrapper = new QueryWrapper<>();
                wrapper.eq("user_id", userId);
                account = pointAccountMapper.selectOne(wrapper);

                if (account == null) {
                    log.warn("用户 {} 积分账户不存在", userId);
                    return false;
                }
            }

            // 检查余额是否足够
            if (account.getBalance().compareTo(amount) < 0) {
                log.warn("用户 {} 余额不足，当前余额: {}, 扣减金额: {}", userId, account.getBalance(), amount);
                return false;
            }

            // 使用乐观锁扣减余额
            int result = pointAccountMapper.updateBalanceByVersion(userId, amount.negate(), account.getVersion());

            if (result > 0) {
                // 更新缓存
                account.setBalance(account.getBalance().subtract(amount));
                account.setUpdateTime(System.currentTimeMillis());
                redisTemplate.opsForValue().set(cacheKey, account, 30, TimeUnit.MINUTES);
                log.info("用户 {} 成功扣减积分: {}, 当前余额: {}", userId, amount, account.getBalance());
                return true;
            } else {
                log.warn("用户 {} 扣减积分失败，版本号不匹配", userId);
                return false;
            }
        } catch (Exception e) {
            log.error("用户 {} 扣减积分时发生异常", userId, e);
            throw new RuntimeException("积分扣减失败", e);
        }
    }

    @Override
    public BigDecimal getBalance(Long userId) {
        // 尝试从缓存获取
        String cacheKey = BALANCE_CACHE_PREFIX + userId;
        PointAccount account = (PointAccount) redisTemplate.opsForValue().get(cacheKey);

        if (account != null) {
            return account.getBalance();
        }

        // 缓存未命中，从数据库查询
        QueryWrapper<PointAccount> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        account = pointAccountMapper.selectOne(wrapper);

        if (account != null) {
            // 更新缓存
            redisTemplate.opsForValue().set(cacheKey, account, 30, TimeUnit.MINUTES);
            return account.getBalance();
        }

        return BigDecimal.ZERO;
    }
}