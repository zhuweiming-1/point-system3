// src/main/java/com/example/pointssystem/mapper/PointAccountMapper.java
package com.example.pointssystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pointssystem.entity.PointAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PointAccountMapper extends BaseMapper<PointAccount> {

    @Update("UPDATE point_account SET balance = balance + #{amount}, version = version + 1 " +
            "WHERE user_id = #{userId} AND version = #{version}")
    int updateBalanceByVersion(@Param("userId") Long userId,
                               @Param("amount") java.math.BigDecimal amount,
                               @Param("version") Integer version);
}