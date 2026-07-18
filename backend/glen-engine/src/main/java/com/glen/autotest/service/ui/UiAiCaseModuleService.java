package com.glen.autotest.service.ui;

import com.glen.autotest.dto.dto.UiAiCaseModuleDTO;
import com.glen.autotest.req.ui.UiAiCaseModuleSaveReq;
import com.glen.autotest.req.ui.UiAiCaseModuleUpdateReq;

import java.util.List;

public interface UiAiCaseModuleService {

    List<UiAiCaseModuleDTO> list(Long projectId);

    UiAiCaseModuleDTO getById(Long projectId, Long moduleId);

    Integer save(UiAiCaseModuleSaveReq req);

    Integer update(UiAiCaseModuleUpdateReq req);

    Integer delete(Long projectId, Long id);
}
