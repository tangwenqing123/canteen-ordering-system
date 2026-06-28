package com.canteen.integration.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.sms", name = "enabled", havingValue = "true")
public class AliyunSmsServiceImpl implements SmsService {

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean sendVerificationCode(String phone, String code) {
        log.info("[SMS-STUB] 发送验证码到 {}: {}", phone, code);
        return true;
    }

    @Override
    public boolean sendNotification(String phone, String content) {
        log.info("[SMS-STUB] 发送通知到 {}: {}", phone, content);
        return true;
    }
}
