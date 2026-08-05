package com.glen.autotest.service;

import com.glen.autotest.controller.req.*;
import com.glen.autotest.dto.AccountDTO;

import java.util.Map;

public interface AccountService {
    Map<String, Object> page(AccountPageReq req);

    int del(AccountDelReq req);

    int updateAccountStatus(AccountUpdateReq req);

    int register(AccountRegisterReq req);

    AccountDTO login(AccountLoginReq req);

    /**
     * 当前登录用户修改密码
     * @return 更新行数；-1 旧密码错误；-2 账号无登录凭证
     */
    int updatePassword(Long accountId, AccountUpdatePasswordReq req);
}
