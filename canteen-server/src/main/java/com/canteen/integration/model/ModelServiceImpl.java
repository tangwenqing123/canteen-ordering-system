package com.canteen.integration.model;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.model", name = "enabled", havingValue = "true")
public class ModelServiceImpl implements ModelService {

    @Override
    public Map<String, Object> recommendDishes(Map<String, Object> userPreferences) {
        log.info("[MODEL-STUB] 菜品推荐请求: {}", userPreferences);
        return Map.of("dishIds", java.util.Collections.emptyList(), "message", "STUB: 模型推荐功能未接入");
    }

    @Override
    public Map<String, Object> predictDemand(Map<String, Object> historicalData) {
        log.info("[MODEL-STUB] 需求预测请求: dataSize={}", historicalData.size());
        return Map.of("predictions", java.util.Collections.emptyList(), "message", "STUB: 模型预测功能未接入");
    }

    @Override
    public boolean healthCheck() {
        log.info("[MODEL-STUB] 健康检查通过");
        return true;
    }
}
