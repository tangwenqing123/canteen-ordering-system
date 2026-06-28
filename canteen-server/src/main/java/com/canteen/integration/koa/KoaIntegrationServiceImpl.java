package com.canteen.integration.koa;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.koa", name = "enabled", havingValue = "true")
public class KoaIntegrationServiceImpl implements KoaIntegrationService {

    @Override
    public Map<String, Object> syncDish(Map<String, Object> dishData) {
        log.info("[KOA-STUB] 同步菜品数据: {}", dishData);
        return Map.of("success", true, "message", "STUB: 菜品同步成功");
    }

    @Override
    public Map<String, Object> syncOrder(Map<String, Object> orderData) {
        log.info("[KOA-STUB] 同步订单数据: {}", orderData);
        return Map.of("success", true, "message", "STUB: 订单同步成功");
    }

    @Override
    public Map<String, Object> syncConsumption(Long userId, BigDecimal amount, LocalDate consumptionDate, String description) {
        log.info("[KOA-STUB] 同步消费记录: userId={}, amount={}, date={}, desc={}",
                userId, amount, consumptionDate, description);
        return Map.of("success", true, "message", "STUB: 消费记录同步成功");
    }

    @Override
    public boolean healthCheck() {
        log.info("[KOA-STUB] 健康检查通过");
        return true;
    }
}
