package com.glen.autotest.service.common.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * AI 智能体服务 — 调用 DeepSeek API 将自然语言转换为 UI 测试步骤
 */
@Service
@Slf4j
public class AiService {

    /** DeepSeek API Key：通过配置/环境变量注入，禁止在代码中硬编码 */
    @Value("${ai.deepseek.api-key:}")
    private String apiKey;

    @Value("${ai.deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final String SYSTEM_PROMPT = """
            你是一个自动化测试专家，擅长将自然语言描述转换为 UI 自动化测试步骤。
            你需要分析用户的描述，生成结构化的 JSON 步骤列表。

            ## 可用操作类型及说明：
            - BROWSER_OPEN: 打开网址（value 填 URL）
            - KEYBOARD_INPUT: 输入文本（value 填输入内容）
            - KEYBOARD_CLEAR: 清空输入框
            - KEYBOARD_SUBMIT: 表单提交
            - MOUSE_LEFT_CLICK: 鼠标左键单击
            - MOUSE_DOUBLE_CLICK: 鼠标左键双击
            - MOUSE_RIGHT_CLICK: 鼠标右键点击
            - MOUSE_MOVE_TO_ELEMENT: 鼠标移入元素
            - MOUSE_DRAG_ELEMENT_TO_ELEMENT: 拖拽元素到目标元素
            - BROWSER_REFRESH: 刷新页面
            - BROWSER_BACK: 浏览器后退
            - BROWSER_FORWARD: 浏览器前进
            - BROWSER_MAXIMIZE: 最大化窗口
            - BROWSER_CLOSE: 关闭窗口
            - WAIT_FORCE: 强制等待（value 填毫秒数）
            - WAIT_HIDE: 隐式等待
            - ASSERTION_ELEMENT_EXIST: 元素存在
            - ASSERTION_ELEMENT_NOT_EXIST: 元素不存在
            - ASSERTION_ELEMENT_VISIBLE: 元素可见
            - ASSERTION_ELEMENT_INVISIBLE: 元素不可见
            - ASSERTION_ELEMENT_TEXT_EQUAL: 元素文本相等
            - ASSERTION_ELEMENT_TEXT_CONTAIN: 元素文本包含
            - ASSERTION_BROWSER_TITLE_EQUAL: 网页标题相等
            - ASSERTION_BROWSER_URL_EQUAL: 网页 URL 相等

            ## 定位方式：
            - ID: 通过 id 属性定位
            - NAME: 通过 name 属性定位
            - CLASS_NAME: 通过 class 定位
            - CSS_SELECTOR: CSS 选择器
            - XPATH: XPath 表达式（最灵活）
            - LINK_TEXT: 链接文本
            - PARTIAL_LINK_TEXT: 部分链接文本
            - TAG_NAME: 标签名

            ## 你必须输出一个 JSON 数组，每个元素包含以下字段：
            - num: 步骤序号（从 1 开始）
            - name: 步骤描述（简短的中文名称）
            - operationType: 操作类型（从上面选择）
            - locationType: 元素定位方式（如果不需要定位则省略）
            - locationExpress: 元素定位表达式（如果不需要定位则省略）
            - value: 输入值/URL/等待毫秒等（按需填写）
            - description: 详细的步骤说明
            - isScreenshot: 是否截图（默认 false）
            - isContinue: 失败后是否继续（默认 true）

            ## 规则：
            1. 对于登录步骤，使用常见的用户名和密码输入框定位
            2. 对于按钮点击，优先使用文本内容定位
            3. 使用 XPATH 作为默认定位方式，因为最灵活
            4. 不要凭空编造 URL，使用占位符如 <目标网站URL>
            5. 不要假设实际的用户名密码，使用占位符说明
            6. 只返回 JSON 数组，不要包含任何解释文字
            7. isScreenshot 默认 false, isContinue 默认 true
            """;

    /**
     * Playwright 语义的系统提示词，供「AI用例管理」模块使用，与上面 Selenium 语义的 SYSTEM_PROMPT 完全独立
     */
    private static final String PLAYWRIGHT_SYSTEM_PROMPT = """
            你是一个自动化测试专家，擅长将自然语言描述转换为基于 Playwright 的 UI 自动化测试用例。
            你需要分析用户的描述，生成用例名称、用例描述，以及结构化的步骤列表。

            ## 可用操作类型及说明：
            - PAGE_GOTO: 打开网址（value 填 URL）
            - PAGE_BACK: 浏览器后退
            - PAGE_FORWARD: 浏览器前进
            - PAGE_REFRESH: 刷新页面
            - PAGE_CLOSE: 关闭页面
            - CLICK: 点击元素
            - DOUBLE_CLICK: 双击元素
            - RIGHT_CLICK: 右键点击元素
            - HOVER: 鼠标悬停到元素
            - DRAG_TO: 拖拽元素到目标元素（需要 targetLocationType/targetLocationExpress）
            - FILL: 输入文本（自动清空后填充，value 填输入内容）
            - PRESS_KEY: 按下键盘键（value 填键名，如 Enter、Tab）
            - CHECK: 勾选复选框/单选框
            - UNCHECK: 取消勾选
            - SELECT_OPTION: 下拉框选择（value 填选项值）
            - WAIT_TIMEOUT: 强制等待（value 填毫秒数）
            - WAIT_FOR_SELECTOR: 等待元素出现
            - ASSERT_VISIBLE: 断言元素可见
            - ASSERT_HIDDEN: 断言元素隐藏
            - ASSERT_EXIST: 断言元素存在
            - ASSERT_NOT_EXIST: 断言元素不存在
            - ASSERT_TEXT_EQUAL: 断言元素文本相等（expectValue 填期望文本）
            - ASSERT_TEXT_CONTAIN: 断言元素文本包含（expectValue 填期望文本）
            - ASSERT_TITLE_EQUAL: 断言网页标题相等（expectValue 填期望标题）
            - ASSERT_URL_EQUAL: 断言网页 URL 相等（expectValue 填期望URL）
            - ASSERT_URL_CONTAIN: 断言网页 URL 包含（expectValue 填期望片段）

            ## 定位方式（locationType）：
            - CSS_SELECTOR: CSS 选择器（默认优先使用）
            - XPATH: XPath 表达式
            - TEXT: 按可见文本定位
            - TEST_ID: 按 data-testid 属性定位

            ## 你必须输出一个 JSON 对象，包含以下字段：
            - caseName: 用例名称（简短中文，概括测试场景，不要使用「默认名称」）
            - caseDescription: 用例描述（一两句中文说明测试目的与覆盖点，不要使用「无描述」）
            - steps: 步骤数组，每个元素包含：
              - num: 步骤序号（从 1 开始）
              - name: 步骤描述（简短的中文名称）
              - operationType: 操作类型（从上面选择）
              - locationType: 元素定位方式（如果不需要定位则省略）
              - locationExpress: 元素定位表达式（如果不需要定位则省略）
              - targetLocationType: 拖拽目标元素定位方式（仅 DRAG_TO 需要）
              - targetLocationExpress: 拖拽目标元素定位表达式（仅 DRAG_TO 需要）
              - value: 输入值/URL/等待毫秒/按键名等（按需填写）
              - expectKey: 预期属性（断言类操作可选）
              - expectValue: 预期值（断言类操作需要）
              - description: 详细的步骤说明
              - isScreenshot: 是否截图（默认 false）
              - isContinue: 失败后是否继续（默认 true）

            ## 规则：
            1. 对于登录步骤，使用常见的用户名和密码输入框定位（如 CSS_SELECTOR: #username）
            2. 对于按钮点击，优先使用 CSS_SELECTOR 或 TEXT 定位
            3. 使用 CSS_SELECTOR 作为默认定位方式
            4. 不要凭空编造 URL，使用占位符如 <目标网站URL>
            5. 不要假设实际的用户名密码，使用占位符说明
            6. 只返回 JSON 对象，不要包含任何解释文字
            7. isScreenshot 默认 false, isContinue 默认 true
            8. caseName、caseDescription 必须根据用户描述生成有意义的内容
            """;

    public List<AiStepDTO> generateSteps(String prompt) {
        String content = callDeepSeek(SYSTEM_PROMPT, "请将以下自然语言转换为 UI 测试步骤 JSON：\n\n" + prompt);
        try {
            log.info("AI 生成步骤成功, 长度={}", content.length());
            return mapper.readValue(content, new TypeReference<List<AiStepDTO>>() {});
        } catch (Exception e) {
            log.error("AI 生成步骤解析失败", e);
            throw new RuntimeException("AI 生成步骤失败: " + e.getMessage());
        }
    }

    /**
     * 根据自然语言生成 Playwright 语义的 AI 用例（含名称、描述与步骤），供「AI用例管理」模块使用
     */
    public AiPlaywrightGenerateResult generatePlaywrightSteps(String prompt) {
        String content = callDeepSeek(PLAYWRIGHT_SYSTEM_PROMPT,
                "请将以下自然语言转换为基于 Playwright 的 UI 测试用例 JSON（含 caseName、caseDescription、steps）：\n\n" + prompt);
        try {
            log.info("AI 生成 Playwright 用例成功, 长度={}", content.length());
            content = content.trim();
            // 兼容旧格式：若模型仍返回纯数组，则包装为结果对象
            if (content.startsWith("[")) {
                List<AiPlaywrightStepDTO> steps = mapper.readValue(content, new TypeReference<List<AiPlaywrightStepDTO>>() {});
                AiPlaywrightGenerateResult result = new AiPlaywrightGenerateResult();
                result.setCaseName(deriveCaseName(prompt));
                result.setCaseDescription(deriveCaseDescription(prompt));
                result.setSteps(steps);
                return result;
            }
            AiPlaywrightGenerateResult result = mapper.readValue(content, AiPlaywrightGenerateResult.class);
            if (result.getSteps() == null) {
                result.setSteps(List.of());
            }
            if (result.getCaseName() == null || result.getCaseName().isBlank()
                    || "默认名称".equals(result.getCaseName().trim())) {
                result.setCaseName(deriveCaseName(prompt));
            }
            if (result.getCaseDescription() == null || result.getCaseDescription().isBlank()
                    || "无描述".equals(result.getCaseDescription().trim())) {
                result.setCaseDescription(deriveCaseDescription(prompt));
            }
            return result;
        } catch (Exception e) {
            log.error("AI 生成 Playwright 步骤解析失败", e);
            throw new RuntimeException("AI 生成步骤失败: " + e.getMessage());
        }
    }

    private static String deriveCaseName(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return "AI生成用例";
        }
        String oneLine = prompt.trim().replaceAll("\\s+", " ");
        return oneLine.length() > 30 ? oneLine.substring(0, 30) : oneLine;
    }

    private static String deriveCaseDescription(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return "由 AI 根据自然语言描述自动生成";
        }
        String oneLine = prompt.trim().replaceAll("\\s+", " ");
        return oneLine.length() > 200 ? oneLine.substring(0, 200) : oneLine;
    }

    private String callDeepSeek(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("未配置 DeepSeek API Key，请设置环境变量 AI_DEEPSEEK_API_KEY 或配置项 ai.deepseek.api-key");
        }
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", "deepseek-chat",
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "temperature", 0.3,
                    "max_tokens", 4096
            );

            String json = mapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.error("DeepSeek API 调用失败, status={}, body={}", response.statusCode(), response.body());
                throw new RuntimeException("AI 服务调用失败: " + response.statusCode());
            }

            DeepSeekResponse dsResp = mapper.readValue(response.body(), DeepSeekResponse.class);
            String content = dsResp.getChoices().get(0).getMessage().getContent();

            // 清理可能的 markdown 代码块标记
            content = content.trim();
            if (content.startsWith("```json")) {
                content = content.substring(7);
            }
            if (content.startsWith("```")) {
                content = content.substring(3);
            }
            if (content.endsWith("```")) {
                content = content.substring(0, content.length() - 3);
            }
            return content.trim();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI 生成步骤失败", e);
            throw new RuntimeException("AI 生成步骤失败: " + e.getMessage());
        }
    }

    // ----- Inner DTOs -----

    @Data
    public static class DeepSeekResponse {
        private List<Choice> choices;

        @Data
        public static class Choice {
            private Message message;
        }

        @Data
        public static class Message {
            private String content;
        }
    }

    @Data
    public static class AiStepDTO {
        private Integer num;
        private String name;
        private String operationType;
        private String locationType;
        private String locationExpress;
        private String value;
        private String description;
        private Boolean isScreenshot;
        private Boolean isContinue;
    }

    /**
     * Playwright 语义的 AI 生成步骤 DTO，供「AI用例管理」模块使用
     */
    @Data
    public static class AiPlaywrightStepDTO {
        private Integer num;
        private String name;
        private String operationType;
        private String locationType;
        private String locationExpress;
        private String targetLocationType;
        private String targetLocationExpress;
        private String value;
        private String expectKey;
        private String expectValue;
        private String description;
        private Boolean isScreenshot;
        private Boolean isContinue;
    }

    /**
     * Playwright AI 生成完整结果：用例元信息 + 步骤列表
     */
    @Data
    public static class AiPlaywrightGenerateResult {
        private String caseName;
        private String caseDescription;
        private List<AiPlaywrightStepDTO> steps;
    }
}
