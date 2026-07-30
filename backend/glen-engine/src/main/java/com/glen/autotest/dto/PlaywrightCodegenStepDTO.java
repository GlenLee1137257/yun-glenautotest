package com.glen.autotest.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Playwright Codegen 解析后的步骤（与 AI 步骤结构对齐，便于前端直接回填）
 */
@Data
@Builder
public class PlaywrightCodegenStepDTO {
    private Integer num;
    private String name;
    private String operationType;
    private String locationType;
    private String locationExpress;
    private String targetLocationType;
    private String targetLocationExpress;
    private String value;
    private String expectKey;
    private String expectValue;
    private String description;
    private Boolean isScreenshot;
    private Boolean isContinue;
}
