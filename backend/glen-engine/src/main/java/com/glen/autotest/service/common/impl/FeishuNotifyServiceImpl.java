package com.glen.autotest.service.common.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.ReportDTO;
import com.glen.autotest.dto.common.NotifyConfigDTO;
import com.glen.autotest.enums.TestTypeEnum;
import com.glen.autotest.mapper.ProjectMapper;
import com.glen.autotest.model.ProjectDO;
import com.glen.autotest.service.common.FeishuNotifyService;
import com.glen.autotest.service.common.NotifyConfigService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 飞书 Webhook 通知实现（交互式卡片，紧凑布局）
 */
@Service
@Slf4j
public class FeishuNotifyServiceImpl implements FeishuNotifyService {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("Asia/Shanghai"));

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Resource
    private NotifyConfigService notifyConfigService;

    @Resource
    private ProjectMapper projectMapper;

    /**
     * 前端访问根地址，用于卡片「查看报告」按钮，例如 http://localhost:5174
     */
    @Value("${notify.feishu.frontend-base-url:}")
    private String frontendBaseUrl;

    @Override
    public void notifyAfterCaseExecute(ReportDTO reportDTO,
                                       TestTypeEnum testType,
                                       boolean passed,
                                       Integer quantity,
                                       Integer passQuantity,
                                       Integer failQuantity,
                                       Long caseId,
                                       Long startTimeMs,
                                       Long endTimeMs,
                                       Long expendTimeMs) {
        if (reportDTO == null || reportDTO.getProjectId() == null) {
            return;
        }
        try {
            NotifyConfigDTO config = notifyConfigService.get(reportDTO.getProjectId(),
                    NotifyConfigServiceImpl.CHANNEL_FEISHU);
            if (config == null || config.getEnabled() == null || config.getEnabled() != 1) {
                return;
            }
            if (!StringUtils.hasText(config.getWebhook())) {
                log.warn("飞书通知已启用但未配置 Webhook，projectId={}", reportDTO.getProjectId());
                return;
            }

            Long resolvedCaseId = caseId != null ? caseId : reportDTO.getCaseId();
            Long resolvedStart = startTimeMs != null ? startTimeMs : reportDTO.getStartTime();
            Long resolvedEnd = endTimeMs;
            if (resolvedEnd == null && resolvedStart != null && expendTimeMs != null) {
                resolvedEnd = resolvedStart + expendTimeMs;
            }
            if (resolvedEnd == null) {
                resolvedEnd = reportDTO.getEndTime();
            }

            Map<String, Object> body = new HashMap<>(2);
            body.put("msg_type", "interactive");
            body.put("card", buildCard(reportDTO, testType, passed, quantity, passQuantity, failQuantity,
                    resolvedCaseId, resolvedStart, resolvedEnd, expendTimeMs));

            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.getWebhook().trim()))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("飞书通知推送失败 status={} body={}", response.statusCode(), response.body());
            } else {
                log.info("飞书通知推送成功 reportId={} projectId={} resp={}",
                        reportDTO.getId(), reportDTO.getProjectId(), response.body());
            }
        } catch (Exception e) {
            log.error("飞书通知推送异常 reportId={}", reportDTO.getId(), e);
        }
    }

    private Map<String, Object> buildCard(ReportDTO reportDTO,
                                          TestTypeEnum testType,
                                          boolean passed,
                                          Integer quantity,
                                          Integer passQuantity,
                                          Integer failQuantity,
                                          Long caseId,
                                          Long startTimeMs,
                                          Long endTimeMs,
                                          Long expendTimeMs) {
        int total = quantity == null ? 0 : quantity;
        int pass = passQuantity == null ? 0 : passQuantity;
        int fail = failQuantity == null ? 0 : failQuantity;
        String typeLabel = resolveTypeLabel(testType);
        String caseName = StringUtils.hasText(reportDTO.getName()) ? reportDTO.getName() : "-";
        String projectName = resolveProjectName(reportDTO.getProjectId());
        String passRate = total <= 0 ? "0%" : String.format(Locale.ROOT, "%.1f%%", pass * 100.0 / total);
        String duration = formatDuration(expendTimeMs);

        Map<String, Object> card = new HashMap<>(4);

        Map<String, Object> config = new HashMap<>(2);
        config.put("wide_screen_mode", true);
        config.put("enable_forward", true);
        card.put("config", config);

        Map<String, Object> header = new HashMap<>(2);
        Map<String, Object> title = new HashMap<>(2);
        title.put("tag", "plain_text");
        title.put("content", String.format("Glen云测 · %s执行%s", typeLabel, passed ? "通过" : "失败"));
        header.put("title", title);
        header.put("template", passed ? "green" : "red");
        card.put("header", header);

        // 全部用双列单行字段，减少纵向空白
        List<Map<String, Object>> fields = new ArrayList<>();
        fields.add(shortField("用例名称", caseName));
        fields.add(shortField("所属项目", projectName));
        fields.add(shortField("测试类型", typeLabel));
        fields.add(shortField("执行结果", passed ? "✅ 全部通过" : "❌ 存在失败"));
        fields.add(shortField("通过率", passRate));
        fields.add(shortField("执行耗时", duration));
        fields.add(shortField("步骤统计", String.format("总数 %d / 通过 %d / 失败 %d", total, pass, fail)));
        fields.add(shortField("报告 ID", reportDTO.getId() == null ? "-" : String.valueOf(reportDTO.getId())));
        fields.add(shortField("用例 ID", caseId == null ? "-" : String.valueOf(caseId)));
        fields.add(shortField("项目 ID", String.valueOf(reportDTO.getProjectId())));
        fields.add(shortField("开始时间", formatEpoch(startTimeMs)));
        fields.add(shortField("结束时间", formatEpoch(endTimeMs)));

        List<Object> elements = new ArrayList<>();
        Map<String, Object> fieldBlock = new HashMap<>(2);
        fieldBlock.put("tag", "div");
        fieldBlock.put("fields", fields);
        elements.add(fieldBlock);

        String reportUrl = buildReportUrl(testType, reportDTO.getId());
        if (StringUtils.hasText(reportUrl)) {
            Map<String, Object> button = new HashMap<>(4);
            button.put("tag", "button");
            button.put("type", passed ? "primary" : "danger");
            button.put("text", Map.of("tag", "plain_text", "content", "查看测试报告"));
            button.put("url", reportUrl);

            Map<String, Object> actions = new HashMap<>(2);
            actions.put("tag", "action");
            actions.put("actions", List.of(button));
            elements.add(actions);
        }

        Map<String, Object> note = new HashMap<>(2);
        note.put("tag", "note");
        note.put("elements", List.of(Map.of(
                "tag", "plain_text",
                "content", "Glen 自动化云测平台 · 飞书 Webhook"
        )));
        elements.add(note);

        card.put("elements", elements);
        return card;
    }

    private Map<String, Object> shortField(String label, String value) {
        Map<String, Object> text = new HashMap<>(2);
        text.put("tag", "lark_md");
        // 单行：标签与值同一行，显著压缩高度
        text.put("content", "**" + label + "：** " + escapeMd(value));
        Map<String, Object> field = new HashMap<>(2);
        field.put("is_short", true);
        field.put("text", text);
        return field;
    }

    private String buildReportUrl(TestTypeEnum testType, Long reportId) {
        if (!StringUtils.hasText(frontendBaseUrl) || reportId == null) {
            return null;
        }
        String base = frontendBaseUrl.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String type = switch (testType == null ? TestTypeEnum.UI : testType) {
            case API -> "API";
            case STRESS -> "STRESS";
            case UI -> "UI";
        };
        String path = switch (testType == null ? TestTypeEnum.UI : testType) {
            case API -> "/report/interface/details";
            case STRESS -> "/report/stress/details";
            case UI -> "/report/ui/details";
        };
        // 必须带 type，详情页拉取明细依赖该参数
        return base + "/#" + path + "?id=" + reportId + "&type=" + type;
    }

    private String resolveProjectName(Long projectId) {
        try {
            ProjectDO project = projectMapper.selectById(projectId);
            if (project != null && StringUtils.hasText(project.getName())) {
                return project.getName();
            }
        } catch (Exception e) {
            log.debug("查询项目名称失败 projectId={}", projectId, e);
        }
        return "项目#" + projectId;
    }

    private String resolveTypeLabel(TestTypeEnum testType) {
        if (testType == null) {
            return "用例";
        }
        return switch (testType) {
            case API -> "接口测试";
            case UI -> "UI测试";
            case STRESS -> "性能测试";
        };
    }

    private String formatDuration(Long ms) {
        if (ms == null || ms < 0) {
            return "-";
        }
        if (ms < 1000) {
            return ms + " ms";
        }
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long millis = ms % 1000;
        if (minutes > 0) {
            return String.format(Locale.ROOT, "%d分%d.%03d秒", minutes, seconds, millis);
        }
        return String.format(Locale.ROOT, "%d.%03d秒", seconds, millis);
    }

    private String formatEpoch(Long epochMs) {
        if (epochMs == null || epochMs <= 0) {
            return "-";
        }
        return TIME_FMT.format(Instant.ofEpochMilli(epochMs));
    }

    private String escapeMd(String raw) {
        if (raw == null) {
            return "-";
        }
        return raw.replace("*", "\\*").replace("~", "\\~");
    }
}
