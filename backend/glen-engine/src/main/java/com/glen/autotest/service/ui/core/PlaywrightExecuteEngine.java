package com.glen.autotest.service.ui.core;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.ReportDTO;
import com.glen.autotest.dto.UiAiCaseResultDTO;
import com.glen.autotest.dto.UiAiCaseResultItemDTO;
import com.glen.autotest.dto.UiAiCaseStepDTO;
import com.glen.autotest.dto.UiCaseResultDTO;
import com.glen.autotest.dto.UiCaseResultItemDTO;
import com.glen.autotest.dto.UiCaseStepDTO;
import com.glen.autotest.dto.UiOperationResultDTO;
import com.glen.autotest.dto.common.CaseInfoDTO;
import com.glen.autotest.enums.TestTypeEnum;
import com.glen.autotest.model.UiAiCaseStepDO;
import com.glen.autotest.service.common.FeishuNotifyService;
import com.glen.autotest.service.common.FileService;
import com.glen.autotest.service.common.ResultSenderService;
import com.glen.autotest.service.ui.PlaywrightDispatcherService;
import com.glen.autotest.util.JsonUtil;
import com.glen.autotest.util.PlaywrightFetchUtil;
import com.glen.autotest.util.PlaywrightPageContext;
import com.glen.autotest.util.SpringBeanUtil;
import com.glen.autotest.util.SpringContextHolder;
import com.microsoft.playwright.Page;
import org.springframework.mock.web.MockMultipartFile;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * AI用例管理-Playwright执行引擎，与UiExecuteEngine（Selenium）完全独立
 * AI生成的用例步骤为顺序直连结构，不涉及元素库关联/步骤复用，逻辑更精简
 */
@Data
@Slf4j
public class PlaywrightExecuteEngine {

    private ReportDTO reportDTO;

    private ResultSenderService resultSenderService;

    private PlaywrightDispatcherService playwrightDispatcherService;

    private FileService fileService;

    private FeishuNotifyService feishuNotifyService;

    public PlaywrightExecuteEngine(ReportDTO reportDTO) {
        this.reportDTO = reportDTO;
        resultSenderService = SpringContextHolder.getBean(ResultSenderService.class);
        playwrightDispatcherService = SpringContextHolder.getBean(PlaywrightDispatcherService.class);
        fileService = SpringContextHolder.getBean(FileService.class);
        feishuNotifyService = SpringContextHolder.getBean(FeishuNotifyService.class);
    }

    public UiAiCaseResultDTO execute(CaseInfoDTO caseInfoDTO, String browser, List<UiAiCaseStepDO> stepList) {
        // 固定无头：云端靠录屏回放，不再依赖有界面窗口
        PlaywrightFetchUtil.launchPage(browser, 1, true);
        UiAiCaseResultDTO result = null;
        Path videoDir = PlaywrightPageContext.getVideoDir();
        try {
            int quantity = stepList.size();
            long startTime = System.currentTimeMillis();
            result = doExecute(new ArrayList<>(stepList));
            long endTime = System.currentTimeMillis();

            result.setReportId(reportDTO.getId());
            result.setStartTime(startTime);
            result.setEndTime(endTime);
            result.setExpendTime(endTime - startTime);
            result.setQuantity(quantity);

            int passQuantity = (int) result.getList().stream().filter(item -> {
                item.setReportId(reportDTO.getId());
                return item.getExecuteState() && item.getAssertionState();
            }).count();
            result.setPassQuantity(passQuantity);
            result.setFailQuantity(quantity - passQuantity);
            result.setExecuteState(Objects.equals(result.getQuantity(), result.getPassQuantity()));
        } finally {
            try {
                Path videoPath = PlaywrightPageContext.closeAndGetVideoPath();
                if (result != null && videoPath != null && Files.exists(videoPath)) {
                    String videoUrl = uploadVideo(videoPath);
                    result.setVideoUrl(videoUrl);
                    log.info("Playwright 录屏已上传: {}", videoUrl);
                }
            } catch (Exception e) {
                log.warn("关闭 Playwright / 上传录屏失败: {}", e.getMessage());
            } finally {
                PlaywrightPageContext.cleanupVideoDir(videoDir);
                PlaywrightPageContext.remove();
            }
        }

        if (result != null) {
            // 录屏上传后再回写报告，保证报告详情可播视频
            resultSenderService.sendResult(caseInfoDTO, TestTypeEnum.UI, JsonUtil.obj2Json(toReportResult(result)));
            feishuNotifyService.notifyAfterCaseExecute(
                    reportDTO,
                    TestTypeEnum.UI,
                    Boolean.TRUE.equals(result.getExecuteState()),
                    result.getQuantity(),
                    result.getPassQuantity(),
                    result.getFailQuantity(),
                    caseInfoDTO == null ? null : caseInfoDTO.getId(),
                    result.getStartTime(),
                    result.getEndTime(),
                    result.getExpendTime());
        }
        return result;
    }

    private String uploadVideo(Path videoPath) {
        try {
            byte[] bytes = Files.readAllBytes(videoPath);
            String name = videoPath.getFileName() != null ? videoPath.getFileName().toString() : "playwright-record.webm";
            if (!name.endsWith(".webm") && !name.endsWith(".mp4")) {
                name = name + ".webm";
            }
            MockMultipartFile multipartFile = new MockMultipartFile(
                    "file",
                    name,
                    "video/webm",
                    bytes);
            return fileService.uploadSync(multipartFile);
        } catch (Exception e) {
            log.error("上传 Playwright 录屏失败", e);
            return null;
        }
    }

    private UiAiCaseResultDTO doExecute(List<UiAiCaseStepDO> stepList) {
        UiAiCaseResultDTO result = new UiAiCaseResultDTO();
        result.setList(new ArrayList<>());

        for (UiAiCaseStepDO step : stepList) {
            UiAiCaseResultItemDTO resultItem = new UiAiCaseResultItemDTO();
            result.getList().add(resultItem);
            UiAiCaseStepDTO uiAiCaseStepDTO = SpringBeanUtil.copyProperties(step, UiAiCaseStepDTO.class);
            resultItem.setUiAiCaseStep(uiAiCaseStepDTO);
            resultItem.setAssertionState(true);
            resultItem.setExecuteState(true);

            boolean shouldBreak = false;
            try {
                long startTime = System.currentTimeMillis();
                UiOperationResultDTO operationResult = playwrightDispatcherService.operationDispatcher(step);
                operationResult.setOperationType(step.getOperationType());
                long endTime = System.currentTimeMillis();

                if (Boolean.TRUE.equals(step.getIsScreenshot())) {
                    resultItem.setScreenshotUrl(getScreenshotForReport());
                }

                resultItem.setAssertionState(operationResult.getOperationState());
                if (!operationResult.getOperationState()) {
                    resultItem.setExceptionMsg("动作:" + operationResult.getOperationType() + ",实际内容：" + operationResult.getActualValue() + ",期望内容：" + operationResult.getExpectValue());
                }
                resultItem.setExpendTime(endTime - startTime);

                if (!operationResult.getOperationState() && !Boolean.TRUE.equals(step.getIsContinue())) {
                    shouldBreak = true;
                }
            } catch (Exception e) {
                resultItem.setExecuteState(false);
                resultItem.setAssertionState(false);
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                resultItem.setExceptionMsg(sw.toString());

                if (Boolean.TRUE.equals(step.getIsScreenshot())) {
                    try {
                        resultItem.setScreenshotUrl(getScreenshotForReport());
                    } catch (Exception ignored) {
                    }
                }
                if (!Boolean.TRUE.equals(step.getIsContinue())) {
                    shouldBreak = true;
                }
            }

            applyForceWait(step);

            if (shouldBreak) {
                break;
            }
        }
        return result;
    }

    private void applyForceWait(UiAiCaseStepDO step) {
        Long forceWait = step.getForceWait();
        if (forceWait == null || forceWait <= 0) {
            return;
        }
        Page page = PlaywrightPageContext.get();
        if (page == null) {
            return;
        }
        try {
            page.waitForTimeout(forceWait.doubleValue());
        } catch (Exception e) {
            log.warn("步骤强制等待失败: stepId={}, forceWait={}ms", step.getId(), forceWait, e);
        }
    }

    private String getScreenshotForReport() {
        Page page = PlaywrightPageContext.get();
        try {
            byte[] bytes = page.screenshot();
            MockMultipartFile multipartFile = new MockMultipartFile("screenshot.png", "screenshot.png", "image/png", bytes);
            return fileService.upload(multipartFile);
        } catch (Exception e) {
            log.error("截图失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 AI 用例执行结果转换为现有 UI 报告明细可识别的结构
     */
    private UiCaseResultDTO toReportResult(UiAiCaseResultDTO source) {
        UiCaseResultDTO target = new UiCaseResultDTO();
        target.setReportId(source.getReportId());
        target.setExecuteState(source.getExecuteState());
        target.setStartTime(source.getStartTime());
        target.setEndTime(source.getEndTime());
        target.setExpendTime(source.getExpendTime());
        target.setQuantity(source.getQuantity());
        target.setPassQuantity(source.getPassQuantity());
        target.setFailQuantity(source.getFailQuantity());
        target.setVideoUrl(source.getVideoUrl());
        List<UiCaseResultItemDTO> items = new ArrayList<>();
        if (source.getList() != null) {
            for (UiAiCaseResultItemDTO item : source.getList()) {
                UiCaseResultItemDTO mapped = new UiCaseResultItemDTO();
                mapped.setReportId(item.getReportId());
                mapped.setExecuteState(item.getExecuteState());
                mapped.setAssertionState(item.getAssertionState());
                mapped.setExceptionMsg(item.getExceptionMsg());
                mapped.setExpendTime(item.getExpendTime());
                mapped.setScreenshotUrl(item.getScreenshotUrl());
                if (item.getUiAiCaseStep() != null) {
                    mapped.setUiCaseStep(SpringBeanUtil.copyProperties(item.getUiAiCaseStep(), UiCaseStepDTO.class));
                }
                items.add(mapped);
            }
        }
        target.setList(items);
        return target;
    }
}
