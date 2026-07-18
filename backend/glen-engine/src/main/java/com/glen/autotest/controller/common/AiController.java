package com.glen.autotest.controller.common;

import jakarta.annotation.Resource;
import lombok.Data;
import com.glen.autotest.service.common.ai.AiService;
import com.glen.autotest.service.common.ai.AiService.AiStepDTO;
import com.glen.autotest.service.common.ai.AiService.AiPlaywrightGenerateResult;
import com.glen.autotest.util.JsonData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 智能体控制器 — 将自然语言转换为测试步骤
 */
@RestController
@RequestMapping("/api/v1/ai")
@Slf4j
public class AiController {

    @Resource
    private AiService aiService;

    /**
     * 根据自然语言生成 UI 自动化步骤
     */
    @PostMapping("/generate-ui-steps")
    public JsonData generateUiSteps(@RequestBody GenerateRequest req) {
        if (req.getPrompt() == null || req.getPrompt().isBlank()) {
            return JsonData.buildError("请输入测试步骤描述");
        }
        try {
            List<AiStepDTO> steps = aiService.generateSteps(req.getPrompt());
            return JsonData.buildSuccess(steps);
        } catch (Exception e) {
            log.error("AI 生成步骤异常", e);
            return JsonData.buildError("AI 生成失败: " + e.getMessage());
        }
    }

    /**
     * 根据自然语言生成 Playwright 语义的 AI 用例（名称、描述、步骤），供「AI用例管理」菜单使用
     */
    @PostMapping("/generate-ui-ai-steps")
    public JsonData generateUiAiSteps(@RequestBody GenerateRequest req) {
        if (req.getPrompt() == null || req.getPrompt().isBlank()) {
            return JsonData.buildError("请输入测试步骤描述");
        }
        try {
            AiPlaywrightGenerateResult result = aiService.generatePlaywrightSteps(req.getPrompt());
            return JsonData.buildSuccess(result);
        } catch (Exception e) {
            log.error("AI 生成 Playwright 步骤异常", e);
            return JsonData.buildError("AI 生成失败: " + e.getMessage());
        }
    }

    @Data
    public static class GenerateRequest {
        private String prompt;
    }
}
