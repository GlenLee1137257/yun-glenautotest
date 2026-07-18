package com.glen.autotest.controller.ui;

import jakarta.annotation.Resource;
import com.glen.autotest.req.ui.UiAiCaseStepDelReq;
import com.glen.autotest.req.ui.UiAiCaseStepSaveReq;
import com.glen.autotest.req.ui.UiAiCaseStepUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseStepService;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI用例管理-步骤Controller(Playwright引擎)，与UiCaseStepController（Selenium）完全独立
 */
@RestController
@RequestMapping("/api/v1/ui_ai_case_step")
public class UiAiCaseStepController {

    @Resource
    private UiAiCaseStepService uiAiCaseStepService;

    @PostMapping("/save")
    public JsonData save(@RequestBody UiAiCaseStepSaveReq req) {
        return JsonData.buildSuccess(uiAiCaseStepService.save(req));
    }

    @PostMapping("/update")
    public JsonData update(@RequestBody UiAiCaseStepUpdateReq req) {
        return JsonData.buildSuccess(uiAiCaseStepService.update(req));
    }

    @PostMapping("/delete")
    public JsonData delete(@RequestBody UiAiCaseStepDelReq req) {
        return JsonData.buildSuccess(uiAiCaseStepService.delete(req));
    }
}
