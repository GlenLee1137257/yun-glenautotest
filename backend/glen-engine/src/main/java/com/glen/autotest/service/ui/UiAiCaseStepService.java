package com.glen.autotest.service.ui;

import com.glen.autotest.req.ui.UiAiCaseStepDelReq;
import com.glen.autotest.req.ui.UiAiCaseStepSaveReq;
import com.glen.autotest.req.ui.UiAiCaseStepUpdateReq;

public interface UiAiCaseStepService {

    Integer save(UiAiCaseStepSaveReq req);

    Integer update(UiAiCaseStepUpdateReq req);

    Integer delete(UiAiCaseStepDelReq req);
}
