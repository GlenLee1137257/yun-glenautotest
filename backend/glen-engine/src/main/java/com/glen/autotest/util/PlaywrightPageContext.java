package com.glen.autotest.util;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Video;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * AI用例管理-Playwright执行上下文（线程隔离），与SeleniumWebdriverContext完全独立
 */
@Slf4j
public class PlaywrightPageContext {

    private static final ThreadLocal<Holder> THREAD_LOCAL = new ThreadLocal<>();

    public static Page get() {
        Holder holder = THREAD_LOCAL.get();
        return holder == null ? null : holder.getPage();
    }

    public static void set(Playwright playwright, Browser browser, BrowserContext context, Page page, Path videoDir) {
        THREAD_LOCAL.set(new Holder(playwright, browser, context, page, videoDir));
    }

    /**
     * 关闭浏览器并返回录屏文件路径（若启用了 recordVideo）
     */
    public static Path closeAndGetVideoPath() {
        Holder holder = THREAD_LOCAL.get();
        if (holder == null) {
            return null;
        }
        Path videoPath = null;
        try {
            Video video = holder.getPage() != null ? holder.getPage().video() : null;
            if (holder.getPage() != null) {
                try {
                    holder.getPage().close();
                } catch (Exception ignored) {
                }
            }
            if (holder.getContext() != null) {
                try {
                    holder.getContext().close();
                } catch (Exception ignored) {
                }
            }
            if (video != null) {
                try {
                    videoPath = video.path();
                } catch (Exception e) {
                    log.warn("获取 Playwright 录屏路径失败: {}", e.getMessage());
                }
            }
        } finally {
            try {
                if (holder.getBrowser() != null) {
                    holder.getBrowser().close();
                }
            } catch (Exception ignored) {
            }
            try {
                if (holder.getPlaywright() != null) {
                    holder.getPlaywright().close();
                }
            } catch (Exception ignored) {
            }
        }
        return videoPath;
    }

    public static void cleanupVideoDir(Path videoDir) {
        if (videoDir == null || !Files.exists(videoDir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(videoDir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException e) {
            log.warn("清理录屏临时目录失败: {}", videoDir, e);
        }
    }

    public static Path getVideoDir() {
        Holder holder = THREAD_LOCAL.get();
        return holder == null ? null : holder.getVideoDir();
    }

    /** 兼容旧调用：仅关闭，不取录屏 */
    public static void close() {
        closeAndGetVideoPath();
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }

    @Data
    @AllArgsConstructor
    private static class Holder {
        private Playwright playwright;
        private Browser browser;
        private BrowserContext context;
        private Page page;
        private Path videoDir;
    }
}
