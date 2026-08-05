package com.glen.autotest.controller.common;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import com.glen.autotest.dto.common.CiTriggerResultDTO;
import com.glen.autotest.exception.BizException;
import com.glen.autotest.req.common.CiTriggerReq;
import com.glen.autotest.service.common.CiTriggerService;
import com.glen.autotest.util.JsonData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CI / Webhook 触发入口（Gitee / GitHub / GitLab 通用）
 */
@RestController
@RequestMapping("/api/v1/ci")
public class CiController {

    public static final String HEADER_CI_TOKEN = "X-CI-Token";

    @Value("${ci.trigger.token:}")
    private String ciTriggerToken;

    @Resource
    private CiTriggerService ciTriggerService;

    /**
     * 代码提交触发用例执行
     * Header: X-CI-Token: &lt;secret&gt;
     */
    @PostMapping("/trigger")
    public JsonData trigger(@RequestBody CiTriggerReq req, HttpServletRequest request) {
        auth(request);
        CiTriggerResultDTO result = ciTriggerService.trigger(req);
        return JsonData.buildSuccess(result);
    }

    private void auth(HttpServletRequest request) {
        if (!StringUtils.hasText(ciTriggerToken)) {
            throw new BizException(-1, "未配置 ci.trigger.token / CI_TRIGGER_TOKEN，拒绝触发");
        }
        String token = request.getHeader(HEADER_CI_TOKEN);
        if (!StringUtils.hasText(token)) {
            // 兼容部分平台只能自定义 Authorization
            String auth = request.getHeader("Authorization");
            if (StringUtils.hasText(auth) && auth.regionMatches(true, 0, "Bearer ", 0, 7)) {
                token = auth.substring(7).trim();
            }
        }
        if (!ciTriggerToken.equals(token)) {
            throw new BizException(-1, "CI Token 无效");
        }
    }
}
