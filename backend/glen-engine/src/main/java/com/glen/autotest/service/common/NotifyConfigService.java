package com.glen.autotest.service.common;

import com.glen.autotest.dto.common.NotifyConfigDTO;
import com.glen.autotest.req.common.NotifyConfigSaveReq;

/**
 * 消息通知配置
 */
public interface NotifyConfigService {

    NotifyConfigDTO get(Long projectId, String channel);

    int save(NotifyConfigSaveReq req);
}
