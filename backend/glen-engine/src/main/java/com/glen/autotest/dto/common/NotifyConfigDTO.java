package com.glen.autotest.dto.common;

import lombok.Data;

import java.util.Date;

/**
 * 消息通知配置 DTO
 */
@Data
public class NotifyConfigDTO {

    private Long id;

    private Long projectId;

    /** 通知渠道，当前仅 FEISHU */
    private String channel;

    /** 是否启用：0 禁用，1 启用 */
    private Integer enabled;

    private String webhook;

    private Date gmtCreate;

    private Date gmtModified;
}
