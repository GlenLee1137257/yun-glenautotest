package com.glen.autotest.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息通知配置
 */
@Getter
@Setter
@TableName("notify_config")
@Schema(name = "NotifyConfigDO", description = "消息通知配置")
public class NotifyConfigDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属项目ID")
    @TableField("project_id")
    private Long projectId;

    @Schema(description = "通知渠道 FEISHU")
    @TableField("channel")
    private String channel;

    @Schema(description = "是否启用 0禁用 1启用")
    @TableField("enabled")
    private Integer enabled;

    @Schema(description = "Webhook地址")
    @TableField("webhook")
    private String webhook;

    @Schema(description = "创建时间")
    @TableField("gmt_create")
    private Date gmtCreate;

    @Schema(description = "更新时间")
    @TableField("gmt_modified")
    private Date gmtModified;
}
