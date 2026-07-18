package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.dto.UiAiCaseDTO;
import com.glen.autotest.dto.dto.UiAiCaseModuleDTO;
import com.glen.autotest.mapper.UiAiCaseMapper;
import com.glen.autotest.mapper.UiAiCaseModuleMapper;
import com.glen.autotest.mapper.UiAiCaseStepMapper;
import com.glen.autotest.model.UiAiCaseDO;
import com.glen.autotest.model.UiAiCaseModuleDO;
import com.glen.autotest.model.UiAiCaseStepDO;
import com.glen.autotest.req.ui.UiAiCaseModuleSaveReq;
import com.glen.autotest.req.ui.UiAiCaseModuleUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseModuleService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI用例管理-模块Service实现(Playwright引擎)
 */
@Service
@Slf4j
public class UiAiCaseModuleServiceImpl implements UiAiCaseModuleService {

    @Resource
    private UiAiCaseModuleMapper uiAiCaseModuleMapper;

    @Resource
    private UiAiCaseMapper uiAiCaseMapper;

    @Resource
    private UiAiCaseStepMapper uiAiCaseStepMapper;

    @Override
    public List<UiAiCaseModuleDTO> list(Long projectId) {
        LambdaQueryWrapper<UiAiCaseModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseModuleDO.class);
        queryWrapper.eq(UiAiCaseModuleDO::getProjectId, projectId);
        List<UiAiCaseModuleDO> list = uiAiCaseModuleMapper.selectList(queryWrapper);
        List<UiAiCaseModuleDTO> uiAiCaseModuleDTOS = SpringBeanUtil.copyProperties(list, UiAiCaseModuleDTO.class);
        for (UiAiCaseModuleDTO uiAiCaseModuleDTO : uiAiCaseModuleDTOS) {
            Long moduleId = uiAiCaseModuleDTO.getId();
            LambdaQueryWrapper<UiAiCaseDO> caseQueryWapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
            caseQueryWapper.eq(UiAiCaseDO::getModuleId, moduleId);
            List<UiAiCaseDO> uiAiCaseDOS = uiAiCaseMapper.selectList(caseQueryWapper);
            List<UiAiCaseDTO> uiAiCaseDTOS = SpringBeanUtil.copyProperties(uiAiCaseDOS, UiAiCaseDTO.class);
            uiAiCaseModuleDTO.setList(uiAiCaseDTOS);
        }
        return uiAiCaseModuleDTOS;
    }

    @Override
    public UiAiCaseModuleDTO getById(Long projectId, Long moduleId) {
        LambdaQueryWrapper<UiAiCaseModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseModuleDO.class);
        queryWrapper.eq(UiAiCaseModuleDO::getProjectId, projectId).eq(UiAiCaseModuleDO::getId, moduleId);
        UiAiCaseModuleDO uiAiCaseModuleDO = uiAiCaseModuleMapper.selectOne(queryWrapper);

        if (uiAiCaseModuleDO == null) {
            return null;
        }

        UiAiCaseModuleDTO uiAiCaseModuleDTO = SpringBeanUtil.copyProperties(uiAiCaseModuleDO, UiAiCaseModuleDTO.class);

        LambdaQueryWrapper<UiAiCaseDO> caseQueryWapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        caseQueryWapper.eq(UiAiCaseDO::getModuleId, moduleId);
        List<UiAiCaseDO> uiAiCaseDOS = uiAiCaseMapper.selectList(caseQueryWapper);
        List<UiAiCaseDTO> uiAiCaseDTOS = SpringBeanUtil.copyProperties(uiAiCaseDOS, UiAiCaseDTO.class);
        uiAiCaseModuleDTO.setList(uiAiCaseDTOS);

        return uiAiCaseModuleDTO;
    }

    @Override
    public Integer save(UiAiCaseModuleSaveReq req) {
        UiAiCaseModuleDO uiAiCaseModuleDO = SpringBeanUtil.copyProperties(req, UiAiCaseModuleDO.class);
        return uiAiCaseModuleMapper.insert(uiAiCaseModuleDO);
    }

    @Override
    public Integer update(UiAiCaseModuleUpdateReq req) {
        UiAiCaseModuleDO uiAiCaseModuleDO = SpringBeanUtil.copyProperties(req, UiAiCaseModuleDO.class);
        LambdaQueryWrapper<UiAiCaseModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseModuleDO.class);
        queryWrapper.eq(UiAiCaseModuleDO::getId, uiAiCaseModuleDO.getId()).eq(UiAiCaseModuleDO::getProjectId, uiAiCaseModuleDO.getProjectId());
        return uiAiCaseModuleMapper.update(uiAiCaseModuleDO, queryWrapper);
    }

    @Override
    public Integer delete(Long projectId, Long id) {
        LambdaQueryWrapper<UiAiCaseDO> caseQueryWapper = new LambdaQueryWrapper<>(UiAiCaseDO.class);
        caseQueryWapper.select(UiAiCaseDO::getId).eq(UiAiCaseDO::getModuleId, id);
        List<Long> caseIdList = uiAiCaseMapper.selectList(caseQueryWapper).stream().map(UiAiCaseDO::getId).toList();

        if (!caseIdList.isEmpty()) {
            LambdaQueryWrapper<UiAiCaseStepDO> stepQueryWapper = new LambdaQueryWrapper<>(UiAiCaseStepDO.class);
            stepQueryWapper.select(UiAiCaseStepDO::getId).in(UiAiCaseStepDO::getCaseId, caseIdList);
            List<Long> stepIdList = uiAiCaseStepMapper.selectList(stepQueryWapper).stream().map(UiAiCaseStepDO::getId).toList();
            if (!stepIdList.isEmpty()) {
                uiAiCaseStepMapper.deleteBatchIds(stepIdList);
            }
            uiAiCaseMapper.deleteBatchIds(caseIdList);
        }

        LambdaQueryWrapper<UiAiCaseModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseModuleDO.class);
        queryWrapper.eq(UiAiCaseModuleDO::getProjectId, projectId).eq(UiAiCaseModuleDO::getId, id);
        return uiAiCaseModuleMapper.delete(queryWrapper);
    }
}
