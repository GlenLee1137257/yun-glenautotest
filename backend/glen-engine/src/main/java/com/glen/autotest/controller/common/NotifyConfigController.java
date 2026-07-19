package com.glen.autotest.controller.common;

import jakarta.annotation.Resource;
import com.glen.autotest.req.common.NotifyConfigSaveReq;
import com.glen.autotest.service.common.NotifyConfigService;
import com.glen.autotest.service.common.impl.NotifyConfigServiceImpl;
import com.glen.autotest.util.JsonData;
import org.springframework.web.bind.annotation.*;

/**
 * 消息通知配置
 */
@RestController
@RequestMapping("/api/v1/notify_config")
public class NotifyConfigController {

    @Resource
    private NotifyConfigService notifyConfigService;

    @GetMapping("/get")
    public JsonData get(@RequestParam("projectId") Long projectId,
                        @RequestParam(value = "channel", required = false) String channel) {
        return JsonData.buildSuccess(notifyConfigService.get(projectId,
                channel == null ? NotifyConfigServiceImpl.CHANNEL_FEISHU : channel));
    }

    @PostMapping("/save")
    public JsonData save(@RequestBody NotifyConfigSaveReq req) {
        try {
            return JsonData.buildSuccess(notifyConfigService.save(req));
        } catch (IllegalArgumentException e) {
            return JsonData.buildError(e.getMessage());
        }
    }
}
