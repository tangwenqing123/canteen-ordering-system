package com.canteen.integration.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.sms", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpSmsServiceImpl implements SmsService {

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public boolean sendVerificationCode(String phone, String code) {
        log.debug("[SMS-DISABLED] 短信服务未启用，跳过验证码发送");
        return false;
    }

    @Override
    public boolean sendNotification(String phone, String content) {
        log.debug("[SMS-DISABLED] 短信服务未启用，跳过通知发送");
        return false;
    }
}
