package com.glen.autotest.req.ui;

import lombok.Data;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素更新请求
 * @Author Glen Team
 * @Version 1.0
 **/
@Data
public class UiPwElementUpdateReq {
    private Long id;
    private Long projectId;
    private Long moduleId;
    private String name;
    private String description;
    private String locationType;
    private String locationExpress;
    private Long elementWait;
}
