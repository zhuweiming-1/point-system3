// src/main/java/com/example/pointssystem/service/PointRuleEngine.java
package com.example.pointssystem.service;

import java.math.BigDecimal;

public interface PointRuleEngine {

    /**
     * 根据业务类型计算积分
     * @param businessType 业务类型
     * @param businessData 业务数据
     * @return 计算后的积分
     */
    BigDecimal calculatePoints(String businessType, Object businessData);
}