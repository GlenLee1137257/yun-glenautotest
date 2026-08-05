package com.glen.autotest.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.annotation.Resource;
import com.glen.autotest.controller.req.*;
import com.glen.autotest.dto.AccountDTO;
import com.glen.autotest.service.AccountService;
import com.glen.autotest.service.RoleService;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Glen AutoTest Platform
 *
 * @Description
 * @Author Glen Team
 * @Remark Glen AutoTest Platform
 * @Version 1.0
 **/
@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    @Resource
    private AccountService accountService;

    @Resource
    private RoleService roleService;

    /**
     * 分页查看账号列表
     */
    @PostMapping("page")
    public JsonData page(@RequestBody AccountPageReq req) {
        Map<String, Object> pageInfo = accountService.page(req);
        return JsonData.buildSuccess(pageInfo);
    }


    /**
     * 根据id删除
     */
    @PostMapping("del")
    public JsonData delete(@RequestBody AccountDelReq req) {
        int rows = accountService.del(req);
        return JsonData.buildSuccess(rows);
    }


    /**
     * 更新账号状态
     *
     * @param req
     * @return
     */
    @PostMapping("update")
    public JsonData updateAccountStatus(@RequestBody AccountUpdateReq req) {

        int rows = accountService.updateAccountStatus(req);
        return JsonData.buildSuccess(rows);
    }


    /**
     * 注册接口
     */
    @PostMapping("register")
    public JsonData register(@RequestBody AccountRegisterReq req) {
        int rows = accountService.register(req);
        if (rows <= 0) {
            return JsonData.buildError("注册失败");
        }
        return JsonData.buildSuccess(rows);
    }


    /**
     * 登录接口
     * JWT
     * @return
     */
    @PostMapping("login")
    public JsonData login(@RequestBody AccountLoginReq req) {

        AccountDTO accountDTO = accountService.login(req);
        if (accountDTO != null) {
            //登录
            StpUtil.login(accountDTO.getId());
            SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
            return JsonData.buildSuccess(tokenInfo);
        } else {
            return JsonData.buildError("账号或密码错误");
        }
    }


    /**
     * 退出登录接口
     */
    @GetMapping("logout")
    public JsonData logout() {
        StpUtil.logout();
        return JsonData.buildSuccess();
    }


    /**
     * 根据登录账号获取角色信息
     * @return
     */
    @GetMapping("findLoginAccountRole")
    public JsonData findLoginAccountRole(){
        Long accountId = Long.parseLong(StpUtil.getLoginId().toString());
        AccountDTO accountDTO = roleService.getAccountWithRoleByAccountId(accountId);
        return JsonData.buildSuccess(accountDTO);
    }

    /**
     * 当前登录用户修改密码
     */
    @PostMapping("updatePassword")
    public JsonData updatePassword(@RequestBody AccountUpdatePasswordReq req) {
        Long accountId = Long.parseLong(StpUtil.getLoginId().toString());
        int rows = accountService.updatePassword(accountId, req);
        if (rows == -1) {
            return JsonData.buildError("旧密码不正确");
        }
        if (rows == -2) {
            return JsonData.buildError("未找到登录账号信息");
        }
        if (rows <= 0) {
            return JsonData.buildError("修改密码失败，请检查参数");
        }
        return JsonData.buildSuccess(rows);
    }



}
