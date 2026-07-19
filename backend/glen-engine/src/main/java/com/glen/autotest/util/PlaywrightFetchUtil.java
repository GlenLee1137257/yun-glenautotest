package com.glen.autotest.util;

import com.glen.autotest.enums.BizCodeEnum;
import com.glen.autotest.enums.playwright.PlaywrightBrowserEnum;
import com.glen.autotest.enums.playwright.PlaywrightLocatorEnum;
import com.glen.autotest.exception.BizException;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * AI用例管理-Playwright浏览器/元素获取工具类，与SeleniumFetchUtil完全独立
 */
@Slf4j
public class PlaywrightFetchUtil {

    /**
     * 启动浏览器并创建一个新页面，同时把 Playwright/Browser/Page 保存到线程上下文，方便执行引擎统一关闭
     */
    public static Page launchPage(String browserName, Integer headlessMode) {
        PlaywrightBrowserEnum browserEnum;
        try {
            browserEnum = PlaywrightBrowserEnum.valueOf((browserName == null || browserName.isBlank()) ? "CHROMIUM" : browserName.toUpperCase());
        } catch (Exception e) {
            throw new BizException(BizCodeEnum.UI_UNSUPPORTED_BROWSER_DRIVER);
        }

        // 无头模式：用户选择优先 > DISPLAY环境变量检测
        boolean useHeadless;
        if (headlessMode != null) {
            useHeadless = headlessMode == 1;
        } else {
            String display = System.getenv("DISPLAY");
            useHeadless = (display == null || display.isEmpty());
        }

        // 跳过启动时的全量浏览器下载（firefox/webkit 会因网络卡住导致执行一直 loading）
        // 仅使用本地已安装的 Chromium；缺少内核时由 launch 明确报错
        Map<String, String> env = new HashMap<>();
        env.put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
        Playwright playwright = Playwright.create(new Playwright.CreateOptions().setEnv(env));
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(useHeadless)
                .setArgs(java.util.List.of("--no-sandbox", "--disable-dev-shm-usage"));

        try {
            Browser browser = switch (browserEnum) {
                case CHROMIUM -> playwright.chromium().launch(launchOptions);
                case FIREFOX -> playwright.firefox().launch(launchOptions);
                case WEBKIT -> playwright.webkit().launch(launchOptions);
            };
            Page page = browser.newPage();
            PlaywrightPageContext.set(playwright, browser, page);
            log.info("Playwright 浏览器启动成功: browser={}, headless={}", browserEnum, useHeadless);
            return page;
        } catch (Exception e) {
            log.error("Playwright 浏览器启动失败，请确认已执行 npx playwright install 安装浏览器内核", e);
            try {
                playwright.close();
            } catch (Exception ignored) {
            }
            String detail = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            // 权限问题常见于手动解压的 Chromium 未加可执行权限
            if (detail.contains("EACCES")) {
                throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED.getCode(),
                        "Playwright 浏览器启动失败：Chromium 无执行权限(EACCES)，请对 ~/.cache/ms-playwright/chromium-*/chrome-linux/chrome 执行 chmod +x");
            }
            throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED.getCode(),
                    "Playwright 浏览器启动失败：" + detail);
        }
    }

    /**
     * 根据定位类型+表达式获取元素定位器。
     * 支持 Playwright 原生类型，以及元素库中的 Selenium By 类型（自动转换）。
     */
    public static Locator locate(String locationType, String locationExpress) {
        Page page = PlaywrightPageContext.get();
        if (page == null) {
            throw new BizException(BizCodeEnum.UI_ELEMENT_NOT_EXIST);
        }
        PlaywrightLocatorAdapter.LocatorSpec spec = PlaywrightLocatorAdapter.toPlaywright(locationType, locationExpress);
        PlaywrightLocatorEnum locatorEnum;
        try {
            locatorEnum = PlaywrightLocatorEnum.valueOf(spec.locationType());
        } catch (Exception e) {
            log.error("不支持的定位类型: raw={}, converted={}", locationType, spec.locationType());
            throw new BizException(BizCodeEnum.UI_ELEMENT_NOT_EXIST);
        }
        String express = spec.locationExpress();
        return switch (locatorEnum) {
            case CSS_SELECTOR -> page.locator(express);
            case XPATH -> {
                String xpath = express.startsWith("xpath=") ? express : "xpath=" + express;
                yield page.locator(xpath);
            }
            case TEXT -> page.getByText(express);
            case TEST_ID -> page.getByTestId(express);
        };
    }
}
