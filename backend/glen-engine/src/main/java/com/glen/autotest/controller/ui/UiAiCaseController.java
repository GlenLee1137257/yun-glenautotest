package com.glen.autotest.controller.ui;

import jakarta.annotation.Resource;
import com.glen.autotest.dto.dto.UiAiCaseDTO;
import com.glen.autotest.req.ui.UiAiCaseBatchExecuteReq;
import com.glen.autotest.req.ui.UiAiCaseDelReq;
import com.glen.autotest.req.ui.UiAiCaseSaveReq;
import com.glen.autotest.req.ui.UiAiCaseUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseService;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.*;

/**
 * AI用例管理-主Controller(Playwright引擎)，与UiCaseController（Selenium）完全独立
 */
@RestController
@RequestMapping("/api/v1/ui_ai_case")
public class UiAiCaseController {

    @Resource
    private UiAiCaseService uiAiCaseService;

    @RequestMapping("/update")
    public JsonData update(@RequestBody UiAiCaseUpdateReq req) {
        return JsonData.buildSuccess(uiAiCaseService.update(req));
    }

    @RequestMapping("/del")
    public JsonData delete(@RequestBody UiAiCaseDelReq req) {
        return JsonData.buildSuccess(uiAiCaseService.delete(req));
    }

    @RequestMapping("/find")
    public JsonData find(@RequestParam("projectId") Long projectId, @RequestParam("id") Long caseId) {
        UiAiCaseDTO uiAiCaseDTO = uiAiCaseService.find(projectId, caseId);
        return JsonData.buildSuccess(uiAiCaseDTO);
    }

    @RequestMapping("/save")
    public JsonData save(@RequestBody UiAiCaseSaveReq req) {
        return JsonData.buildSuccess(uiAiCaseService.save(req));
    }

    @GetMapping("/execute")
    public JsonData execute(@RequestParam("projectId") Long projectId, @RequestParam("id") Long caseId) {
        return uiAiCaseService.execute(projectId, caseId);
    }

    @PostMapping("/batch_execute")
    public JsonData batchExecute(@RequestBody UiAiCaseBatchExecuteReq req) {
        return uiAiCaseService.batchExecute(req);
    }

    @PostMapping("/execute_by_module")
    public JsonData executeByModule(@RequestParam("projectId") Long projectId, @RequestParam("moduleId") Long moduleId) {
        return uiAiCaseService.executeByModule(projectId, moduleId);
    }
}
