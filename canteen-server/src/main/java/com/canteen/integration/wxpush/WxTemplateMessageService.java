package com.canteen.integration.wxpush;

import java.util.Map;

public interface WxTemplateMessageService {

    /**
     * 发送微信模板消息
     * @param openId       接收者 openId
     * @param templateId   模板 ID
     * @param data         模板数据
     * @param page         点击跳转的小程序页面（可选）
     * @return true 表示发送成功
     */
    boolean sendTemplateMessage(String openId, String templateId, Map<String, Object> data, String page);

    /**
     * 通过 userId 发送模板消息（内部查找 openId）
     * @param userId      用户 ID
     * @param templateId  模板 ID
     * @param data        模板数据
     * @param page        点击跳转的小程序页面（可选）
     * @return true 表示发送成功
     */
    boolean sendToUser(Long userId, String templateId, Map<String, Object> data, String page);
}
