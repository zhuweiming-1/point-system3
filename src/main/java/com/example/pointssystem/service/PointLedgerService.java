// src/main/java/com/example/pointssystem/service/PointLedgerService.java
package com.example.pointssystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pointssystem.entity.PointLedger;

import java.math.BigDecimal;
import java.util.List;

public interface PointLedgerService extends IService<PointLedger> {

    /**
     * 记录积分交易流水
     * @param transactionId 交易ID
     * @param userId 用户ID
     * @param amount 积分金额
     * @param type 交易类型
     * @param sourceId 业务来源ID
     * @param description 描述
     * @return 操作是否成功
     */
    boolean recordTransaction(String transactionId, Long userId, BigDecimal amount,
                              String type, String sourceId, String description);

    /**
     * 获取交易历史
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 交易历史列表
     */
    List<PointLedger> getTransactionHistory(Long userId, int page, int size);
}