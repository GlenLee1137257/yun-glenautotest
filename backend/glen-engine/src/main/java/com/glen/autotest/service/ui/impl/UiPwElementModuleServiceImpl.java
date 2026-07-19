package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.dto.UiPwElementDTO;
import com.glen.autotest.dto.dto.UiPwElementModuleDTO;
import com.glen.autotest.mapper.UiPwElementMapper;
import com.glen.autotest.mapper.UiPwElementModuleMapper;
import com.glen.autotest.model.UiPwElementDO;
import com.glen.autotest.model.UiPwElementModuleDO;
import com.glen.autotest.req.ui.UiPwElementModuleSaveReq;
import com.glen.autotest.req.ui.UiPwElementModuleUpdateReq;
import com.glen.autotest.service.ui.UiPwElementModuleService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素模块Service实现
 * @Author Glen Team
 * @Version 1.0
 **/
@Service
@Slf4j
public class UiPwElementModuleServiceImpl implements UiPwElementModuleService {

    @Resource
    private UiPwElementModuleMapper uiPwElementModuleMapper;

    @Resource
    private UiPwElementMapper uiPwElementMapper;

    @Override
    public List<UiPwElementModuleDTO> list(Long projectId) {
        // 1. 查询所有模块
        LambdaQueryWrapper<UiPwElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementModuleDO.class);
        queryWrapper.eq(UiPwElementModuleDO::getProjectId, projectId);
        List<UiPwElementModuleDO> list = uiPwElementModuleMapper.selectList(queryWrapper);
        List<UiPwElementModuleDTO> uiElementModuleDTOS = SpringBeanUtil.copyProperties(list, UiPwElementModuleDTO.class);
        
        if (uiElementModuleDTOS.isEmpty()) {
            return uiElementModuleDTOS;
        }
        
        // 2. 收集所有模块ID
        java.util.Set<Long> moduleIds = uiElementModuleDTOS.stream()
                .map(UiPwElementModuleDTO::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        // 3. 批量查询所有元素（一次查询，避免N+1问题）
        LambdaQueryWrapper<UiPwElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        elementQueryWrapper.in(UiPwElementDO::getModuleId, moduleIds);
        List<UiPwElementDO> allElements = uiPwElementMapper.selectList(elementQueryWrapper);
        
        // 4. 按模块ID分组
        java.util.Map<Long, List<UiPwElementDTO>> elementMap = allElements.stream()
                .map(e -> SpringBeanUtil.copyProperties(e, UiPwElementDTO.class))
                .collect(java.util.stream.Collectors.groupingBy(UiPwElementDTO::getModuleId));
        
        // 5. 设置元素列表
        for (UiPwElementModuleDTO uiElementModuleDTO : uiElementModuleDTOS) {
            List<UiPwElementDTO> elements = elementMap.getOrDefault(uiElementModuleDTO.getId(), new java.util.ArrayList<>());
            uiElementModuleDTO.setList(elements);
        }
        
        return uiElementModuleDTOS;
    }

    @Override
    public UiPwElementModuleDTO getById(Long projectId, Long moduleId) {
        LambdaQueryWrapper<UiPwElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementModuleDO.class);
        queryWrapper.eq(UiPwElementModuleDO::getProjectId, projectId).eq(UiPwElementModuleDO::getId, moduleId);
        UiPwElementModuleDO uiElementModuleDO = uiPwElementModuleMapper.selectOne(queryWrapper);
        
        if (uiElementModuleDO == null) {
            return null;
        }
        
        UiPwElementModuleDTO uiElementModuleDTO = SpringBeanUtil.copyProperties(uiElementModuleDO, UiPwElementModuleDTO.class);

        LambdaQueryWrapper<UiPwElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        elementQueryWrapper.eq(UiPwElementDO::getModuleId, moduleId);
        List<UiPwElementDO> uiElementDOS = uiPwElementMapper.selectList(elementQueryWrapper);
        List<UiPwElementDTO> uiElementDTOS = SpringBeanUtil.copyProperties(uiElementDOS, UiPwElementDTO.class);
        uiElementModuleDTO.setList(uiElementDTOS);

        return uiElementModuleDTO;
    }

    @Override
    public Integer save(UiPwElementModuleSaveReq req) {
        UiPwElementModuleDO uiElementModuleDO = SpringBeanUtil.copyProperties(req, UiPwElementModuleDO.class);
        return uiPwElementModuleMapper.insert(uiElementModuleDO);
    }

    @Override
    public Integer update(UiPwElementModuleUpdateReq req) {
        UiPwElementModuleDO uiElementModuleDO = SpringBeanUtil.copyProperties(req, UiPwElementModuleDO.class);
        LambdaQueryWrapper<UiPwElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementModuleDO.class);
        queryWrapper.eq(UiPwElementModuleDO::getId, uiElementModuleDO.getId())
                    .eq(UiPwElementModuleDO::getProjectId, uiElementModuleDO.getProjectId());
        return uiPwElementModuleMapper.update(uiElementModuleDO, queryWrapper);
    }

    @Override
    public Integer delete(Long projectId, Long id) {
        LambdaQueryWrapper<UiPwElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementModuleDO.class);
        queryWrapper.eq(UiPwElementModuleDO::getProjectId, projectId).eq(UiPwElementModuleDO::getId, id);
        
        // 删除模块
        int result = uiPwElementModuleMapper.delete(queryWrapper);
        
        // 删除模块下的所有元素
        LambdaQueryWrapper<UiPwElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        elementQueryWrapper.eq(UiPwElementDO::getModuleId, id);
        uiPwElementMapper.delete(elementQueryWrapper);
        
        return result;
    }
}
