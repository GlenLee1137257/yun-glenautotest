package com.glen.autotest.controller.ui;

import jakarta.annotation.Resource;
import com.glen.autotest.dto.dto.UiAiCaseModuleDTO;
import com.glen.autotest.req.ui.UiAiCaseModuleDelReq;
import com.glen.autotest.req.ui.UiAiCaseModuleSaveReq;
import com.glen.autotest.req.ui.UiAiCaseModuleUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseModuleService;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI用例管理-模块Controller(Playwright引擎)，与UiCaseModuleController（Selenium）完全独立
 */
@RestController
@RequestMapping("/api/v1/ui_ai_case_module")
public class UiAiCaseModuleController {

    @Resource
    private UiAiCaseModuleService uiAiCaseModuleService;

    @RequestMapping("/list")
    public JsonData list(@RequestParam("projectId") Long projectId) {
        List<UiAiCaseModuleDTO> list = uiAiCaseModuleService.list(projectId);
        return JsonData.buildSuccess(list);
    }

    @RequestMapping("/find")
    public JsonData find(@RequestParam("projectId") Long projectId, @RequestParam("moduleId") Long moduleId) {
        UiAiCaseModuleDTO uiAiCaseModuleDTO = uiAiCaseModuleService.getById(projectId, moduleId);
        return JsonData.buildSuccess(uiAiCaseModuleDTO);
    }

    @RequestMapping("/save")
    public JsonData save(@RequestBody UiAiCaseModuleSaveReq req) {
        return JsonData.buildSuccess(uiAiCaseModuleService.save(req));
    }

    @RequestMapping("/update")
    public JsonData update(@RequestBody UiAiCaseModuleUpdateReq req) {
        return JsonData.buildSuccess(uiAiCaseModuleService.update(req));
    }

    @RequestMapping("/del")
    public JsonData delete(@RequestBody UiAiCaseModuleDelReq req) {
        return JsonData.buildSuccess(uiAiCaseModuleService.delete(req.getProjectId(), req.getId()));
    }
}
