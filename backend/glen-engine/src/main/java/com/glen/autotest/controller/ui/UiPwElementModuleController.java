package com.glen.autotest.controller.ui;

import jakarta.annotation.Resource;
import com.glen.autotest.dto.dto.UiPwElementModuleDTO;
import com.glen.autotest.req.ui.UiPwElementModuleDelReq;
import com.glen.autotest.req.ui.UiPwElementModuleSaveReq;
import com.glen.autotest.req.ui.UiPwElementModuleUpdateReq;
import com.glen.autotest.service.ui.UiPwElementModuleService;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素模块Controller
 * @Author Glen Team
 * @Version 1.0
 **/
@RestController
@RequestMapping("/api/v1/ui_pw_element_module")
public class UiPwElementModuleController {

    @Resource
    private UiPwElementModuleService uiElementModuleService;

    /**
     * 获取项目Playwright元素模块列表
     */
    @RequestMapping("/list")
    public JsonData list(@RequestParam("projectId") Long projectId) {
        List<UiPwElementModuleDTO> list = uiElementModuleService.list(projectId);
        return JsonData.buildSuccess(list);
    }

    /**
     * 获取Playwright元素模块详情
     */
    @RequestMapping("/find")
    public JsonData find(@RequestParam("projectId") Long projectId, @RequestParam("moduleId") Long moduleId) {
        UiPwElementModuleDTO uiElementModuleDTO = uiElementModuleService.getById(projectId, moduleId);
        return JsonData.buildSuccess(uiElementModuleDTO);
    }

    /**
     * 保存Playwright元素模块
     */
    @RequestMapping("/save")
    public JsonData save(@RequestBody UiPwElementModuleSaveReq req) {
        return JsonData.buildSuccess(uiElementModuleService.save(req));
    }

    /**
     * 更新Playwright元素模块
     */
    @RequestMapping("/update")
    public JsonData update(@RequestBody UiPwElementModuleUpdateReq req) {
        return JsonData.buildSuccess(uiElementModuleService.update(req));
    }

    /**
     * 删除Playwright元素模块
     */
    @RequestMapping("/del")
    public JsonData delete(@RequestBody UiPwElementModuleDelReq req) {
        return JsonData.buildSuccess(uiElementModuleService.delete(req.getProjectId(), req.getId()));
    }
}
