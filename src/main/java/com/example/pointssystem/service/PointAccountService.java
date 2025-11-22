// src/main/java/com/example/pointssystem/service/PointAccountService.java
package com.example.pointssystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pointssystem.entity.PointAccount;

import java.math.BigDecimal;

public interface PointAccountService extends IService<PointAccount> {

    /**
     * 增加积分
     * @param userId 用户ID
     * @param amount 积分金额
     * @return 操作是否成功
     */
    boolean addPoints(Long userId, BigDecimal amount);

    /**
     * 扣减积分
     * @param userId 用户ID
     * @param amount 积分金额
     * @return 操作是否成功
     */
    boolean deductPoints(Long userId, BigDecimal amount);

    /**
     * 获取用户积分余额
     * @param userId 用户ID
     * @return 积分余额
     */
    BigDecimal getBalance(Long userId);
}