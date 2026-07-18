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
 * AI用例管理-步骤表(Playwright引擎)，operation_type/location_type均为Playwright语义，
 * 与ui_case_step（Selenium）完全独立
 */
@Getter
@Setter
@TableName("glen_ui.ui_ai_case_step")
@Schema(name = "UiAiCaseStepDO", description = "AI用例管理-步骤表")
public class UiAiCaseStepDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属项目ID")
    @TableField("project_id")
    private Long projectId;

    @Schema(description = "所属AI用例ID")
    @TableField("case_id")
    private Long caseId;

    @Schema(description = "序号")
    @TableField("num")
    private Long num;

    @Schema(description = "步骤名称")
    @TableField("name")
    private String name;

    @Schema(description = "步骤操作类型(Playwright语义)")
    @TableField("operation_type")
    private String operationType;

    @Schema(description = "元素定位类型 [CSS_SELECTOR XPATH TEXT TEST_ID]")
    @TableField("location_type")
    private String locationType;

    @Schema(description = "元素定位表达式")
    @TableField("location_express")
    private String locationExpress;

    @Schema(description = "拖拽目标元素定位类型")
    @TableField("target_location_type")
    private String targetLocationType;

    @Schema(description = "拖拽目标元素定位表达式")
    @TableField("target_location_express")
    private String targetLocationExpress;

    @Schema(description = "步骤值")
    @TableField("value")
    private String value;

    @Schema(description = "预期属性")
    @TableField("expect_key")
    private String expectKey;

    @Schema(description = "预期值")
    @TableField("expect_value")
    private String expectValue;

    @Schema(description = "步骤描述")
    @TableField("description")
    private String description;

    @Schema(description = "断言失败是否继续执行")
    @TableField("is_continue")
    private Boolean isContinue;

    @Schema(description = "是否截图")
    @TableField("is_screenshot")
    private Boolean isScreenshot;

    @Schema(description = "步骤执行后强制等待毫秒数(便于有头模式观察，0表示不等待)")
    @TableField("force_wait")
    private Long forceWait;

    @Schema(description = "创建时间")
    @TableField("gmt_create")
    private Date gmtCreate;

    @Schema(description = "更新时间")
    @TableField("gmt_modified")
    private Date gmtModified;
}
