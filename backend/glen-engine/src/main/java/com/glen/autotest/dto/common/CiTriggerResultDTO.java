package com.glen.autotest.dto.common;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * CI 触发受理结果（异步执行，立即返回）
 */
@Data
@Builder
public class CiTriggerResultDTO {
    /**
     * ACCEPTED / REJECTED
     */
    private String status;
    private String message;
    private Long projectId;
    private String testType;
    private String source;
    private String ref;
    @Builder.Default
    private List<Long> caseIds = new ArrayList<>();
    private Long moduleId;
    private Long planJobId;
}
