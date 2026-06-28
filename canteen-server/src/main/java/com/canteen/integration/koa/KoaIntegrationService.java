package com.canteen.integration.koa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface KoaIntegrationService {

    /**
     * 同步菜品数据到 KOA 系统
     * @param dishData 菜品数据
     * @return KOA 返回结果
     */
    Map<String, Object> syncDish(Map<String, Object> dishData);

    /**
     * 同步订单数据到 KOA 系统
     * @param orderData 订单数据
     * @return KOA 返回结果
     */
    Map<String, Object> syncOrder(Map<String, Object> orderData);

    /**
     * 同步消费记录到 KOA 财务系统
     * @param userId          用户 ID
     * @param amount          消费金额
     * @param consumptionDate 消费日期
     * @param description     描述
     * @return KOA 返回结果
     */
    Map<String, Object> syncConsumption(Long userId, BigDecimal amount, LocalDate consumptionDate, String description);

    /**
     * 检查 KOA 系统连通性
     * @return true 表示连接正常
     */
    boolean healthCheck();
}
