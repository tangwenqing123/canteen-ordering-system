package com.canteen.integration.wxpush;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.wx-push", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpWxTemplateMessageServiceImpl implements WxTemplateMessageService {

    @Override
    public boolean sendTemplateMessage(String openId, String templateId, Map<String, Object> data, String page) {
        log.debug("[WX-PUSH-DISABLED] 微信推送未启用，跳过发送");
        return false;
    }

    @Override
    public boolean sendToUser(Long userId, String templateId, Map<String, Object> data, String page) {
        log.debug("[WX-PUSH-DISABLED] 微信推送未启用，跳过发送");
        return false;
    }
}
