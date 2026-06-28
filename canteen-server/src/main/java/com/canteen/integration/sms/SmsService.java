package com.canteen.integration.sms;

public interface SmsService {

    /**
     * 短信服务是否可用
     */
    boolean isAvailable();

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param code  验证码
     * @return true 表示发送成功
     */
    boolean sendVerificationCode(String phone, String code);

    /**
     * 发送通知短信
     * @param phone   手机号
     * @param content 短信内容
     * @return true 表示发送成功
     */
    boolean sendNotification(String phone, String content);
}
