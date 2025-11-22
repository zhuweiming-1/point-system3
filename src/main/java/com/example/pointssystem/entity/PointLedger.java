// src/main/java/com/example/pointssystem/entity/PointLedger.java
package com.example.pointssystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("point_ledger")
public class PointLedger {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String transactionId;

    private Long userId;

    private BigDecimal amount;

    private String type;

    private String sourceId;

    private String description;

    private Long createTime;

    private Long updateTime;
}