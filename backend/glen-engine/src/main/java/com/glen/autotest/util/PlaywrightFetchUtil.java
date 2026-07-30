package com.glen.autotest.util;

import com.glen.autotest.enums.BizCodeEnum;
import com.glen.autotest.enums.playwright.PlaywrightBrowserEnum;
import com.glen.autotest.enums.playwright.PlaywrightLocatorEnum;
import com.glen.autotest.exception.BizException;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * AI用例管理-Playwright浏览器/元素获取工具类，与SeleniumFetchUtil完全独立
 */
@Slf4j
public class PlaywrightFetchUtil {

    /**
     * 启动浏览器并创建页面；默认开启 recordVideo，便于执行后回放。
     */
    public static Page launchPage(String browserName, Integer headlessMode) {
        return launchPage(browserName, headlessMode, true);
    }

    public static Page launchPage(String browserName, Integer headlessMode, boolean recordVideo) {
        PlaywrightBrowserEnum browserEnum;
        try {
            browserEnum = PlaywrightBrowserEnum.valueOf((browserName == null || browserName.isBlank()) ? "CHROMIUM" : browserName.toUpperCase());
        } catch (Exception e) {
            throw new BizException(BizCodeEnum.UI_UNSUPPORTED_BROWSER_DRIVER);
        }

        boolean useHeadless = resolveHeadless(headlessMode);

        Map<String, String> env = new HashMap<>(System.getenv());
        env.put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
        Playwright playwright = Playwright.create(new Playwright.CreateOptions().setEnv(env));

        Path videoDir = null;
        try {
            Browser browser = launchBrowser(playwright, browserEnum, useHeadless);
            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                    .setViewportSize(1280, 720);
            if (recordVideo) {
                videoDir = Files.createTempDirectory("pw-record-");
                contextOptions.setRecordVideoDir(videoDir)
                        .setRecordVideoSize(1280, 720);
            }
            BrowserContext context = browser.newContext(contextOptions);
            Page page = context.newPage();
            PlaywrightPageContext.set(playwright, browser, context, page, videoDir);
            log.info("Playwright 浏览器启动成功: browser={}, headless={}, recordVideo={}, display={}",
                    browserEnum, useHeadless, recordVideo, env.getOrDefault("DISPLAY", "<empty>"));
            return page;
        } catch (Exception e) {
            String detail = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            log.error("Playwright 浏览器启动失败，请确认已安装 Chromium 内核（playwright install chromium）", e);
            try {
                playwright.close();
            } catch (Exception ignored) {
            }
            if (videoDir != null) {
                PlaywrightPageContext.cleanupVideoDir(videoDir);
            }
            if (detail.contains("EACCES")) {
                throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED.getCode(),
                        "Playwright 浏览器启动失败：Chromium 无执行权限(EACCES)，请对 ~/.cache/ms-playwright/chromium-*/chrome-linux/chrome 执行 chmod +x");
            }
            if (!useHeadless && isMissingDisplayError(detail)) {
                throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED.getCode(),
                        "用例选择了显示浏览器窗口，但当前无可用图形显示（DISPLAY）。请在服务器启动 Xvfb（例如 DISPLAY=:99）或将开关改为无头模式。原始错误：" + detail);
            }
            throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED.getCode(),
                    "Playwright 浏览器启动失败：" + detail);
        }
    }

    private static boolean resolveHeadless(Integer headlessMode) {
        String force = System.getenv("UI_HEADLESS_MODE");
        if (force != null && !force.isEmpty()) {
            return "true".equalsIgnoreCase(force) || "1".equals(force);
        }
        if (headlessMode != null) {
            return headlessMode == 1;
        }
        String display = System.getenv("DISPLAY");
        return display == null || display.isBlank();
    }

    private static boolean isMissingDisplayError(String detail) {
        if (detail == null) {
            return false;
        }
        String lower = detail.toLowerCase();
        return lower.contains("xserver")
                || lower.contains("headless: true")
                || lower.contains("xvfb-run")
                || lower.contains("platform failed to initialize")
                || lower.contains("targetclosederror");
    }

    private static Browser launchBrowser(Playwright playwright, PlaywrightBrowserEnum browserEnum, boolean headless) {
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setArgs(java.util.List.of("--no-sandbox", "--disable-dev-shm-usage"));
        return switch (browserEnum) {
            case CHROMIUM -> playwright.chromium().launch(launchOptions);
            case FIREFOX -> playwright.firefox().launch(launchOptions);
            case WEBKIT -> playwright.webkit().launch(launchOptions);
        };
    }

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
