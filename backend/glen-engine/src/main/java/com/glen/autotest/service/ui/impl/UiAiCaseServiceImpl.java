package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.dto.UiAiCaseDTO;
import com.glen.autotest.dto.UiAiCaseStepDTO;
import com.glen.autotest.dto.ReportDTO;
import com.glen.autotest.dto.common.CaseInfoDTO;
import com.glen.autotest.dto.UiAiCaseResultDTO;
import com.glen.autotest.enums.ReportStateEnum;
import com.glen.autotest.enums.TestTypeEnum;
import com.glen.autotest.feign.ReportFeignService;
import com.glen.autotest.mapper.UiAiCaseMapper;
import com.glen.autotest.mapper.UiAiCaseStepMapper;
import com.glen.autotest.model.UiAiCaseDO;
import com.glen.autotest.model.UiAiCaseStepDO;
import com.glen.autotest.req.ReportSaveReq;
import com.glen.autotest.req.ui.UiAiCaseBatchExecuteReq;
import com.glen.autotest.req.ui.UiAiCaseDelReq;
import com.glen.autotest.req.ui.UiAiCaseSaveReq;
import com.glen.autotest.req.ui.UiAiCaseUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseService;
import com.glen.autotest.service.ui.core.PlaywrightExecuteEngine;
import com.glen.autotest.util.JsonData;
import com.glen.autotest.util.PlaywrightLocatorAdapter;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI用例管理-主Service实现(Playwright引擎)，与UiCaseServiceImpl（Selenium）完全独立
 */
@Service
@Slf4j
public class UiAiCaseServiceImpl implements UiAiCaseService {

    @Resource
    private UiAiCaseMapper uiAiCaseMapper;

    @Resource
    private UiAiCaseStepMapper uiAiCaseStepMapper;

    @Resource
    private ReportFeignService reportFeignService;

    @Override
    public UiAiCaseDTO find(Long projectId, Long caseId) {
        LambdaQueryWrapper<UiAiCaseDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        queryWrapper.eq(UiAiCaseDO::getProjectId, projectId).eq(UiAiCaseDO::getId, caseId);
        UiAiCaseDO uiAiCaseDO = uiAiCaseMapper.selectOne(queryWrapper);

        if (uiAiCaseDO == null) {
            return null;
        }

        UiAiCaseDTO uiAiCaseDTO = SpringBeanUtil.copyProperties(uiAiCaseDO, UiAiCaseDTO.class);
        List<UiAiCaseStepDO> stepList = getStepList(uiAiCaseDO.getId());
        List<UiAiCaseStepDTO> stepDTOList = SpringBeanUtil.copyProperties(stepList, UiAiCaseStepDTO.class);
        uiAiCaseDTO.setList(stepDTOList);
        return uiAiCaseDTO;
    }

    @Override
    public Integer update(UiAiCaseUpdateReq req) {
        UiAiCaseDO uiAiCaseDO = SpringBeanUtil.copyProperties(req, UiAiCaseDO.class);
        LambdaQueryWrapper<UiAiCaseDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        queryWrapper.eq(UiAiCaseDO::getId, req.getId()).eq(UiAiCaseDO::getProjectId, req.getProjectId());
        return uiAiCaseMapper.update(uiAiCaseDO, queryWrapper);
    }

    @Override
    public Integer save(UiAiCaseSaveReq req) {
        UiAiCaseDO uiAiCaseDO = SpringBeanUtil.copyProperties(req, UiAiCaseDO.class);
        int insert = uiAiCaseMapper.insert(uiAiCaseDO);
        if (req.getList() != null) {
            req.getList().forEach(stepSaveReq -> {
                UiAiCaseStepDO uiAiCaseStepDO = SpringBeanUtil.copyProperties(stepSaveReq, UiAiCaseStepDO.class);
                uiAiCaseStepDO.setCaseId(uiAiCaseDO.getId());
                PlaywrightLocatorAdapter.normalizeStep(uiAiCaseStepDO);
                uiAiCaseStepMapper.insert(uiAiCaseStepDO);
            });
        }
        return insert;
    }

    @Override
    public JsonData execute(Long projectId, Long caseId) {
        LambdaQueryWrapper<UiAiCaseDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        queryWrapper.eq(UiAiCaseDO::getProjectId, projectId).eq(UiAiCaseDO::getId, caseId);
        UiAiCaseDO uiAiCaseDO = uiAiCaseMapper.selectOne(queryWrapper);

        if (uiAiCaseDO == null) {
            return JsonData.buildError("用例不存在");
        }

        List<UiAiCaseStepDO> stepList = getStepList(uiAiCaseDO.getId());
        if (stepList.isEmpty()) {
            throw new IllegalArgumentException("用例步骤为空");
        }
        ReportSaveReq reportSaveReq = ReportSaveReq.builder().projectId(uiAiCaseDO.getProjectId())
                .caseId(uiAiCaseDO.getId())
                .startTime(System.currentTimeMillis())
                .executeState(ReportStateEnum.EXECUTING.name())
                .name(uiAiCaseDO.getName())
                .type(TestTypeEnum.UI.name()).build();
        JsonData jsonData = reportFeignService.save(reportSaveReq);
        if (jsonData.isSuccess()) {
            ReportDTO reportDTO = jsonData.getData(ReportDTO.class);
            CaseInfoDTO caseInfoDTO = new CaseInfoDTO();
            caseInfoDTO.setId(uiAiCaseDO.getId());
            caseInfoDTO.setModuleId(uiAiCaseDO.getModuleId());
            caseInfoDTO.setName(uiAiCaseDO.getName());

            PlaywrightExecuteEngine playwrightExecuteEngine = new PlaywrightExecuteEngine(reportDTO);
            UiAiCaseResultDTO uiAiCaseResultDTO = playwrightExecuteEngine.execute(caseInfoDTO, uiAiCaseDO.getBrowser(), stepList, uiAiCaseDO.getHeadlessMode());

            return JsonData.buildSuccess(uiAiCaseResultDTO);
        } else {
            log.error("初始化测试报告失败，原因：{}", jsonData.getMsg());
            return JsonData.buildError("初始化测试报告失败");
        }
    }

    private List<UiAiCaseStepDO> getStepList(Long caseId) {
        LambdaQueryWrapper<UiAiCaseStepDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseStepDO.class);
        queryWrapper.eq(UiAiCaseStepDO::getCaseId, caseId)
                .orderByAsc(UiAiCaseStepDO::getNum)
                .orderByDesc(UiAiCaseStepDO::getGmtModified);
        return uiAiCaseStepMapper.selectList(queryWrapper);
    }

    @Override
    public Integer delete(UiAiCaseDelReq req) {
        LambdaQueryWrapper<UiAiCaseDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        queryWrapper.eq(UiAiCaseDO::getProjectId, req.getProjectId()).eq(UiAiCaseDO::getId, req.getId());
        int delete = uiAiCaseMapper.delete(queryWrapper);

        LambdaQueryWrapper<UiAiCaseStepDO> stepQueryWrapper = new LambdaQueryWrapper<>(UiAiCaseStepDO.class);
        stepQueryWrapper.eq(UiAiCaseStepDO::getCaseId, req.getId());
        uiAiCaseStepMapper.delete(stepQueryWrapper);

        return delete;
    }

    @Override
    public JsonData batchExecute(UiAiCaseBatchExecuteReq req) {
        if (req.getCaseIds() == null || req.getCaseIds().isEmpty()) {
            return JsonData.buildError("请选择要执行的用例");
        }

        log.info("开始批量执行AI用例，项目ID：{}，用例数量：{}", req.getProjectId(), req.getCaseIds().size());

        LambdaQueryWrapper<UiAiCaseDO> batchQueryWrapper = new LambdaQueryWrapper<>();
        batchQueryWrapper.eq(UiAiCaseDO::getProjectId, req.getProjectId())
                .in(UiAiCaseDO::getId, req.getCaseIds());
        List<UiAiCaseDO> uiAiCaseDOList = uiAiCaseMapper.selectList(batchQueryWrapper);

        Map<Long, UiAiCaseDO> caseMap = uiAiCaseDOList.stream()
                .collect(java.util.stream.Collectors.toMap(UiAiCaseDO::getId, java.util.function.Function.identity()));

        List<Map<String, Object>> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (Long caseId : req.getCaseIds()) {
            Map<String, Object> result = new HashMap<>();
            result.put("caseId", caseId);

            try {
                UiAiCaseDO uiAiCaseDO = caseMap.get(caseId);

                if (uiAiCaseDO == null) {
                    result.put("caseName", "未知用例");
                    result.put("success", false);
                    result.put("message", "用例不存在");
                    failCount++;
                } else {
                    result.put("caseName", uiAiCaseDO.getName());

                    JsonData executeResult = execute(req.getProjectId(), caseId);

                    if (executeResult.isSuccess()) {
                        result.put("success", true);
                        result.put("message", "执行成功");
                        result.put("data", executeResult.getData());
                        successCount++;
                    } else {
                        result.put("success", false);
                        result.put("message", executeResult.getMsg());
                        failCount++;
                    }
                }
            } catch (Exception e) {
                log.error("批量执行AI用例失败，用例ID：{}，异常信息：{}", caseId, e.getMessage(), e);
                result.put("success", false);
                result.put("message", "执行异常：" + e.getMessage());
                failCount++;
            }

            results.add(result);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", req.getCaseIds().size());
        summary.put("success", successCount);
        summary.put("fail", failCount);
        summary.put("results", results);

        log.info("批量执行AI用例完成，项目ID：{}，总数：{}，成功：{}，失败：{}",
                req.getProjectId(), req.getCaseIds().size(), successCount, failCount);

        return JsonData.buildSuccess(summary);
    }

    @Override
    public JsonData executeByModule(Long projectId, Long moduleId) {
        log.info("开始按模块执行AI用例，项目ID：{}，模块ID：{}", projectId, moduleId);

        LambdaQueryWrapper<UiAiCaseDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UiAiCaseDO::getProjectId, projectId)
                .eq(UiAiCaseDO::getModuleId, moduleId);
        List<UiAiCaseDO> uiAiCaseDOS = uiAiCaseMapper.selectList(queryWrapper);

        if (uiAiCaseDOS == null || uiAiCaseDOS.isEmpty()) {
            return JsonData.buildError("该模块下没有用例");
        }

        List<Long> caseIds = new ArrayList<>();
        for (UiAiCaseDO uiAiCaseDO : uiAiCaseDOS) {
            caseIds.add(uiAiCaseDO.getId());
        }

        UiAiCaseBatchExecuteReq req = new UiAiCaseBatchExecuteReq();
        req.setProjectId(projectId);
        req.setCaseIds(caseIds);
        req.setModuleId(moduleId);

        return batchExecute(req);
    }
}
