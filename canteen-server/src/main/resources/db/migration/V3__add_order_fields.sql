ALTER TABLE `order`
    ADD COLUMN menu_id BIGINT DEFAULT NULL COMMENT '菜谱ID' AFTER user_id,
    ADD COLUMN cancel_reason VARCHAR(200) DEFAULT '' COMMENT '取消原因' AFTER status,
    ADD KEY idx_menu_id (menu_id);
