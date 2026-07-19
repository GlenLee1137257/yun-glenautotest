package com.glen.autotest.service.ui.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.dto.UiPwElementDTO;
import com.glen.autotest.mapper.UiPwElementMapper;
import com.glen.autotest.model.UiPwElementDO;
import com.glen.autotest.req.ui.UiPwElementDelReq;
import com.glen.autotest.req.ui.UiPwElementSaveReq;
import com.glen.autotest.req.ui.UiPwElementUpdateReq;
import com.glen.autotest.service.ui.UiPwElementService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素Service实现
 * @Author Glen Team
 * @Version 1.0
 **/
@Service
@Slf4j
public class UiPwElementServiceImpl implements UiPwElementService {

    @Resource
    private UiPwElementMapper uiPwElementMapper;

    @Override
    public UiPwElementDTO find(Long projectId, Long id) {
        LambdaQueryWrapper<UiPwElementDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        queryWrapper.eq(UiPwElementDO::getProjectId, projectId).eq(UiPwElementDO::getId, id);
        UiPwElementDO uiElementDO = uiPwElementMapper.selectOne(queryWrapper);
        
        // 如果查询结果为空，返回 null
        if (uiElementDO == null) {
            return null;
        }
        
        return SpringBeanUtil.copyProperties(uiElementDO, UiPwElementDTO.class);
    }

    @Override
    public Integer save(UiPwElementSaveReq req) {
        UiPwElementDO uiElementDO = SpringBeanUtil.copyProperties(req, UiPwElementDO.class);
        return uiPwElementMapper.insert(uiElementDO);
    }

    @Override
    public Integer update(UiPwElementUpdateReq req) {
        UiPwElementDO uiElementDO = SpringBeanUtil.copyProperties(req, UiPwElementDO.class);
        LambdaQueryWrapper<UiPwElementDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        queryWrapper.eq(UiPwElementDO::getId, req.getId())
                    .eq(UiPwElementDO::getProjectId, req.getProjectId());
        return uiPwElementMapper.update(uiElementDO, queryWrapper);
    }

    @Override
    public Integer delete(UiPwElementDelReq req) {
        LambdaQueryWrapper<UiPwElementDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        queryWrapper.eq(UiPwElementDO::getProjectId, req.getProjectId())
                    .eq(UiPwElementDO::getId, req.getId());
        return uiPwElementMapper.delete(queryWrapper);
    }

    @Override
    public Map<Long, UiPwElementDTO> findByIds(Long projectId, List<Long> elementIds) {
        if (elementIds == null || elementIds.isEmpty()) {
            return new HashMap<>();
        }
        
        // 查询元素列表
        LambdaQueryWrapper<UiPwElementDO> queryWrapper = new LambdaQueryWrapper<>(UiPwElementDO.class);
        queryWrapper.eq(UiPwElementDO::getProjectId, projectId)
                    .in(UiPwElementDO::getId, elementIds);
        List<UiPwElementDO> elements = uiPwElementMapper.selectList(queryWrapper);
        
        // 转换为 Map<元素ID, 元素DTO>
        return elements.stream()
                .map(element -> SpringBeanUtil.copyProperties(element, UiPwElementDTO.class))
                .collect(Collectors.toMap(UiPwElementDTO::getId, element -> element));
    }
}
