package com.glen.autotest.service.ui;

import com.glen.autotest.dto.dto.UiPwElementDTO;
import com.glen.autotest.req.ui.UiPwElementSaveReq;
import com.glen.autotest.req.ui.UiPwElementUpdateReq;
import com.glen.autotest.req.ui.UiPwElementDelReq;

import java.util.List;
import java.util.Map;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素Service接口
 * @Author Glen Team
 * @Version 1.0
 **/
public interface UiPwElementService {
    UiPwElementDTO find(Long projectId, Long id);

    Integer save(UiPwElementSaveReq req);

    Integer update(UiPwElementUpdateReq req);

    Integer delete(UiPwElementDelReq req);

    /**
     * 批量查询Playwright元素（用于前端显示元素库最新定位信息）
     * @param projectId 项目ID
     * @param elementIds 元素ID列表
     * @return Map<元素ID, 元素DTO>
     */
    Map<Long, UiPwElementDTO> findByIds(Long projectId, List<Long> elementIds);
}
