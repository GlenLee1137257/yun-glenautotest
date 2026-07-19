/**
 * 将元素库（Selenium By）定位转换为 Playwright 可用的定位类型/表达式。
 * 已是 Playwright 语义时原样返回。
 */
export interface PlaywrightLocator {
  locationType: string
  locationExpress: string
}

const PLAYWRIGHT_TYPES = new Set(['CSS_SELECTOR', 'XPATH', 'TEXT', 'TEST_ID'])

export function toPlaywrightLocator(
  locationType?: string | null,
  locationExpress?: string | null,
): PlaywrightLocator {
  const type = (locationType || '').trim().toUpperCase()
  const express = (locationExpress || '').trim()

  if (!type) {
    return { locationType: '', locationExpress: express }
  }
  if (PLAYWRIGHT_TYPES.has(type)) {
    return { locationType: type, locationExpress: express }
  }

  switch (type) {
    case 'ID':
      return {
        locationType: 'CSS_SELECTOR',
        locationExpress: express.startsWith('#') ? express : `#${express}`,
      }
    case 'NAME':
      return {
        locationType: 'CSS_SELECTOR',
        locationExpress: `[name="${express}"]`,
      }
    case 'CLASS_NAME': {
      const cls = express.replace(/\s+/g, '.').replace(/^\.+/, '')
      return {
        locationType: 'CSS_SELECTOR',
        locationExpress: cls.startsWith('.') ? cls : `.${cls}`,
      }
    }
    case 'TAG_NAME':
      return { locationType: 'CSS_SELECTOR', locationExpress: express }
    case 'LINK_TEXT':
    case 'PARTIAL_LINK_TEXT':
      return { locationType: 'TEXT', locationExpress: express }
    default:
      // 未知类型尽量按 CSS 处理，避免执行直接失败
      return { locationType: 'CSS_SELECTOR', locationExpress: express }
  }
}

/** 批量规范化步骤上的定位字段（含拖拽目标） */
export function normalizeStepLocators<T extends Record<string, any>>(step: T): T {
  if (step.locationType || step.locationExpress) {
    const converted = toPlaywrightLocator(step.locationType, step.locationExpress)
    step.locationType = converted.locationType
    step.locationExpress = converted.locationExpress
  }
  if (step.targetLocationType || step.targetLocationExpress) {
    const converted = toPlaywrightLocator(step.targetLocationType, step.targetLocationExpress)
    step.targetLocationType = converted.locationType
    step.targetLocationExpress = converted.locationExpress
  }
  return step
}
