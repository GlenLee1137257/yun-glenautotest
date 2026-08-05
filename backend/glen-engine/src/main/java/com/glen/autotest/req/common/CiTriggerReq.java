package com.glen.autotest.req.common;

import lombok.Data;

import java.util.List;

/**
 * CI / Webhook 触发用例执行请求
 */
@Data
public class CiTriggerReq {
    /**
     * 项目 ID（必填；若传 planJobId 则以计划上的 projectId 为准也可校验一致）
     */
    private Long projectId;

    /**
     * 测试类型：API / UI / UI_AI / STRESS
     * 按 caseIds 或 moduleId 触发时必填；按 planJobId 触发时可省略
     */
    private String testType;

    /**
     * 指定用例 ID 列表
     */
    private List<Long> caseIds;

    /**
     * 按模块触发（与 caseIds 二选一优先；都有时优先 caseIds）
     */
    private Long moduleId;

    /**
     * 按定时计划 ID 触发（会立即执行该计划绑定的用例，不依赖 executeTime）
     */
    private Long planJobId;

    /**
     * 可选：来源标识，如 gitee / github / gitlab
     */
    private String source;

    /**
     * 可选：分支或 commit
     */
    private String ref;
}
