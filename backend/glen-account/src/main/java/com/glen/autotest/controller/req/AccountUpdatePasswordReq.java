package com.glen.autotest.controller.req;

import lombok.Data;

/**
 * 当前登录用户修改密码
 */
@Data
public class AccountUpdatePasswordReq {
    /**
     * 旧密码（明文）
     */
    private String oldCredential;

    /**
     * 新密码（明文）
     */
    private String newCredential;
}
