package com.glen.autotest.util;

import com.glen.autotest.dto.PlaywrightCodegenStepDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 将 Playwright Codegen（JS/TS/Python）脚本解析为本平台步骤结构。
 * M1：支持打开、点击、输入、按键、勾选、下拉、常见断言。
 */
@Slf4j
public final class PlaywrightCodegenParser {

    private PlaywrightCodegenParser() {
    }

    private static final Pattern LINE_SPLIT = Pattern.compile("\\r?\\n");

    // page.goto('url') / page.goto("url")
    private static final Pattern GOTO = Pattern.compile(
            "(?:await\\s+)?page\\.goto\\(\\s*([\"'])(.*?)\\1", Pattern.CASE_INSENSITIVE);
    private static final Pattern GO_BACK = Pattern.compile(
            "(?:await\\s+)?page\\.goBack\\(", Pattern.CASE_INSENSITIVE);
    private static final Pattern RELOAD = Pattern.compile(
            "(?:await\\s+)?page\\.reload\\(", Pattern.CASE_INSENSITIVE);

    // page.locator('sel')[.first()|.nth(n)].action(...)
    private static final Pattern LOCATOR_ACTION = Pattern.compile(
            "(?:await\\s+)?page\\.locator\\(\\s*([\"'`])(.*?)\\1\\s*\\)(?:\\s*\\.\\s*(?:first\\(\\s*\\)|nth\\(\\s*\\d+\\s*\\)|last\\(\\s*\\)))?\\s*\\.\\s*(click|dblclick|fill|press|check|uncheck|selectOption|type)\\s*\\((.*)\\)\\s*;?",
            Pattern.CASE_INSENSITIVE);

    // page.getByRole('button', { name: 'Login' })[.first()].click()
    private static final Pattern GET_BY_ROLE = Pattern.compile(
            "(?:await\\s+)?page\\.getByRole\\(\\s*([\"'])(\\w+)\\1\\s*,\\s*\\{([^}]*)\\}\\s*\\)(?:\\s*\\.\\s*(?:first\\(\\s*\\)|nth\\(\\s*\\d+\\s*\\)|last\\(\\s*\\)))?\\s*\\.\\s*(click|dblclick|fill|press|check|uncheck)\\s*\\((.*)\\)\\s*;?",
            Pattern.CASE_INSENSITIVE);

    // page.getByText('x').click()
    private static final Pattern GET_BY_TEXT = Pattern.compile(
            "(?:await\\s+)?page\\.getByText\\(\\s*([\"'`])(.*?)\\1\\s*(?:,[^)]*)?\\)(?:\\s*\\.\\s*(?:first\\(\\s*\\)|nth\\(\\s*\\d+\\s*\\)|last\\(\\s*\\)))?\\s*\\.\\s*(click|dblclick|fill|press)\\s*\\((.*)\\)\\s*;?",
            Pattern.CASE_INSENSITIVE);

    // page.getByTestId('id').fill('v')
    private static final Pattern GET_BY_TEST_ID = Pattern.compile(
            "(?:await\\s+)?page\\.getByTestId\\(\\s*([\"'`])(.*?)\\1\\s*\\)(?:\\s*\\.\\s*(?:first\\(\\s*\\)|nth\\(\\s*\\d+\\s*\\)|last\\(\\s*\\)))?\\s*\\.\\s*(click|dblclick|fill|press|check|uncheck)\\s*\\((.*)\\)\\s*;?",
            Pattern.CASE_INSENSITIVE);

    // page.getByLabel / getByPlaceholder
    private static final Pattern GET_BY_LABEL = Pattern.compile(
            "(?:await\\s+)?page\\.getBy(?:Label|Placeholder)\\(\\s*([\"'`])(.*?)\\1\\s*(?:,[^)]*)?\\)(?:\\s*\\.\\s*(?:first\\(\\s*\\)|nth\\(\\s*\\d+\\s*\\)|last\\(\\s*\\)))?\\s*\\.\\s*(click|fill|press)\\s*\\((.*)\\)\\s*;?",
            Pattern.CASE_INSENSITIVE);

    // expect(page.locator('sel')).toHaveText('x') / toContainText
    private static final Pattern EXPECT_LOCATOR_TEXT = Pattern.compile(
            "(?:await\\s+)?expect\\(\\s*page\\.locator\\(\\s*([\"'`])(.*?)\\1\\s*\\)\\s*\\)\\s*\\.\\s*(toHaveText|toContainText)\\s*\\(\\s*([\"'`])(.*?)\\4",
            Pattern.CASE_INSENSITIVE);

    // expect(page.getByText('x')).toBeVisible()
    private static final Pattern EXPECT_GET_BY_TEXT_VISIBLE = Pattern.compile(
            "(?:await\\s+)?expect\\(\\s*page\\.getByText\\(\\s*([\"'`])(.*?)\\1\\s*(?:,[^)]*)?\\)\\s*\\)\\s*\\.\\s*toBeVisible\\(",
            Pattern.CASE_INSENSITIVE);

    // expect(page.locator('sel')).toBeVisible()
    private static final Pattern EXPECT_LOCATOR_VISIBLE = Pattern.compile(
            "(?:await\\s+)?expect\\(\\s*page\\.locator\\(\\s*([\"'`])(.*?)\\1\\s*\\)\\s*\\)\\s*\\.\\s*toBeVisible\\(",
            Pattern.CASE_INSENSITIVE);

    // expect(page).toHaveURL('...') / toHaveURL(/.../)
    private static final Pattern EXPECT_PAGE_URL = Pattern.compile(
            "(?:await\\s+)?expect\\(\\s*page\\s*\\)\\s*\\.\\s*toHaveURL\\(\\s*(?:/(.+?)/|([\"'`])(.*?)\\2)\\s*\\)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern EXPECT_PAGE_TITLE = Pattern.compile(
            "(?:await\\s+)?expect\\(\\s*page\\s*\\)\\s*\\.\\s*toHaveTitle\\(\\s*([\"'`])(.*?)\\1",
            Pattern.CASE_INSENSITIVE);

    // Python: page.goto("url")
    private static final Pattern PY_GOTO = Pattern.compile(
            "page\\.goto\\(\\s*([\"'])(.*?)\\1", Pattern.CASE_INSENSITIVE);
    private static final Pattern PY_LOCATOR_ACTION = Pattern.compile(
            "page\\.locator\\(\\s*([\"'])(.*?)\\1\\s*\\)\\s*\\.\\s*(click|dblclick|fill|press|check|uncheck|select_option|type)\\s*\\((.*)\\)\\s*",
            Pattern.CASE_INSENSITIVE);

    public static List<PlaywrightCodegenStepDTO> parse(String script) {
        List<PlaywrightCodegenStepDTO> steps = new ArrayList<>();
        if (script == null || script.isBlank()) {
            return steps;
        }
        String[] lines = LINE_SPLIT.split(script);
        int num = 1;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("//") || line.startsWith("#")
                    || line.startsWith("import ") || line.startsWith("from ")
                    || line.startsWith("test(") || line.startsWith("async ")
                    || line.equals("{") || line.equals("}") || line.startsWith("});")) {
                continue;
            }
            // 合并被拆行的简单情况：行尾无分号且下一逻辑在同行已完整时忽略
            PlaywrightCodegenStepDTO step = parseLine(line, num);
            if (step != null) {
                steps.add(step);
                num++;
            }
        }
        return steps;
    }

    private static PlaywrightCodegenStepDTO parseLine(String line, int num) {
        Matcher m;

        m = GOTO.matcher(line);
        if (m.find()) {
            return build(num, "打开页面", "PAGE_GOTO", null, null, unesc(m.group(2)), null, "打开 " + unesc(m.group(2)));
        }
        m = PY_GOTO.matcher(line);
        if (m.find() && !line.contains("await")) {
            return build(num, "打开页面", "PAGE_GOTO", null, null, unesc(m.group(2)), null, "打开 " + unesc(m.group(2)));
        }
        if (GO_BACK.matcher(line).find()) {
            return build(num, "浏览器后退", "PAGE_BACK", null, null, null, null, "浏览器后退");
        }
        if (RELOAD.matcher(line).find()) {
            return build(num, "刷新页面", "PAGE_REFRESH", null, null, null, null, "刷新页面");
        }

        m = EXPECT_LOCATOR_TEXT.matcher(line);
        if (m.find()) {
            String op = m.group(3).equalsIgnoreCase("toHaveText") ? "ASSERT_TEXT_EQUAL" : "ASSERT_TEXT_CONTAIN";
            String name = op.equals("ASSERT_TEXT_EQUAL") ? "断言文本相等" : "断言文本包含";
            return build(num, name, op, "CSS_SELECTOR", unesc(m.group(2)), null, unesc(m.group(5)), name);
        }
        m = EXPECT_LOCATOR_VISIBLE.matcher(line);
        if (m.find()) {
            return build(num, "断言元素可见", "ASSERT_VISIBLE", "CSS_SELECTOR", unesc(m.group(2)), null, null, "断言元素可见");
        }
        m = EXPECT_GET_BY_TEXT_VISIBLE.matcher(line);
        if (m.find()) {
            return build(num, "断言文案可见", "ASSERT_VISIBLE", "TEXT", unesc(m.group(2)), null, null, "断言文案可见");
        }
        m = EXPECT_PAGE_URL.matcher(line);
        if (m.find()) {
            String expect = m.group(1) != null ? m.group(1) : unesc(m.group(3));
            expect = expect.replaceAll("^\\.\\*", "").replaceAll("\\.\\*$", "");
            expect = expect.replaceAll("^\\^", "").replaceAll("\\$$", "");
            return build(num, "断言URL包含", "ASSERT_URL_CONTAIN", null, null, null, expect, "断言URL包含");
        }
        m = EXPECT_PAGE_TITLE.matcher(line);
        if (m.find()) {
            return build(num, "断言标题相等", "ASSERT_TITLE_EQUAL", null, null, null, unesc(m.group(2)), "断言标题相等");
        }

        m = LOCATOR_ACTION.matcher(line);
        if (m.find()) {
            return fromAction(num, "CSS_SELECTOR", unesc(m.group(2)), m.group(3), m.group(4));
        }
        m = PY_LOCATOR_ACTION.matcher(line);
        if (m.find()) {
            String action = m.group(3).equalsIgnoreCase("select_option") ? "selectOption" : m.group(3);
            return fromAction(num, "CSS_SELECTOR", unesc(m.group(2)), action, m.group(4));
        }
        m = GET_BY_TEST_ID.matcher(line);
        if (m.find()) {
            return fromAction(num, "TEST_ID", unesc(m.group(2)), m.group(3), m.group(4));
        }
        m = GET_BY_TEXT.matcher(line);
        if (m.find()) {
            return fromAction(num, "TEXT", unesc(m.group(2)), m.group(3), m.group(4));
        }
        m = GET_BY_LABEL.matcher(line);
        if (m.find()) {
            // Label/Placeholder 转成可执行的 TEXT（按可见文案）或保留描述
            return fromAction(num, "TEXT", unesc(m.group(2)), m.group(3), m.group(4));
        }
        m = GET_BY_ROLE.matcher(line);
        if (m.find()) {
            String name = extractNameOption(m.group(3));
            if (name == null || name.isBlank()) {
                name = m.group(2);
            }
            return fromAction(num, "TEXT", name, m.group(4), m.group(5));
        }

        return null;
    }

    private static PlaywrightCodegenStepDTO fromAction(int num, String locationType, String locationExpress,
                                                       String action, String argsRaw) {
        String act = action == null ? "" : action.toLowerCase();
        String arg = firstStringArg(argsRaw);
        return switch (act) {
            case "click" -> build(num, "点击元素", "CLICK", locationType, locationExpress, null, null,
                    "点击 " + locationExpress);
            case "dblclick" -> build(num, "双击元素", "DOUBLE_CLICK", locationType, locationExpress, null, null,
                    "双击 " + locationExpress);
            case "fill", "type" -> build(num, "输入文本", "FILL", locationType, locationExpress, arg, null,
                    "输入到 " + locationExpress);
            case "press" -> build(num, "按键", "PRESS_KEY", locationType, locationExpress, arg, null,
                    "按键 " + arg);
            case "check" -> build(num, "勾选", "CHECK", locationType, locationExpress, null, null,
                    "勾选 " + locationExpress);
            case "uncheck" -> build(num, "取消勾选", "UNCHECK", locationType, locationExpress, null, null,
                    "取消勾选 " + locationExpress);
            case "selectoption" -> build(num, "下拉选择", "SELECT_OPTION", locationType, locationExpress, arg, null,
                    "下拉选择 " + locationExpress);
            default -> null;
        };
    }

    private static PlaywrightCodegenStepDTO build(int num, String name, String operationType,
                                                  String locationType, String locationExpress,
                                                  String value, String expectValue, String description) {
        return PlaywrightCodegenStepDTO.builder()
                .num(num)
                .name(name)
                .operationType(operationType)
                .locationType(locationType == null ? "" : locationType)
                .locationExpress(locationExpress == null ? "" : locationExpress)
                .targetLocationType("")
                .targetLocationExpress("")
                .value(value == null ? "" : value)
                .expectKey("")
                .expectValue(expectValue == null ? "" : expectValue)
                .description(description == null ? name : description)
                .isScreenshot(false)
                .isContinue(true)
                .build();
    }

    private static String extractNameOption(String options) {
        if (options == null) {
            return null;
        }
        Matcher m = Pattern.compile("name\\s*:\\s*([\"'`])(.*?)\\1", Pattern.CASE_INSENSITIVE).matcher(options);
        if (m.find()) {
            return unesc(m.group(2));
        }
        return null;
    }

    private static String firstStringArg(String args) {
        if (args == null) {
            return "";
        }
        String trimmed = args.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        Matcher m = Pattern.compile("^([\"'`])(.*?)\\1", Pattern.DOTALL).matcher(trimmed);
        if (m.find()) {
            return unesc(m.group(2));
        }
        // selectOption({ label: 'x' }) / { value: 'x' }
        Matcher named = Pattern.compile("(?:label|value)\\s*:\\s*([\"'`])(.*?)\\1", Pattern.CASE_INSENSITIVE)
                .matcher(trimmed);
        if (named.find()) {
            return unesc(named.group(2));
        }
        return trimmed.replaceAll("[\\)\\s;]+$", "");
    }

    private static String unesc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\\"", "\"")
                .replace("\\'", "'")
                .replace("\\\\", "\\");
    }
}
