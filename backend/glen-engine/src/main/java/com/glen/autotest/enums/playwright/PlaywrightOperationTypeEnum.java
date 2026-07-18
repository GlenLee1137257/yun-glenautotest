package com.glen.autotest.enums.playwright;

/**
 * AI用例管理-Playwright操作类型枚举
 * 与Selenium的SeleniumOperationTypeEnum完全独立，语义对齐Playwright for Java的API
 */
public enum PlaywrightOperationTypeEnum {

    /**
     * 打开网址
     */
    PAGE_GOTO,

    /**
     * 后退
     */
    PAGE_BACK,

    /**
     * 前进
     */
    PAGE_FORWARD,

    /**
     * 刷新
     */
    PAGE_REFRESH,

    /**
     * 关闭页面
     */
    PAGE_CLOSE,


    /**
     * 点击
     */
    CLICK,

    /**
     * 双击
     */
    DOUBLE_CLICK,

    /**
     * 右键点击
     */
    RIGHT_CLICK,

    /**
     * 鼠标悬停
     */
    HOVER,

    /**
     * 拖拽到目标元素
     */
    DRAG_TO,


    /**
     * 输入文本（自动清空后填充）
     */
    FILL,

    /**
     * 按下键盘键（如Enter、Tab）
     */
    PRESS_KEY,

    /**
     * 勾选复选框/单选框
     */
    CHECK,

    /**
     * 取消勾选
     */
    UNCHECK,

    /**
     * 下拉框选择
     */
    SELECT_OPTION,


    /**
     * 强制等待（毫秒）
     */
    WAIT_TIMEOUT,

    /**
     * 等待元素出现
     */
    WAIT_FOR_SELECTOR,


    /**
     * 断言元素可见
     */
    ASSERT_VISIBLE,

    /**
     * 断言元素隐藏
     */
    ASSERT_HIDDEN,

    /**
     * 断言元素存在
     */
    ASSERT_EXIST,

    /**
     * 断言元素不存在
     */
    ASSERT_NOT_EXIST,

    /**
     * 断言元素文本相等
     */
    ASSERT_TEXT_EQUAL,

    /**
     * 断言元素文本包含
     */
    ASSERT_TEXT_CONTAIN,

    /**
     * 断言网页标题相等
     */
    ASSERT_TITLE_EQUAL,

    /**
     * 断言网页URL相等
     */
    ASSERT_URL_EQUAL,

    /**
     * 断言网页URL包含
     */
    ASSERT_URL_CONTAIN;
}
