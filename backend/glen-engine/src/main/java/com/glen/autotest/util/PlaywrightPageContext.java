package com.glen.autotest.util;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * AI用例管理-Playwright执行上下文（线程隔离），与SeleniumWebdriverContext完全独立
 */
public class PlaywrightPageContext {

    private static final ThreadLocal<Holder> THREAD_LOCAL = new ThreadLocal<>();

    public static Page get() {
        Holder holder = THREAD_LOCAL.get();
        return holder == null ? null : holder.getPage();
    }

    public static void set(Playwright playwright, Browser browser, Page page) {
        THREAD_LOCAL.set(new Holder(playwright, browser, page));
    }

    public static void close() {
        Holder holder = THREAD_LOCAL.get();
        if (holder == null) {
            return;
        }
        try {
            if (holder.getPage() != null) {
                holder.getPage().close();
            }
        } catch (Exception ignored) {
        }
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

    public static void remove() {
        THREAD_LOCAL.remove();
    }

    @Data
    @AllArgsConstructor
    private static class Holder {
        private Playwright playwright;
        private Browser browser;
        private Page page;
    }
}
