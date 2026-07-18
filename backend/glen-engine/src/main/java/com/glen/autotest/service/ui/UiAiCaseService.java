package com.glen.autotest.service.ui;

import com.glen.autotest.dto.dto.UiAiCaseDTO;
import com.glen.autotest.req.ui.UiAiCaseBatchExecuteReq;
import com.glen.autotest.req.ui.UiAiCaseDelReq;
import com.glen.autotest.req.ui.UiAiCaseSaveReq;
import com.glen.autotest.req.ui.UiAiCaseUpdateReq;
import com.glen.autotest.util.JsonData;

public interface UiAiCaseService {

    UiAiCaseDTO find(Long projectId, Long caseId);

    Integer delete(UiAiCaseDelReq req);

    Integer update(UiAiCaseUpdateReq req);

    Integer save(UiAiCaseSaveReq req);

    JsonData execute(Long projectId, Long caseId);

    JsonData batchExecute(UiAiCaseBatchExecuteReq req);

    JsonData executeByModule(Long projectId, Long moduleId);
}
