package com.glen.autotest.req.ui;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UiAiCaseSaveReq {

    private Long projectId;

    private Long moduleId;

    private String browser;

    private String name;

    private String description;

    private String level;

    private Integer headlessMode;

    private String prompt;

    private List<UiAiCaseStepSaveReq> list;
}
