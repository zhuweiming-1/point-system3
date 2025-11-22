// src/main/java/com/example/pointssystem/service/impl/PointLedgerServiceImpl.java
package com.example.pointssystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pointssystem.entity.PointLedger;
import com.example.pointssystem.mapper.PointLedgerMapper;
import com.example.pointssystem.service.PointLedgerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
public class PointLedgerServiceImpl extends ServiceImpl<PointLedgerMapper, PointLedger>
        implements PointLedgerService {

    @Override
    public boolean recordTransaction(String transactionId, Long userId, BigDecimal amount,
                                     String type, String sourceId, String description) {
        try {
            // 检查是否已存在相同业务记录，保证幂等性
            QueryWrapper<PointLedger> wrapper = new QueryWrapper<>();
            wrapper.eq("source_id", sourceId).eq("type", type);
            PointLedger existing = this.getOne(wrapper);

            if (existing != null) {
                log.info("积分流水已存在，sourceId: {}, type: {}, transactionId: {}",
                        sourceId, type, existing.getTransactionId());
                return true; // 幂等性保证，返回成功
            }

            // 创建新的流水记录
            PointLedger ledger = new PointLedger();
            ledger.setTransactionId(transactionId);
            ledger.setUserId(userId);
            ledger.setAmount(amount);
            ledger.setType(type);
            ledger.setSourceId(sourceId);
            ledger.setDescription(description);
            ledger.setCreateTime(System.currentTimeMillis());
            ledger.setUpdateTime(System.currentTimeMillis());

            boolean result = this.save(ledger);
            log.info("积分流水记录成功: transactionId={}, userId={}, amount={}, type={}",
                    transactionId, userId, amount, type);
            return result;
        } catch (Exception e) {
            log.error("记录积分流水失败", e);
            return false;
        }
    }

    @Override
    public List<PointLedger> getTransactionHistory(Long userId, int page, int size) {
        QueryWrapper<PointLedger> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");

        // 这里简化实现，实际项目中需要分页查询
        return this.list(wrapper);
    }
}