package com.glen.autotest.controller.req;

import lombok.Data;

/**
 * Glen AutoTest Platform
 *
 * @Description
 * @Author Glen Team
 * @Remark Glen AutoTest Platform
 * @Version 1.0
 **/
@Data
public class AccountUpdateReq {
    private Long id;
    /**
     * 是否禁用：true 禁用，false 启用
     */
    private Boolean isDisabled;
}
