package com.glen.autotest.req.ui;

import lombok.Data;

import java.util.List;

@Data
public class UiAiCaseBatchExecuteReq {

    private Long projectId;

    private List<Long> caseIds;

    private Long moduleId;
}
