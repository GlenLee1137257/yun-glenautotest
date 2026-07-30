package com.glen.autotest.req.ui;

import lombok.Data;

/**
 * 解析 Playwright Codegen 脚本请求
 */
@Data
public class PlaywrightCodegenParseReq {
    /**
     * codegen 产出的 JS/TS/Python 脚本全文（或片段）
     */
    private String script;
}
