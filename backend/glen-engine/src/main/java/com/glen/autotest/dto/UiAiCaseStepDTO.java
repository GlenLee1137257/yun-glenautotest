package com.glen.autotest.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * AI用例管理-步骤DTO(Playwright引擎)
 */
@Getter
@Setter
public class UiAiCaseStepDTO implements Serializable {

    private Long id;

    private Long projectId;

    private Long caseId;

    private Long num;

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

    private Boolean isContinue;

    private Boolean isScreenshot;

    /** 步骤执行后强制等待毫秒数，0 表示不等待 */
    private Long forceWait;

    private Date gmtCreate;

    private Date gmtModified;
}
