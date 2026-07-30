package com.glen.autotest.dto;

import lombok.Data;

import java.util.List;

/**
 * AI用例管理-整体执行结果(Playwright引擎)
 */
@Data
public class UiAiCaseResultDTO {

    private Long reportId;

    private Boolean executeState;

    private Long startTime;

    private Long endTime;

    private Long expendTime;

    private Integer quantity;

    private Integer passQuantity;

    private Integer failQuantity;

    /** Playwright 录屏文件地址（MinIO），供执行弹窗回放 */
    private String videoUrl;

    private List<UiAiCaseResultItemDTO> list;
}
