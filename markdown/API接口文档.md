# Glen 云测平台 API 接口文档

> 由后端 Controller 自动汇总生成，经网关统一访问。

## 通用说明

| 项 | 说明 |
|----|------|
| 网关地址 | 本机 `http://127.0.0.1:8000`；线上环境 `https://glentest.cn` |
| 路径前缀 | `/account-service/**`、`/engine-service/**`、`/data-service/**`（网关 StripPrefix=1） |
| 鉴权 | 除登录/注册、Prometheus、CI 触发外，请求头需带 `satoken` |
| CI 鉴权 | `POST /engine-service/api/v1/ci/trigger` 使用 `X-CI-Token`，详见 [CI触发说明.md](./CI触发说明.md) |
| 响应格式 | `JsonData`：`{ code, data, msg, success }`，`code=0` 成功 |
| 方法 ALL | `@RequestMapping` 未限定动词，GET/POST 通常均可 |

**接口总数：145**

## 目录

- **account-service**
  - [权限与角色](#account-service-权限与角色)（9）
  - [账号](#account-service-账号)（8）
- **engine-service**
  - [Playwright 元素模块](#engine-service-Playwright-元素模块)（5）
  - [Playwright AI 用例](#engine-service-Playwright-AI-用例)（8）
  - [Playwright AI 用例步骤](#engine-service-Playwright-AI-用例步骤)（3）
  - [Selenium UI 用例](#engine-service-Selenium-UI-用例)（7）
  - [Playwright 元素库](#engine-service-Playwright-元素库)（5）
  - [Selenium UI 用例步骤](#engine-service-Selenium-UI-用例步骤)（3）
  - [Playwright AI 用例模块](#engine-service-Playwright-AI-用例模块)（5）
  - [Selenium 元素模块](#engine-service-Selenium-元素模块)（5）
  - [Selenium 元素库](#engine-service-Selenium-元素库)（5）
  - [Selenium UI 用例模块](#engine-service-Selenium-UI-用例模块)（5）
  - [压测用例模块](#engine-service-压测用例模块)（5）
  - [压测用例](#engine-service-压测用例)（7）
  - [API 接口库](#engine-service-API-接口库)（5）
  - [API 用例步骤](#engine-service-API-用例步骤)（3）
  - [API 用例模块](#engine-service-API-用例模块)（5）
  - [API 接口模块](#engine-service-API-接口模块)（5）
  - [API 用例](#engine-service-API-用例)（7）
  - [测试桩（压测/联调用）](#engine-service-测试桩（压测/联调用）)（10）
  - [AI 生成](#engine-service-AI-生成)（2）
  - [通知配置](#engine-service-通知配置)（2）
  - [字典](#engine-service-字典)（1）
  - [CI 触发](#engine-service-CI-触发)（1）
  - [定时计划](#engine-service-定时计划)（4）
  - [文件](#engine-service-文件)（3）
  - [项目](#engine-service-项目)（4）
  - [环境](#engine-service-环境)（4）
  - [仪表盘](#engine-service-仪表盘)（2）
- **data-service**
  - [测试报告](#data-service-测试报告)（6）
  - [报告详情](#data-service-报告详情)（1）

---

## 服务：`account-service`

### 权限与角色

<a id="account-service-权限与角色"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `GET` | `/account-service/api/permit/v1/permission/list` | 获取全部权限 | — |
| `POST` | `/account-service/api/permit/v1/role/add` | 新增角色 | Body `RoleAddReq` |
| `POST` | `/account-service/api/permit/v1/role/addPermission` | 给某个角色新增权限 | Body `RoleAddPermissionReq` |
| `POST` | `/account-service/api/permit/v1/role/addRoleByAccountId` | 给某个账号新增角色 | Body `AccountRoleAddReq` |
| `POST` | `/account-service/api/permit/v1/role/delPermission` | 某个角色移除权限 | Body `RoleDelPermissionReq` |
| `POST` | `/account-service/api/permit/v1/role/delRoleByAccountId` | 给某个账号移除角色 | Body `AccountRoleDelReq` |
| `POST` | `/account-service/api/permit/v1/role/delete` | 删除角色 | Body `RoleDelReq` |
| `GET` | `/account-service/api/permit/v1/role/findRoleByAccountId` | 查找某个账号的角色和权限 | Query `accountId` |
| `GET` | `/account-service/api/permit/v1/role/list` | 查看全部角色列表 | — |

### 账号

<a id="account-service-账号"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/account-service/api/v1/account/del` | 根据id删除 | Body `AccountDelReq` |
| `GET` | `/account-service/api/v1/account/findLoginAccountRole` | 根据登录账号获取角色信息 | — |
| `POST` | `/account-service/api/v1/account/login` | 登录接口 | Body `AccountLoginReq` |
| `GET` | `/account-service/api/v1/account/logout` | 退出登录接口 | — |
| `POST` | `/account-service/api/v1/account/page` | 分页查看账号列表 | Body `AccountPageReq` |
| `POST` | `/account-service/api/v1/account/register` | 注册接口 | Body `AccountRegisterReq` |
| `POST` | `/account-service/api/v1/account/update` | 更新账号状态 | Body `AccountUpdateReq` |
| `POST` | `/account-service/api/v1/account/updatePassword` | 当前登录用户修改密码 | Body `AccountUpdatePasswordReq` |

---

## 服务：`engine-service`

### Playwright 元素模块

<a id="engine-service-Playwright-元素模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `ALL` | `/engine-service/api/v1/ui_pw_element_module/del` | 删除Playwright元素模块 | Body `UiPwElementModuleDelReq` |
| `ALL` | `/engine-service/api/v1/ui_pw_element_module/find` | 获取Playwright元素模块详情 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_pw_element_module/list` | 获取项目Playwright元素模块列表 | Query `projectId` |
| `ALL` | `/engine-service/api/v1/ui_pw_element_module/save` | 保存Playwright元素模块 | Body `UiPwElementModuleSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_pw_element_module/update` | 更新Playwright元素模块 | Body `UiPwElementModuleUpdateReq` |

### Playwright AI 用例

<a id="engine-service-Playwright-AI-用例"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_ai_case/batch_execute` | 批量执行 | Body `UiAiCaseBatchExecuteReq` |
| `ALL` | `/engine-service/api/v1/ui_ai_case/del` | 删除 | Body `UiAiCaseDelReq` |
| `GET` | `/engine-service/api/v1/ui_ai_case/execute` | 执行单个用例 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/ui_ai_case/execute_by_module` | 按模块执行 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_ai_case/find` | 详情查询 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/ui_ai_case/parse_codegen` | 解析 Playwright Codegen 脚本为可回填的步骤列表（M1） | Body `PlaywrightCodegenParseReq` |
| `ALL` | `/engine-service/api/v1/ui_ai_case/save` | 新增/保存 | Body `UiAiCaseSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_ai_case/update` | 更新 | Body `UiAiCaseUpdateReq` |

### Playwright AI 用例步骤

<a id="engine-service-Playwright-AI-用例步骤"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_ai_case_step/delete` | 删除 | Body `UiAiCaseStepDelReq` |
| `POST` | `/engine-service/api/v1/ui_ai_case_step/save` | 新增/保存 | Body `UiAiCaseStepSaveReq` |
| `POST` | `/engine-service/api/v1/ui_ai_case_step/update` | 更新 | Body `UiAiCaseStepUpdateReq` |

### Selenium UI 用例

<a id="engine-service-Selenium-UI-用例"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_case/batch_execute` | 批量执行用例 | Body `UiCaseBatchExecuteReq` |
| `ALL` | `/engine-service/api/v1/ui_case/del` | 删除 | Body `UiCaseDelReq` |
| `GET` | `/engine-service/api/v1/ui_case/execute` | 执行单个用例 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/ui_case/execute_by_module` | 按模块执行用例 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_case/find` | 详情查询 | Query `projectId`；Query `id` |
| `ALL` | `/engine-service/api/v1/ui_case/save` | 新增 | Body `UiCaseSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_case/update` | 更新 | Body `UiCaseUpdateReq` |

### Playwright 元素库

<a id="engine-service-Playwright-元素库"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_pw_element/del` | 删除Playwright元素 | Body `UiPwElementDelReq` |
| `GET` | `/engine-service/api/v1/ui_pw_element/find` | 根据id查找Playwright元素 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/ui_pw_element/findByIds` | 批量查询Playwright元素（用于前端显示元素库最新定位信息） | Query `String`；Query `requestBody` |
| `POST` | `/engine-service/api/v1/ui_pw_element/save` | 保存Playwright元素 | Body `UiPwElementSaveReq` |
| `POST` | `/engine-service/api/v1/ui_pw_element/update` | 更新Playwright元素 | Body `UiPwElementUpdateReq` |

### Selenium UI 用例步骤

<a id="engine-service-Selenium-UI-用例步骤"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_case_step/delete` | 删除 | Body `UiCaseStepDelReq` |
| `POST` | `/engine-service/api/v1/ui_case_step/save` | 新增/保存 | Body `UiCaseStepSaveReq` |
| `POST` | `/engine-service/api/v1/ui_case_step/update` | 更新 | Body `UiCaseStepUpdateReq` |

### Playwright AI 用例模块

<a id="engine-service-Playwright-AI-用例模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `ALL` | `/engine-service/api/v1/ui_ai_case_module/del` | 删除 | Body `UiAiCaseModuleDelReq` |
| `ALL` | `/engine-service/api/v1/ui_ai_case_module/find` | 详情查询 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_ai_case_module/list` | 列表查询 | Query `projectId` |
| `ALL` | `/engine-service/api/v1/ui_ai_case_module/save` | 新增/保存 | Body `UiAiCaseModuleSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_ai_case_module/update` | 更新 | Body `UiAiCaseModuleUpdateReq` |

### Selenium 元素模块

<a id="engine-service-Selenium-元素模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `ALL` | `/engine-service/api/v1/ui_element_module/del` | 删除UI元素模块 | Body `UiElementModuleDelReq` |
| `ALL` | `/engine-service/api/v1/ui_element_module/find` | 获取UI元素模块详情 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_element_module/list` | 获取项目UI元素模块列表 | Query `projectId` |
| `ALL` | `/engine-service/api/v1/ui_element_module/save` | 保存UI元素模块 | Body `UiElementModuleSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_element_module/update` | 更新UI元素模块 | Body `UiElementModuleUpdateReq` |

### Selenium 元素库

<a id="engine-service-Selenium-元素库"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ui_element/del` | 删除UI元素 | Body `UiElementDelReq` |
| `GET` | `/engine-service/api/v1/ui_element/find` | 根据id查找UI元素 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/ui_element/findByIds` | 批量查询UI元素（用于前端显示元素库最新定位信息） | Query `String`；Query `requestBody` |
| `POST` | `/engine-service/api/v1/ui_element/save` | 保存UI元素 | Body `UiElementSaveReq` |
| `POST` | `/engine-service/api/v1/ui_element/update` | 更新UI元素 | Body `UiElementUpdateReq` |

### Selenium UI 用例模块

<a id="engine-service-Selenium-UI-用例模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `ALL` | `/engine-service/api/v1/ui_case_module/del` | 删除项目模块 | Body `UiCaseModuleDelReq` |
| `ALL` | `/engine-service/api/v1/ui_case_module/find` | 获取项目模块详情 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/ui_case_module/list` | 获取项目模块列表 | Query `projectId` |
| `ALL` | `/engine-service/api/v1/ui_case_module/save` | 保存项目模块 | Body `UiCaseModuleSaveReq` |
| `ALL` | `/engine-service/api/v1/ui_case_module/update` | 更新项目模块 | Body `UiCaseModuleUpdateReq` |

### 压测用例模块

<a id="engine-service-压测用例模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/stress_case_module/del` | 删除 | Body `StressCaseModuleDelReq` |
| `GET` | `/engine-service/api/v1/stress_case_module/find` | findById | Query `projectId`；Query `moduleId` |
| `GET` | `/engine-service/api/v1/stress_case_module/list` | 列表查询 | Query `projectId` |
| `POST` | `/engine-service/api/v1/stress_case_module/save` | 新增/保存 | Body `StressCaseModuleSaveReq` |
| `POST` | `/engine-service/api/v1/stress_case_module/update` | 更新 | Body `StressCaseModuleUpdateReq` |

### 压测用例

<a id="engine-service-压测用例"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/stress_case/batch_execute` | 批量执行用例 | Body `StressCaseBatchExecuteReq` |
| `POST` | `/engine-service/api/v1/stress_case/del` | 删除 | Body `StressCaseDelReq` |
| `GET` | `/engine-service/api/v1/stress_case/execute` | 执行单个用例 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/stress_case/execute_by_module` | 按模块执行用例 | Query `projectId`；Query `moduleId` |
| `ALL` | `/engine-service/api/v1/stress_case/find` | findById | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/stress_case/save` | 新增/保存 | Body `StressCaseSaveReq` |
| `ALL` | `/engine-service/api/v1/stress_case/update` | 更新 | Body `StressCaseUpdateReq` |

### API 接口库

<a id="engine-service-API-接口库"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/api/del` | 删除接口 | Body `ApiDelReq` |
| `GET` | `/engine-service/api/v1/api/find` | 根据projectId和id查找 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/api/findByIds` | 批量查询接口（用于接口库同步） | Query `String`；Query `requestBody` |
| `POST` | `/engine-service/api/v1/api/save` | 保存接口 | Body `ApiSaveReq` |
| `POST` | `/engine-service/api/v1/api/update` | 修改接口 | Body `ApiUpdateReq` |

### API 用例步骤

<a id="engine-service-API-用例步骤"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/api_case_step/delete` | 删除接口 | Body `ApiCaseStepDelReq` |
| `POST` | `/engine-service/api/v1/api_case_step/save` | 保存接口 | Body `ApiCaseStepSaveReq` |
| `POST` | `/engine-service/api/v1/api_case_step/update` | 修改接口 | Body `ApiCaseStepUpdateReq` |

### API 用例模块

<a id="engine-service-API-用例模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/api_case_module/delete` | 删除 | Body `ApiCaseModuleDelReq` |
| `GET` | `/engine-service/api/v1/api_case_module/find` | find查找 | Query `projectId`；Query `moduleId` |
| `GET` | `/engine-service/api/v1/api_case_module/list` | 列表接口 | Query `projectId` |
| `POST` | `/engine-service/api/v1/api_case_module/save` | save保存 | Body `ApiCaseModuleSaveReq` |
| `POST` | `/engine-service/api/v1/api_case_module/update` | update修改 | Body `ApiCaseModuleUpdateReq` |

### API 接口模块

<a id="engine-service-API-接口模块"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/api_module/del` | 根据projectId和moduleId删除用例模块 | Body `ApiModuleDelReq` |
| `GET` | `/engine-service/api/v1/api_module/find` | 根据id查找 | Query `projectId`；Query `moduleId` |
| `GET` | `/engine-service/api/v1/api_module/list` | 列表查询 | Query `projectId` |
| `POST` | `/engine-service/api/v1/api_module/save` | 保存 | Body `ApiModuleSaveReq` |
| `POST` | `/engine-service/api/v1/api_module/update` | 更新 | Body `ApiModuleUpdateReq` |

### API 用例

<a id="engine-service-API-用例"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/api_case/batch_execute` | 批量执行用例 | Body `ApiCaseBatchExecuteReq` |
| `POST` | `/engine-service/api/v1/api_case/del` | 删除 | Body `ApiCaseDelReq` |
| `GET` | `/engine-service/api/v1/api_case/execute` | 执行单个用例 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/api_case/execute_by_module` | 按模块执行用例 | Query `projectId`；Query `moduleId` |
| `GET` | `/engine-service/api/v1/api_case/find` | 根据id查找用例 | Query `projectId`；Query `id` |
| `POST` | `/engine-service/api/v1/api_case/save` | 保存 | Body `ApiCaseSaveReq` |
| `POST` | `/engine-service/api/v1/api_case/update` | 修改 | Body `ApiCaseUpdateReq` |

### 测试桩（压测/联调用）

<a id="engine-service-测试桩（压测/联调用）"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `ALL` | `/engine-service/api/v1/test/login_form` | form表单提交，不能json | Query `mail`；Query `pwd` |
| `POST` | `/engine-service/api/v1/test/pay_json` | json提交 | Query `String`；Query `map` |
| `POST` | `/engine-service/api/v1/test/pay_json_sleep` | json提交, 加上随机睡眠时间 | Query `String`；Query `map` |
| `GET` | `/engine-service/api/v1/test/query` | get方式提交 | Query `id` |
| `GET` | `/engine-service/api/v1/test/query_error_code` | get方式，id取模3是0后则http状态码500 | Query `id` |
| `GET` | `/engine-service/api/v1/test/query_sleep` | get方式，随机睡眠时间 | Query `id` |
| `POST` | `/engine-service/api/v2/test/buy` | 模拟下单，需要登录token，然后增加订单号 | Query `String`；Query `map` |
| `GET` | `/engine-service/api/v2/test/detail` | 详情 | Query `id` |
| `POST` | `/engine-service/api/v2/test/login_form` | form表单登录，生成令牌 | Query `mail`；Query `pwd` |
| `POST` | `/engine-service/api/v2/test/upload` | 模拟文件上传 | Query `file` |

### AI 生成

<a id="engine-service-AI-生成"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ai/generate-ui-ai-steps` | 根据自然语言生成 Playwright 语义的 AI 用例（名称、描述、步骤），供「AI用例管理」菜单使用 | Body `GenerateRequest` |
| `POST` | `/engine-service/api/v1/ai/generate-ui-steps` | 根据自然语言生成 UI 自动化步骤 | Body `GenerateRequest` |

### 通知配置

<a id="engine-service-通知配置"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `GET` | `/engine-service/api/v1/notify_config/get` | 查询 | — |
| `POST` | `/engine-service/api/v1/notify_config/save` | 新增/保存 | Body `NotifyConfigSaveReq` |

### 字典

<a id="engine-service-字典"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `GET` | `/engine-service/api/v1/dict/list` | 根据分类获取字典，支持传递多个，参数格式: xxx,aaa,bbb | Query `category` |

### CI 触发

<a id="engine-service-CI-触发"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/ci/trigger` | 代码提交触发用例执行 | Body `CiTriggerReq` |

### 定时计划

<a id="engine-service-定时计划"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/plan_job/del` | 删除 | Body `PlanJobDelReq` |
| `POST` | `/engine-service/api/v1/plan_job/page` | 分页接口 | Body `PlanJobPageReq` |
| `POST` | `/engine-service/api/v1/plan_job/save` | 新增 | Body `PlanJobSaveReq` |
| `POST` | `/engine-service/api/v1/plan_job/update` | 更新 | Body `PlanJobUpdateReq` |

### 文件

<a id="engine-service-文件"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `GET` | `/engine-service/api/v1/file/get_temp_url` | 获取临时访问url | Query `fileUrl` |
| `GET` | `/engine-service/api/v1/file/stream` | 浏览器可直接播放/预览的同源流（video/img src），避免 MinIO localhost 临时链在用户浏览器不可达 | — |
| `POST` | `/engine-service/api/v1/file/upload` | 文件上传接口 | Query `file` |

### 项目

<a id="engine-service-项目"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/project/del` | 删除项目 | Body `ProjectDelReq` |
| `GET` | `/engine-service/api/v1/project/list` | 获取列表 | — |
| `POST` | `/engine-service/api/v1/project/save` | 保存项目 | Body `ProjectSaveReq` |
| `POST` | `/engine-service/api/v1/project/update` | 更新项目 | Body `ProjectUpdateReq` |

### 环境

<a id="engine-service-环境"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/engine-service/api/v1/env/del` | 删除 | Body `EnvironmentDelReq` |
| `GET` | `/engine-service/api/v1/env/list` | 列表查询 | Query `projectId` |
| `POST` | `/engine-service/api/v1/env/save` | 新增/保存 | Body `EnvironmentSaveReq` |
| `POST` | `/engine-service/api/v1/env/update` | 更新 | Body `EnvironmentUpdateReq` |

### 仪表盘

<a id="engine-service-仪表盘"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `GET` | `/engine-service/api/v1/dashboard/recent-executions` | 获取最近执行记录 | Query `false` |
| `GET` | `/engine-service/api/v1/dashboard/statistics` | 获取统计数据 | Query `projectId` |

---

## 服务：`data-service`

### 测试报告

<a id="data-service-测试报告"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/data-service/api/v1/report/batchDel` | 批量删除 | Body `ReportBatchDelReq` |
| `POST` | `/data-service/api/v1/report/del` | 删除 | Body `ReportDelReq` |
| `GET` | `/data-service/api/v1/report/export` | 导出报告 | Query `req` |
| `POST` | `/data-service/api/v1/report/page` | 分页接口 | Body `ReportPageReq` |
| `POST` | `/data-service/api/v1/report/save` | 新增/保存 | Body `ReportSaveReq` |
| `POST` | `/data-service/api/v1/report/update` | 更新 | Body `ReportUpdateReq` |

### 报告详情

<a id="data-service-报告详情"></a>

| 方法 | 网关路径 | 说明 | 参数 |
|------|----------|------|------|
| `POST` | `/data-service/api/v1/report_detail/page` | 分页查询接口 | Body `ReportDetailPageReq` |

---

## 附录：常用请求体

| 场景 | 要点 |
|------|------|
| 批量执行 | Body：`{ "projectId": 1, "caseIds": [1,2] }` |
| 按模块执行 | Query：`projectId` + `moduleId` |
| CI 触发 | Body：`projectId` + (`caseIds` / `moduleId` / `planJobId`)；Header：`X-CI-Token` |
| Codegen 解析 | Body：`{ "script": "..." }` |
| AI 生成 | Body：`{ "prompt": "..." }` |

*文档由源码 Controller 汇总；新增接口后请同步更新本文件。*
