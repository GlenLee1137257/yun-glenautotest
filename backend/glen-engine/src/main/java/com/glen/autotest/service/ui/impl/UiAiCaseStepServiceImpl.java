package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.mapper.UiAiCaseStepMapper;
import com.glen.autotest.model.UiAiCaseStepDO;
import com.glen.autotest.req.ui.UiAiCaseStepDelReq;
import com.glen.autotest.req.ui.UiAiCaseStepSaveReq;
import com.glen.autotest.req.ui.UiAiCaseStepUpdateReq;
import com.glen.autotest.service.ui.UiAiCaseStepService;
import com.glen.autotest.util.PlaywrightLocatorAdapter;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

/**
 * AI用例管理-步骤Service实现(Playwright引擎)
 */
@Service
@Slf4j
public class UiAiCaseStepServiceImpl implements UiAiCaseStepService {

    @Resource
    private UiAiCaseStepMapper uiAiCaseStepMapper;

    @Override
    public Integer save(UiAiCaseStepSaveReq req) {
        UiAiCaseStepDO uiAiCaseStepDO = SpringBeanUtil.copyProperties(req, UiAiCaseStepDO.class);
        PlaywrightLocatorAdapter.normalizeStep(uiAiCaseStepDO);
        return uiAiCaseStepMapper.insert(uiAiCaseStepDO);
    }

    @Override
    public Integer update(UiAiCaseStepUpdateReq req) {
        UiAiCaseStepDO uiAiCaseStepDO = SpringBeanUtil.copyProperties(req, UiAiCaseStepDO.class);
        PlaywrightLocatorAdapter.normalizeStep(uiAiCaseStepDO);
        LambdaQueryWrapper<UiAiCaseStepDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseStepDO.class);
        queryWrapper.eq(UiAiCaseStepDO::getId, uiAiCaseStepDO.getId()).eq(UiAiCaseStepDO::getProjectId, req.getProjectId());
        return uiAiCaseStepMapper.update(uiAiCaseStepDO, queryWrapper);
    }

    @Override
    public Integer delete(UiAiCaseStepDelReq req) {
        LambdaQueryWrapper<UiAiCaseStepDO> queryWrapper = new LambdaQueryWrapper<>(UiAiCaseStepDO.class);
        queryWrapper.eq(UiAiCaseStepDO::getId, req.getId()).eq(UiAiCaseStepDO::getProjectId, req.getProjectId());
        return uiAiCaseStepMapper.delete(queryWrapper);
    }
}
