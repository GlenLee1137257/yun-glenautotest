package com.glen.autotest.service.common;

import com.glen.autotest.dto.ReportDTO;
import com.glen.autotest.enums.TestTypeEnum;

/**
 * 飞书 Webhook 通知
 */
public interface FeishuNotifyService {

    /**
     * 用例执行结束后按项目配置尝试推送飞书
     *
     * @param startTimeMs 执行开始时间（毫秒时间戳）
     * @param endTimeMs   执行结束时间（毫秒时间戳）
     * @param caseId      用例 ID
     * @param expendTimeMs 执行耗时（毫秒）
     */
    void notifyAfterCaseExecute(ReportDTO reportDTO,
                                TestTypeEnum testType,
                                boolean passed,
                                Integer quantity,
                                Integer passQuantity,
                                Integer failQuantity,
                                Long caseId,
                                Long startTimeMs,
                                Long endTimeMs,
                                Long expendTimeMs);
}
