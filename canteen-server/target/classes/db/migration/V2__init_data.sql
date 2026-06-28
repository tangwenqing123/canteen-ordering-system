-- 管理员初始数据 (admin/admin123)
INSERT INTO admin (username, password, real_name, role, status) VALUES
('admin', '$2a$10$KTfJic3fgFzw5a06jSNmguQHQwh3m7LUphPzTmfauZruIbyRlB2iK', '系统管理员', 'ADMIN', 1);

-- 菜品分类初始数据
INSERT INTO dish_category (name, icon, sort_order) VALUES
('热菜', '', 1),
('凉菜', '', 2),
('汤品', '', 3),
('主食', '', 4),
('饮品', '', 5);

-- 测试用户
INSERT INTO user (name, department, employee_no, phone, card_no, status) VALUES
('张三', '技术部', 'EMP001', '13800138000', 'CARD001', 1),
('李四', '市场部', 'EMP002', '13800138001', 'CARD002', 1);