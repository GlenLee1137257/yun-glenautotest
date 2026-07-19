package com.glen.autotest.service.ui;

import com.glen.autotest.dto.dto.UiPwElementModuleDTO;
import com.glen.autotest.req.ui.UiPwElementModuleSaveReq;
import com.glen.autotest.req.ui.UiPwElementModuleUpdateReq;

import java.util.List;

/**
 * Glen AutoTest Platform
 *
 * @Description Playwright元素模块Service接口
 * @Author Glen Team
 * @Version 1.0
 **/
public interface UiPwElementModuleService {
    List<UiPwElementModuleDTO> list(Long projectId);

    UiPwElementModuleDTO getById(Long projectId, Long moduleId);

    Integer save(UiPwElementModuleSaveReq req);

    Integer update(UiPwElementModuleUpdateReq req);

    Integer delete(Long projectId, Long id);
}
