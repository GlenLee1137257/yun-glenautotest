package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.dto.UiElementDTO;
import com.glen.autotest.dto.dto.UiElementModuleDTO;
import com.glen.autotest.mapper.UiElementMapper;
import com.glen.autotest.mapper.UiElementModuleMapper;
import com.glen.autotest.model.UiElementDO;
import com.glen.autotest.model.UiElementModuleDO;
import com.glen.autotest.req.ui.UiElementModuleSaveReq;
import com.glen.autotest.req.ui.UiElementModuleUpdateReq;
import com.glen.autotest.service.ui.UiElementModuleService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Glen AutoTest Platform
 *
 * @Description UI元素模块Service实现
 * @Author Glen Team
 * @Version 1.0
 **/
@Service
@Slf4j
public class UiElementModuleServiceImpl implements UiElementModuleService {

    @Resource
    private UiElementModuleMapper uiElementModuleMapper;

    @Resource
    private UiElementMapper uiElementMapper;

    @Override
    public List<UiElementModuleDTO> list(Long projectId) {
        // 1. 查询所有模块
        LambdaQueryWrapper<UiElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiElementModuleDO.class);
        queryWrapper.eq(UiElementModuleDO::getProjectId, projectId);
        List<UiElementModuleDO> list = uiElementModuleMapper.selectList(queryWrapper);
        List<UiElementModuleDTO> uiElementModuleDTOS = SpringBeanUtil.copyProperties(list, UiElementModuleDTO.class);
        
        if (uiElementModuleDTOS.isEmpty()) {
            return uiElementModuleDTOS;
        }
        
        // 2. 收集所有模块ID
        java.util.Set<Long> moduleIds = uiElementModuleDTOS.stream()
                .map(UiElementModuleDTO::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        // 3. 批量查询所有元素（一次查询，避免N+1问题）
        LambdaQueryWrapper<UiElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiElementDO.class);
        elementQueryWrapper.in(UiElementDO::getModuleId, moduleIds);
        List<UiElementDO> allElements = uiElementMapper.selectList(elementQueryWrapper);
        
        // 4. 按模块ID分组
        java.util.Map<Long, List<UiElementDTO>> elementMap = allElements.stream()
                .map(e -> SpringBeanUtil.copyProperties(e, UiElementDTO.class))
                .collect(java.util.stream.Collectors.groupingBy(UiElementDTO::getModuleId));
        
        // 5. 设置元素列表
        for (UiElementModuleDTO uiElementModuleDTO : uiElementModuleDTOS) {
            List<UiElementDTO> elements = elementMap.getOrDefault(uiElementModuleDTO.getId(), new java.util.ArrayList<>());
            uiElementModuleDTO.setList(elements);
        }
        
        return uiElementModuleDTOS;
    }

    @Override
    public UiElementModuleDTO getById(Long projectId, Long moduleId) {
        LambdaQueryWrapper<UiElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiElementModuleDO.class);
        queryWrapper.eq(UiElementModuleDO::getProjectId, projectId).eq(UiElementModuleDO::getId, moduleId);
        UiElementModuleDO uiElementModuleDO = uiElementModuleMapper.selectOne(queryWrapper);
        
        if (uiElementModuleDO == null) {
            return null;
        }
        
        UiElementModuleDTO uiElementModuleDTO = SpringBeanUtil.copyProperties(uiElementModuleDO, UiElementModuleDTO.class);

        LambdaQueryWrapper<UiElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiElementDO.class);
        elementQueryWrapper.eq(UiElementDO::getModuleId, moduleId);
        List<UiElementDO> uiElementDOS = uiElementMapper.selectList(elementQueryWrapper);
        List<UiElementDTO> uiElementDTOS = SpringBeanUtil.copyProperties(uiElementDOS, UiElementDTO.class);
        uiElementModuleDTO.setList(uiElementDTOS);

        return uiElementModuleDTO;
    }

    @Override
    public Integer save(UiElementModuleSaveReq req) {
        UiElementModuleDO uiElementModuleDO = SpringBeanUtil.copyProperties(req, UiElementModuleDO.class);
        return uiElementModuleMapper.insert(uiElementModuleDO);
    }

    @Override
    public Integer update(UiElementModuleUpdateReq req) {
        UiElementModuleDO uiElementModuleDO = SpringBeanUtil.copyProperties(req, UiElementModuleDO.class);
        LambdaQueryWrapper<UiElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiElementModuleDO.class);
        queryWrapper.eq(UiElementModuleDO::getId, uiElementModuleDO.getId())
                    .eq(UiElementModuleDO::getProjectId, uiElementModuleDO.getProjectId());
        return uiElementModuleMapper.update(uiElementModuleDO, queryWrapper);
    }

    @Override
    public Integer delete(Long projectId, Long id) {
        LambdaQueryWrapper<UiElementModuleDO> queryWrapper = new LambdaQueryWrapper<>(UiElementModuleDO.class);
        queryWrapper.eq(UiElementModuleDO::getProjectId, projectId).eq(UiElementModuleDO::getId, id);
        
        // 删除模块
        int result = uiElementModuleMapper.delete(queryWrapper);
        
        // 删除模块下的所有元素
        LambdaQueryWrapper<UiElementDO> elementQueryWrapper = new LambdaQueryWrapper<>(UiElementDO.class);
        elementQueryWrapper.eq(UiElementDO::getModuleId, id);
        uiElementMapper.delete(elementQueryWrapper);
        
        return result;
    }
}
