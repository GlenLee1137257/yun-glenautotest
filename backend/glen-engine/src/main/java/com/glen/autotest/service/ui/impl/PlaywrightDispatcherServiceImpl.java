package com.glen.autotest.service.ui.impl;

import com.glen.autotest.dto.UiOperationResultDTO;
import com.glen.autotest.enums.BizCodeEnum;
import com.glen.autotest.enums.playwright.PlaywrightOperationTypeEnum;
import com.glen.autotest.exception.BizException;
import com.glen.autotest.model.UiAiCaseStepDO;
import com.glen.autotest.service.ui.PlaywrightDispatcherService;
import com.glen.autotest.util.PlaywrightFetchUtil;
import com.glen.autotest.util.PlaywrightLocatorAdapter;
import com.glen.autotest.util.PlaywrightPageContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.MouseButton;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * AI用例管理-Playwright操作分发器实现，语义对齐Playwright for Java，与SeleniumDispatcherServiceImpl完全独立
 */
@Service
@Slf4j
public class PlaywrightDispatcherServiceImpl implements PlaywrightDispatcherService {

    @Override
    public UiOperationResultDTO operationDispatcher(UiAiCaseStepDO step) {
        Page page = PlaywrightPageContext.get();
        if (page == null) {
            throw new BizException(BizCodeEnum.UI_DRIVER_INIT_FAILED);
        }

        PlaywrightOperationTypeEnum operationTypeEnum;
        try {
            operationTypeEnum = PlaywrightOperationTypeEnum.valueOf(step.getOperationType());
        } catch (Exception e) {
            log.error("不支持的Playwright操作类型：{}", step.getOperationType());
            throw new BizException(BizCodeEnum.UI_OPERATION_UNSUPPORTED);
        }

        // 执行前将元素库/Selenium 定位转换为 Playwright 语义（locate 内也会再转一次）
        PlaywrightLocatorAdapter.normalizeStep(step);

        switch (operationTypeEnum) {
            case PAGE_GOTO -> page.navigate(step.getValue());
            case PAGE_BACK -> page.goBack();
            case PAGE_FORWARD -> page.goForward();
            case PAGE_REFRESH -> page.reload();
            case PAGE_CLOSE -> page.close();

            case CLICK -> locator(step).click();
            case DOUBLE_CLICK -> locator(step).dblclick();
            case RIGHT_CLICK -> locator(step).click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
            case HOVER -> locator(step).hover();
            case DRAG_TO -> locator(step).dragTo(PlaywrightFetchUtil.locate(step.getTargetLocationType(), step.getTargetLocationExpress()));

            case FILL -> locator(step).fill(step.getValue());
            case PRESS_KEY -> {
                if (step.getLocationExpress() != null && !step.getLocationExpress().isBlank()) {
                    locator(step).press(step.getValue());
                } else {
                    page.keyboard().press(step.getValue());
                }
            }
            case CHECK -> locator(step).check();
            case UNCHECK -> locator(step).uncheck();
            case SELECT_OPTION -> locator(step).selectOption(step.getValue());

            case WAIT_TIMEOUT -> page.waitForTimeout(Double.parseDouble(step.getValue()));
            case WAIT_FOR_SELECTOR -> locator(step).waitFor();

            case ASSERT_VISIBLE -> {
                boolean actual = locator(step).isVisible();
                return buildAssertResult(operationTypeEnum, actual, true);
            }
            case ASSERT_HIDDEN -> {
                boolean actual = locator(step).isVisible();
                return buildAssertResult(operationTypeEnum, !actual, true);
            }
            case ASSERT_EXIST -> {
                int count = locator(step).count();
                return buildAssertResult(operationTypeEnum, count > 0, true);
            }
            case ASSERT_NOT_EXIST -> {
                int count = locator(step).count();
                return buildAssertResult(operationTypeEnum, count == 0, true);
            }
            case ASSERT_TEXT_EQUAL -> {
                String actual = safeTrim(locator(step).textContent());
                return buildAssertResult(operationTypeEnum, actual, step.getExpectValue(), actual != null && actual.equals(step.getExpectValue()));
            }
            case ASSERT_TEXT_CONTAIN -> {
                String actual = safeTrim(locator(step).textContent());
                return buildAssertResult(operationTypeEnum, actual, step.getExpectValue(), actual != null && actual.contains(step.getExpectValue()));
            }
            case ASSERT_TITLE_EQUAL -> {
                String actual = page.title();
                return buildAssertResult(operationTypeEnum, actual, step.getExpectValue(), actual != null && actual.equals(step.getExpectValue()));
            }
            case ASSERT_URL_EQUAL -> {
                String actual = page.url();
                return buildAssertResult(operationTypeEnum, actual, step.getExpectValue(), actual != null && actual.equals(step.getExpectValue()));
            }
            case ASSERT_URL_CONTAIN -> {
                String actual = page.url();
                return buildAssertResult(operationTypeEnum, actual, step.getExpectValue(), actual != null && actual.contains(step.getExpectValue()));
            }
            default -> {
                log.error("不支持的Playwright操作类型：{}", step.getOperationType());
                throw new BizException(BizCodeEnum.UI_OPERATION_UNSUPPORTED);
            }
        }

        return UiOperationResultDTO.builder().operationState(true).build();
    }

    private Locator locator(UiAiCaseStepDO step) {
        return PlaywrightFetchUtil.locate(step.getLocationType(), step.getLocationExpress());
    }

    private String safeTrim(String value) {
        return value == null ? null : value.trim();
    }

    private UiOperationResultDTO buildAssertResult(PlaywrightOperationTypeEnum type, boolean actual, boolean expect) {
        return UiOperationResultDTO.builder()
                .operationState(actual == expect)
                .operationType(type.name())
                .actualValue(actual)
                .expectValue(expect)
                .build();
    }

    private UiOperationResultDTO buildAssertResult(PlaywrightOperationTypeEnum type, Object actual, Object expect, boolean pass) {
        return UiOperationResultDTO.builder()
                .operationState(pass)
                .operationType(type.name())
                .actualValue(actual)
                .expectValue(expect)
                .build();
    }
}
