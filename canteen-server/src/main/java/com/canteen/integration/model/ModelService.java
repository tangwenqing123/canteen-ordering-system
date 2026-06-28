package com.canteen.integration.model;

import java.util.Map;

public interface ModelService {

    /**
     * 调用模型服务进行菜品推荐
     * @param userPreferences 用户偏好数据
     * @return 推荐菜品 ID 列表
     */
    Map<String, Object> recommendDishes(Map<String, Object> userPreferences);

    /**
     * 调用模型服务进行需求预测
     * @param historicalData 历史订单数据
     * @return 预测结果
     */
    Map<String, Object> predictDemand(Map<String, Object> historicalData);

    /**
     * 健康检查
     * @return true 表示模型服务可达
     */
    boolean healthCheck();
}
