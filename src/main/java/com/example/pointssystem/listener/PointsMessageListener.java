// src/main/java/com/example/pointssystem/listener/PointsMessageListener.java
package com.example.pointssystem.listener;

import com.example.pointssystem.config.RabbitMqConfig;
import com.example.pointssystem.service.PointAccountService;
import com.example.pointssystem.service.PointLedgerService;
import com.example.pointssystem.service.PointRuleEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
@Slf4j
public class PointsMessageListener {

    @Autowired
    private PointAccountService pointAccountService;

    @Autowired
    private PointLedgerService pointLedgerService;

    @Autowired
    private PointRuleEngine pointRuleEngine;

    @RabbitListener(queues = RabbitMqConfig.POINTS_QUEUE)
    public void handlePointsMessage(Map<String, Object> message) {
        try {
            Long userId = (Long) message.get("userId");
            String businessType = (String) message.get("businessType");
            Object businessData = message.get("businessData");
            String sourceId = (String) message.get("sourceId");
            String description = (String) message.get("description");

            log.info("接收到积分消息: userId={}, businessType={}, sourceId={}",
                    userId, businessType, sourceId);

            // 计算积分
            BigDecimal points = pointRuleEngine.calculatePoints(businessType, businessData);

            if (points.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("积分计算结果为0或负数，跳过处理");
                return;
            }

            // 记录流水
            String transactionId = java.util.UUID.randomUUID().toString();
            boolean ledgerResult = pointLedgerService.recordTransaction(
                    transactionId,
                    userId,
                    points,
                    "EARN",
                    sourceId,
                    description
            );

            if (!ledgerResult) {
                log.error("记录积分流水失败，userId: {}, sourceId: {}", userId, sourceId);
                return;
            }

            // 增加积分
            boolean accountResult = pointAccountService.addPoints(userId, points);

            if (accountResult) {
                log.info("用户 {} 成功增加积分: {}, 来源: {}", userId, points, sourceId);
            } else {
                log.error("用户 {} 增加积分失败", userId);
            }
        } catch (Exception e) {
            log.error("处理积分消息异常", e);
        }
    }
}