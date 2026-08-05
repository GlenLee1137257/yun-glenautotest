package com.glen.autotest.service.common.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.common.CiTriggerResultDTO;
import com.glen.autotest.enums.BizCodeEnum;
import com.glen.autotest.exception.BizException;
import com.glen.autotest.mapper.PlanJobMapper;
import com.glen.autotest.model.PlanJobDO;
import com.glen.autotest.req.api.ApiCaseBatchExecuteReq;
import com.glen.autotest.req.common.CiTriggerReq;
import com.glen.autotest.req.stress.StressCaseBatchExecuteReq;
import com.glen.autotest.req.ui.UiAiCaseBatchExecuteReq;
import com.glen.autotest.req.ui.UiCaseBatchExecuteReq;
import com.glen.autotest.service.api.ApiCaseService;
import com.glen.autotest.service.common.CiTriggerService;
import com.glen.autotest.service.stress.StressCaseService;
import com.glen.autotest.service.ui.UiAiCaseService;
import com.glen.autotest.service.ui.UiCaseService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

/**
 * CI Webhook 触发：受理后异步执行，避免阻塞流水线回调。
 */
@Service
@Slf4j
public class CiTriggerServiceImpl implements CiTriggerService {

    @Resource
    private ApiCaseService apiCaseService;
    @Resource
    private UiCaseService uiCaseService;
    @Resource
    private UiAiCaseService uiAiCaseService;
    @Resource
    private StressCaseService stressCaseService;
    @Resource
    private PlanJobMapper planJobMapper;
    @Resource
    @Qualifier("testExecutor")
    private Executor testExecutor;

    @Override
    public CiTriggerResultDTO trigger(CiTriggerReq req) {
        if (req == null || req.getProjectId() == null) {
            throw new BizException(-1, "projectId 不能为空");
        }

        Long projectId = req.getProjectId();
        Long planJobId = req.getPlanJobId();
        String testType;
        List<Long> caseIds = new ArrayList<>();
        Long moduleId = null;

        if (planJobId != null) {
            PlanJobDO plan = planJobMapper.selectOne(new LambdaQueryWrapper<PlanJobDO>()
                    .eq(PlanJobDO::getId, planJobId)
                    .eq(PlanJobDO::getProjectId, projectId));
            if (plan == null) {
                throw new BizException(-1, "定时计划不存在或不属于该项目");
            }
            if (plan.getIsDisabled() != null && plan.getIsDisabled() == 1) {
                throw new BizException(-1, "定时计划已禁用");
            }
            testType = normalizeType(plan.getTestType());
            caseIds.add(plan.getCaseId());
            planJobId = plan.getId();
        } else {
            testType = normalizeType(req.getTestType());
            if (!CollectionUtils.isEmpty(req.getCaseIds())) {
                caseIds.addAll(req.getCaseIds());
            } else if (req.getModuleId() != null) {
                moduleId = req.getModuleId();
            } else {
                throw new BizException(-1, "请提供 caseIds、moduleId 或 planJobId 之一");
            }
        }

        final String finalType = testType;
        final List<Long> finalCaseIds = caseIds;
        final Long finalModuleId = moduleId;
        final Long finalPlanJobId = planJobId;
        final String source = req.getSource();
        final String ref = req.getRef();

        testExecutor.execute(() -> runAsync(projectId, finalType, finalCaseIds, finalModuleId, source, ref));

        return CiTriggerResultDTO.builder()
                .status("ACCEPTED")
                .message("已受理，用例将在后台异步执行，请稍后在测试报告中查看结果")
                .projectId(projectId)
                .testType(finalType)
                .caseIds(finalCaseIds)
                .moduleId(finalModuleId)
                .planJobId(finalPlanJobId)
                .source(source)
                .ref(ref)
                .build();
    }

    private void runAsync(Long projectId, String testType, List<Long> caseIds, Long moduleId,
                          String source, String ref) {
        log.info("CI 触发开始执行 source={} ref={} projectId={} testType={} caseIds={} moduleId={}",
                source, ref, projectId, testType, caseIds, moduleId);
        try {
            switch (testType) {
                case "API" -> {
                    if (moduleId != null && CollectionUtils.isEmpty(caseIds)) {
                        apiCaseService.executeByModule(projectId, moduleId);
                    } else {
                        ApiCaseBatchExecuteReq batch = new ApiCaseBatchExecuteReq();
                        batch.setProjectId(projectId);
                        batch.setCaseIds(caseIds);
                        apiCaseService.batchExecute(batch);
                    }
                }
                case "UI" -> {
                    if (moduleId != null && CollectionUtils.isEmpty(caseIds)) {
                        uiCaseService.executeByModule(projectId, moduleId);
                    } else {
                        UiCaseBatchExecuteReq batch = new UiCaseBatchExecuteReq();
                        batch.setProjectId(projectId);
                        batch.setCaseIds(caseIds);
                        uiCaseService.batchExecute(batch);
                    }
                }
                case "UI_AI" -> {
                    if (moduleId != null && CollectionUtils.isEmpty(caseIds)) {
                        uiAiCaseService.executeByModule(projectId, moduleId);
                    } else {
                        UiAiCaseBatchExecuteReq batch = new UiAiCaseBatchExecuteReq();
                        batch.setProjectId(projectId);
                        batch.setCaseIds(caseIds);
                        uiAiCaseService.batchExecute(batch);
                    }
                }
                case "STRESS" -> {
                    if (moduleId != null && CollectionUtils.isEmpty(caseIds)) {
                        stressCaseService.executeByModule(projectId, moduleId);
                    } else {
                        StressCaseBatchExecuteReq batch = new StressCaseBatchExecuteReq();
                        batch.setProjectId(projectId);
                        batch.setCaseIds(caseIds);
                        stressCaseService.batchExecute(batch);
                    }
                }
                default -> throw new BizException(BizCodeEnum.TEST_TYPE_UNSUPPORTED);
            }
            log.info("CI 触发执行完成 source={} ref={} projectId={} testType={}", source, ref, projectId, testType);
        } catch (Exception e) {
            log.error("CI 触发执行失败 source={} ref={} projectId={} testType={}", source, ref, projectId, testType, e);
        }
    }

    private String normalizeType(String raw) {
        if (!StringUtils.hasText(raw)) {
            throw new BizException(-1, "testType 不能为空");
        }
        String type = raw.trim().toUpperCase(Locale.ROOT);
        return switch (type) {
            case "API", "UI", "UI_AI", "STRESS" -> type;
            case "PLAYWRIGHT", "UI-AI", "UIAI" -> "UI_AI";
            case "SELENIUM" -> "UI";
            default -> throw new BizException(BizCodeEnum.TEST_TYPE_UNSUPPORTED);
        };
    }
}
