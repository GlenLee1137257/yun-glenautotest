package com.glen.autotest.service.ui;

import com.glen.autotest.dto.UiOperationResultDTO;
import com.glen.autotest.model.UiAiCaseStepDO;

/**
 * AI用例管理-Playwright操作分发器，与SeleniumDispatcherService完全独立
 */
public interface PlaywrightDispatcherService {

    UiOperationResultDTO operationDispatcher(UiAiCaseStepDO uiAiCaseStepDO);
}
