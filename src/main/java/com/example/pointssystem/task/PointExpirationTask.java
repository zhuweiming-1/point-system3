// src/main/java/com/example/pointssystem/task/PointExpirationTask.java
package com.example.pointssystem.task;

import com.example.pointssystem.entity.PointDetail;
import com.example.pointssystem.mapper.PointDetailMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class PointExpirationTask {

    @Autowired
    private PointDetailMapper pointDetailMapper;

    /**
     * 每天凌晨2点执行积分过期任务
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void expirePoints() {
        log.info("开始执行积分过期任务");

        try {
            // 查询过期的积分明细
            List<PointDetail> expiredPoints = pointDetailMapper.selectExpiredPoints();

            for (PointDetail pointDetail : expiredPoints) {
                if (!pointDetail.getIsExpired()) {
                    // 标记为已过期
                    pointDetail.setIsExpired(true);
                    pointDetail.setUpdateTime(System.currentTimeMillis());
                    pointDetailMapper.updateById(pointDetail);

                    log.info("积分过期处理: userId={}, amount={}, expiredAt={}",
                            pointDetail.getUserId(), pointDetail.getAmount(), pointDetail.getExpiredAt());
                }
            }

            log.info("积分过期任务执行完成，处理了 {} 条记录", expiredPoints.size());
        } catch (Exception e) {
            log.error("积分过期任务执行异常", e);
        }
    }
}