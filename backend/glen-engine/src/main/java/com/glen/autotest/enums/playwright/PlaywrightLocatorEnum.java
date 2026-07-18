package com.glen.autotest.enums.playwright;

/**
 * AI用例管理-Playwright元素定位类型
 * 与Selenium的SeleniumByEnum完全独立
 */
public enum PlaywrightLocatorEnum {

    /**
     * CSS选择器
     */
    CSS_SELECTOR,

    /**
     * XPath表达式
     */
    XPATH,

    /**
     * 按可见文本定位（page.getByText）
     */
    TEXT,

    /**
     * 按data-testid定位（page.getByTestId）
     */
    TEST_ID;
}
