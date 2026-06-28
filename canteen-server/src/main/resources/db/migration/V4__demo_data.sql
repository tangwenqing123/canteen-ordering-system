-- V4: 演示数据
-- 菜品
INSERT INTO dish (name, category_id, price, description, status) VALUES
('红烧肉', 1, 28.00, '经典红烧肉，肥而不腻', 1),
('糖醋排骨', 1, 35.00, '酸甜可口，外酥里嫩', 1),
('清炒时蔬', 1, 12.00, '当季新鲜时蔬', 1),
('宫保鸡丁', 1, 25.00, '经典川菜，麻辣鲜香', 1),
('凉拌黄瓜', 2, 8.00, '爽口凉拌黄瓜', 1),
('皮蛋豆腐', 2, 10.00, '经典凉菜，清凉爽口', 1),
('番茄蛋汤', 3, 6.00, '家常番茄蛋汤', 1),
('酸辣汤', 3, 8.00, '开胃酸辣汤', 1),
('米饭', 4, 2.00, '东北大米饭', 1),
('馒头', 4, 1.00, '手工馒头', 1),
('可乐', 5, 3.00, '冰镇可乐', 1),
('矿泉水', 5, 2.00, '农夫山泉', 1);

-- 菜品规格
INSERT INTO dish_spec (dish_id, name, price, stock) VALUES
(1, '大份', 28.00, 50), (1, '小份', 18.00, 50),
(2, '大份', 35.00, 40), (2, '小份', 22.00, 40),
(3, '标准', 12.00, 80),
(4, '大份', 25.00, 60), (4, '小份', 15.00, 60),
(5, '标准', 8.00, 100),
(6, '标准', 10.00, 80);

-- 今日菜谱(午餐)
INSERT INTO menu (menu_date, meal_type, status) VALUES (CURDATE(), 2, 1);
INSERT INTO menu_item (menu_id, dish_id, sort_order) VALUES
(1, 1, 1), (1, 2, 2), (1, 3, 3), (1, 4, 4), (1, 6, 5), (1, 7, 6), (1, 9, 7), (1, 11, 8);

-- 示例订单
INSERT INTO `order` (order_no, user_id, menu_date, meal_type, total_amount, status, pickup_time) VALUES
('ORD20260528001', 1, CURDATE(), 2, 48.00, 1, '12:00-12:30');
INSERT INTO order_item (order_id, dish_id, spec_id, dish_name, spec_name, price, quantity) VALUES
(1, 1, 1, '红烧肉', '大份', 28.00, 1),
(1, 9, NULL, '米饭', '标准', 2.00, 1),
(1, 11, NULL, '可乐', '标准', 3.00, 1);

-- 消费记录
INSERT INTO consumption_record (user_id, order_id, amount, consumption_date, meal_type) VALUES
(1, 1, 33.00, CURDATE(), 2);

-- 通知公告
INSERT INTO notification (title, content, notify_type, status, publish_time) VALUES
('欢迎使用食堂订餐系统', '食堂订餐小程序正式上线啦！欢迎各位同事使用在线订餐服务，每日菜品新鲜送达。', 'SYSTEM', 1, NOW()),
('今日菜谱已更新', '今日午餐新增红烧肉和糖醋排骨，数量有限，先到先得！请尽早下单。', 'MENU', 1, NOW());

-- 意见反馈
INSERT INTO feedback (user_id, feedback_type, content, status, reply_content, reply_time) VALUES
(1, '菜品建议', '希望增加更多素菜选择，最近荤菜太多了。', 1, '感谢您的建议，我们会考虑调整菜谱搭配。', NOW()),
(2, '服务评价', '订餐流程很方便，好评！', 0, '', NULL);
