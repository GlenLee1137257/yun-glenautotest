package com.glen.autotest.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * AI用例管理-主表(Playwright引擎)，与ui_case（Selenium）完全独立
 */
@Getter
@Setter
@TableName("glen_ui.ui_ai_case")
@Schema(name = "UiAiCaseDO", description = "AI用例管理-主表")
public class UiAiCaseDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属项目ID")
    @TableField("project_id")
    private Long projectId;

    @Schema(description = "所属AI用例模块ID")
    @TableField("module_id")
    private Long moduleId;

    @Schema(description = "Playwright浏览器引擎 [CHROMIUM FIREFOX WEBKIT]")
    @TableField("browser")
    private String browser;

    @Schema(description = "AI用例名称")
    @TableField("name")
    private String name;

    @Schema(description = "AI用例描述")
    @TableField("description")
    private String description;

    @Schema(description = "执行等级 [p0 p1 p2 p3]")
    @TableField("level")
    private String level;

    @Schema(description = "无头模式 0-显示窗口 1-无头模式")
    @TableField("headless_mode")
    private Integer headlessMode;

    @Schema(description = "生成该用例时使用的AI自然语言描述")
    @TableField("prompt")
    private String prompt;

    @Schema(description = "创建时间")
    @TableField("gmt_create")
    private Date gmtCreate;

    @Schema(description = "更新时间")
    @TableField("gmt_modified")
    private Date gmtModified;
}
