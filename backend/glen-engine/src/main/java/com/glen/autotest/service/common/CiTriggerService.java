package com.glen.autotest.service.common;

import com.glen.autotest.dto.common.CiTriggerResultDTO;
import com.glen.autotest.req.common.CiTriggerReq;

public interface CiTriggerService {
    /**
     * 校验并异步触发用例执行
     */
    CiTriggerResultDTO trigger(CiTriggerReq req);
}
