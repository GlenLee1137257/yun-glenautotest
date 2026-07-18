package com.glen.autotest.dto;

import lombok.Data;

/**
 * AI用例管理-单步执行结果(Playwright引擎)
 */
@Data
public class UiAiCaseResultItemDTO {

    /**
     * 报告ID
     */
    private Long reportId;

    /**
     * 执行状态
     */
    private Boolean executeState;

    /**
     * 断言状态
     */
    private Boolean assertionState;

    /**
     * 异常信息
     */
    private String exceptionMsg;

    /**
     * 耗时
     */
    private Long expendTime;

    /**
     * 截图地址
     */
    private String screenshotUrl;

    /**
     * 用例步骤
     */
    private UiAiCaseStepDTO uiAiCaseStep;
}
