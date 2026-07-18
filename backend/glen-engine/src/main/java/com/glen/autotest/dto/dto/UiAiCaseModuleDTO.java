package com.glen.autotest.dto.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * AI用例管理-模块DTO(Playwright引擎)
 */
@Data
public class UiAiCaseModuleDTO {

    private Long id;

    private Long projectId;

    private String name;

    private Date gmtCreate;

    private Date gmtModified;

    private List<UiAiCaseDTO> list;
}
