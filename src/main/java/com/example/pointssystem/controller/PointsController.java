// src/main/java/com/example/pointssystem/controller/PointsController.java
package com.example.pointssystem.controller;

import com.example.pointssystem.entity.PointLedger;
import com.example.pointssystem.service.PointAccountService;
import com.example.pointssystem.service.PointLedgerService;
import com.example.pointssystem.service.PointRuleEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/points")
@Slf4j
public class PointsController {

    @Autowired
    private PointAccountService pointAccountService;

    @Autowired
    private PointLedgerService pointLedgerService;

    @Autowired
    private PointRuleEngine pointRuleEngine;

    /**
     * 积分发放接口
     */
    @PostMapping("/earn")
    public Result<Boolean> earnPoints(@RequestBody EarnPointsRequest request) {
        try {
            // 计算积分
            BigDecimal points = pointRuleEngine.calculatePoints(request.getBusinessType(),
                    request.getBusinessData());

            if (points.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("积分计算失败");
            }

            // 生成交易ID
            String transactionId = UUID.randomUUID().toString();

            // 记录流水（保证幂等性）
            boolean ledgerResult = pointLedgerService.recordTransaction(
                    transactionId,
                    request.getUserId(),
                    points,
                    "EARN",
                    request.getSourceId(),
                    request.getDescription()
            );

            if (!ledgerResult) {
                return Result.error("记录流水失败");
            }

            // 增加积分
            boolean accountResult = pointAccountService.addPoints(request.getUserId(), points);

            if (accountResult) {
                return Result.success(true);
            } else {
                return Result.error("积分发放失败");
            }
        } catch (Exception e) {
            log.error("积分发放异常", e);
            return Result.error("积分发放失败: " + e.getMessage());
        }
    }

    /**
     * 积分消费接口
     */
    @PostMapping("/spend")
    public Result<Boolean> spendPoints(@RequestBody SpendPointsRequest request) {
        try {
            // 检查余额
            BigDecimal balance = pointAccountService.getBalance(request.getUserId());
            if (balance.compareTo(request.getAmount()) < 0) {
                return Result.error("余额不足");
            }

            // 生成交易ID
            String transactionId = UUID.randomUUID().toString();

            // 记录流水
            boolean ledgerResult = pointLedgerService.recordTransaction(
                    transactionId,
                    request.getUserId(),
                    request.getAmount().negate(),
                    "SPEND",
                    request.getSourceId(),
                    request.getDescription()
            );

            if (!ledgerResult) {
                return Result.error("记录流水失败");
            }

            // 扣减积分
            boolean accountResult = pointAccountService.deductPoints(request.getUserId(),
                    request.getAmount());

            if (accountResult) {
                return Result.success(true);
            } else {
                return Result.error("积分扣减失败");
            }
        } catch (Exception e) {
            log.error("积分消费异常", e);
            return Result.error("积分消费失败: " + e.getMessage());
        }
    }

    /**
     * 查询余额接口
     */
    @GetMapping("/balance/{userId}")
    public Result<BigDecimal> getPointsBalance(@PathVariable Long userId) {
        try {
            BigDecimal balance = pointAccountService.getBalance(userId);
            return Result.success(balance);
        } catch (Exception e) {
            log.error("查询余额异常", e);
            return Result.error("查询余额失败: " + e.getMessage());
        }
    }

    /**
     * 查询流水接口
     */
    @GetMapping("/transactions/{userId}")
    public Result<List<PointLedger>> getPointTransactions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<PointLedger> transactions = pointLedgerService.getTransactionHistory(userId, page, size);
            return Result.success(transactions);
        } catch (Exception e) {
            log.error("查询流水异常", e);
            return Result.error("查询流水失败: " + e.getMessage());
        }
    }

    // 请求对象定义
    public static class EarnPointsRequest {
        private Long userId;
        private String businessType;
        private Object businessData;
        private String sourceId;
        private String description;

        // getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public String getBusinessType() { return businessType; }
        public void setBusinessType(String businessType) { this.businessType = businessType; }

        public Object getBusinessData() { return businessData; }
        public void setBusinessData(Object businessData) { this.businessData = businessData; }

        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class SpendPointsRequest {
        private Long userId;
        private BigDecimal amount;
        private String sourceId;
        private String description;

        // getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // 通用结果类
    public static class Result<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> Result<T> success(T data) {
            Result<T> result = new Result<>();
            result.success = true;
            result.data = data;
            result.message = "操作成功";
            return result;
        }

        public static <T> Result<T> error(String message) {
            Result<T> result = new Result<>();
            result.success = false;
            result.message = message;
            return result;
        }

        // getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}