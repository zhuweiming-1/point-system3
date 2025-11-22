// src/main/java/com/example/pointssystem/mapper/PointDetailMapper.java
package com.example.pointssystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pointssystem.entity.PointDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PointDetailMapper extends BaseMapper<PointDetail> {

    List<PointDetail> selectExpiredPoints();
}