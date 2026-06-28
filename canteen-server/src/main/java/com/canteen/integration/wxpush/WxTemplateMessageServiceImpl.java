package com.canteen.integration.wxpush;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "integration.wx-push", name = "enabled", havingValue = "true")
public class WxTemplateMessageServiceImpl implements WxTemplateMessageService {

    @Override
    public boolean sendTemplateMessage(String openId, String templateId, Map<String, Object> data, String page) {
        log.info("[WX-PUSH-STUB] 发送模板消息 -> openId:{}, templateId:{}, data:{}, page:{}",
                openId, templateId, data, page);
        return true;
    }

    @Override
    public boolean sendToUser(Long userId, String templateId, Map<String, Object> data, String page) {
        log.info("[WX-PUSH-STUB] 向用户{}发送模板消息 -> templateId:{}, data:{}, page:{}",
                userId, templateId, data, page);
        return true;
    }
}
