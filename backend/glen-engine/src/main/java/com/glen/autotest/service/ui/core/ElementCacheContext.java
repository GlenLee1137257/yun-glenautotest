package com.glen.autotest.service.ui.core;

import com.glen.autotest.model.UiElementDO;
import com.glen.autotest.model.UiCaseStepDO;

import java.util.HashMap;
import java.util.Map;

/**
 * UI执行引擎缓存上下文
 * 用于在执行过程中缓存元素库和步骤引用数据，避免重复查询
 * 
 * @author Glen Team
 * @since 2026-01-31
 */
public class ElementCacheContext {
    
    /**
     * 元素库缓存：Map<元素ID, 元素对象>
     */
    private static final ThreadLocal<Map<Long, UiElementDO>> ELEMENT_CACHE = new ThreadLocal<>();
    
    /**
     * 步骤引用缓存：Map<步骤ID, 步骤对象>
     */
    private static final ThreadLocal<Map<Long, UiCaseStepDO>> STEP_CACHE = new ThreadLocal<>();
    
    /**
     * 设置元素库缓存
     * @param cache 元素库缓存Map
     */
    public static void setElementCache(Map<Long, UiElementDO> cache) {
        ELEMENT_CACHE.set(cache);
    }
    
    /**
     * 获取元素库缓存
     * @param elementId 元素ID
     * @return 元素对象，如果不存在返回null
     */
    public static UiElementDO getElement(Long elementId) {
        Map<Long, UiElementDO> cache = ELEMENT_CACHE.get();
        return cache != null ? cache.get(elementId) : null;
    }
    
    /**
     * 设置步骤引用缓存
     * @param cache 步骤缓存Map
     */
    public static void setStepCache(Map<Long, UiCaseStepDO> cache) {
        STEP_CACHE.set(cache);
    }
    
    /**
     * 获取步骤引用缓存
     * @param stepId 步骤ID
     * @return 步骤对象，如果不存在返回null
     */
    public static UiCaseStepDO getStep(Long stepId) {
        Map<Long, UiCaseStepDO> cache = STEP_CACHE.get();
        return cache != null ? cache.get(stepId) : null;
    }
    
    /**
     * 清理所有缓存（用例执行完成后调用）
     */
    public static void remove() {
        ELEMENT_CACHE.remove();
        STEP_CACHE.remove();
    }
}
