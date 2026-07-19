package com.glen.autotest.req.ui;

import lombok.Data;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素模块更新请求
 * @Author Glen Team
 * @Version 1.0
 **/
@Data
public class UiPwElementModuleUpdateReq {
    private Long id;
    private Long projectId;
    private String name;
    private String description;
}
