package com.glen.autotest.req.common;

import lombok.Data;

/**
 * 保存消息通知配置
 */
@Data
public class NotifyConfigSaveReq {

    private Long projectId;

    /** 通知渠道，默认 FEISHU */
    private String channel;

    /** 是否启用：0 禁用，1 启用 */
    private Integer enabled;

    private String webhook;
}
