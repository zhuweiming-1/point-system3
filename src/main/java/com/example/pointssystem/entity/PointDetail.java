// src/main/java/com/example/pointssystem/entity/PointDetail.java
package com.example.pointssystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("point_detail")
public class PointDetail {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private BigDecimal amount;

    private LocalDateTime expiredAt;

    private Boolean isExpired;

    private Long createTime;

    private Long updateTime;
}