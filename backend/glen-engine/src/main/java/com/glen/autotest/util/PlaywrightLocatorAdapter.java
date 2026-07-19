package com.glen.autotest.util;

import com.glen.autotest.model.UiAiCaseStepDO;

/**
 * 将元素库/Selenium 语义定位转换为 Playwright 语义，便于 AI 用例复用 ui_element。
 */
public final class PlaywrightLocatorAdapter {

    private PlaywrightLocatorAdapter() {
    }

    public record LocatorSpec(String locationType, String locationExpress) {
    }

    public static LocatorSpec toPlaywright(String locationType, String locationExpress) {
        String type = locationType == null ? "" : locationType.trim().toUpperCase();
        String express = locationExpress == null ? "" : locationExpress.trim();
        if (type.isEmpty()) {
            return new LocatorSpec(type, express);
        }
        return switch (type) {
            case "CSS_SELECTOR", "XPATH", "TEXT", "TEST_ID" -> new LocatorSpec(type, express);
            case "ID" -> new LocatorSpec("CSS_SELECTOR", express.startsWith("#") ? express : "#" + express);
            case "NAME" -> new LocatorSpec("CSS_SELECTOR", "[name=\"" + express + "\"]");
            case "CLASS_NAME" -> {
                String cls = express.replaceAll("\\s+", ".").replaceAll("^\\.+", "");
                yield new LocatorSpec("CSS_SELECTOR", cls.startsWith(".") ? cls : "." + cls);
            }
            case "TAG_NAME" -> new LocatorSpec("CSS_SELECTOR", express);
            case "LINK_TEXT", "PARTIAL_LINK_TEXT" -> new LocatorSpec("TEXT", express);
            default -> new LocatorSpec("CSS_SELECTOR", express);
        };
    }

    /** 保存/执行前规范化步骤定位字段 */
    public static void normalizeStep(UiAiCaseStepDO step) {
        if (step == null) {
            return;
        }
        if (step.getLocationType() != null || step.getLocationExpress() != null) {
            LocatorSpec spec = toPlaywright(step.getLocationType(), step.getLocationExpress());
            step.setLocationType(spec.locationType());
            step.setLocationExpress(spec.locationExpress());
        }
        if (step.getTargetLocationType() != null || step.getTargetLocationExpress() != null) {
            LocatorSpec spec = toPlaywright(step.getTargetLocationType(), step.getTargetLocationExpress());
            step.setTargetLocationType(spec.locationType());
            step.setTargetLocationExpress(spec.locationExpress());
        }
    }
}
