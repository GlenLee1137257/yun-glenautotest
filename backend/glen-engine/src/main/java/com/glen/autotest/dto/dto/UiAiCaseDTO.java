package com.glen.autotest.dto.dto;

import lombok.Getter;
import lombok.Setter;
import com.glen.autotest.dto.UiAiCaseStepDTO;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * AI用例管理-主表DTO(Playwright引擎)
 */
@Getter
@Setter
public class UiAiCaseDTO implements Serializable {

    private Long id;

    private Long projectId;

    private Long moduleId;

    private String browser;

    private String name;

    private String description;

    private String level;

    private Integer headlessMode;

    private String prompt;

    private Date gmtCreate;

    private Date gmtModified;

    private List<UiAiCaseStepDTO> list;
}
