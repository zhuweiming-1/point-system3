// src/main/java/com/example/pointssystem/service/impl/PointRuleEngineImpl.java
package com.example.pointssystem.service.impl;

import com.example.pointssystem.service.PointRuleEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class PointRuleEngineImpl implements PointRuleEngine {

    @Override
    public BigDecimal calculatePoints(String businessType, Object businessData) {
        // 根据不同的业务类型计算积分
        switch (businessType) {
            case "ORDER":
                // 订单金额转换为积分，例如每消费1元获得1积分
                return calculatePointsForOrder(businessData);
            case "SIGN_IN":
                // 签到获得固定积分
                return calculatePointsForSignIn(businessData);
            case "PROMOTION":
                // 促销活动获得积分
                return calculatePointsForPromotion(businessData);
            default:
                log.warn("未知业务类型: {}", businessType);
                return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculatePointsForOrder(Object businessData) {
        // 简化实现，实际项目中需要根据具体业务数据计算
        if (businessData instanceof BigDecimal) {
            BigDecimal orderAmount = (BigDecimal) businessData;
            // 假设每消费1元获得1积分
            return orderAmount.setScale(0, BigDecimal.ROUND_DOWN);
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculatePointsForSignIn(Object businessData) {
        // 签到获得固定积分
        return new BigDecimal("10");
    }

    private BigDecimal calculatePointsForPromotion(Object businessData) {
        // 促销活动获得积分
        return new BigDecimal("50");
    }
}