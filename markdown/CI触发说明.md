# CI / Webhook 触发说明

平台提供统一 Trigger API，兼容 **Gitee / GitHub / GitLab** 等流水线在代码提交后主动调用，异步执行用例。

## 接口

- **URL**：`POST /engine-service/api/v1/ci/trigger`
- **鉴权**：请求头 `X-CI-Token: <secret>`（也可用 `Authorization: Bearer <secret>`）
- **Token 配置**：环境变量 `CI_TRIGGER_TOKEN`（对应 `ci.trigger.token`）；未配置则拒绝触发
- **网关**：该路径已从 Sa-Token 登录校验中排除，仅校验 CI Token

### 请求体

```json
{
  "projectId": 1,
  "testType": "UI_AI",
  "caseIds": [101, 102],
  "moduleId": null,
  "planJobId": null,
  "source": "gitee",
  "ref": "main"
}
```

| 字段 | 说明 |
|------|------|
| `projectId` | 必填，项目 ID |
| `testType` | `API` / `UI` / `UI_AI` / `STRESS`（传 `planJobId` 时可省略，从计划读取） |
| `caseIds` | 用例 ID 列表 |
| `moduleId` | 按模块执行（无 `caseIds` 时使用） |
| `planJobId` | 立即执行该定时计划绑定的用例（不依赖 cron） |
| `source` / `ref` | 可选，写入日志便于追溯 |

三者选一：`caseIds`、`moduleId`、`planJobId`（优先 `planJobId`，其次 `caseIds`）。

### 响应

立即返回受理结果（用例在后台异步执行）：

```json
{
  "code": 0,
  "data": {
    "status": "ACCEPTED",
    "message": "已受理，用例将在后台异步执行，请稍后在测试报告中查看结果",
    "projectId": 1,
    "testType": "UI_AI",
    "caseIds": [101],
    "source": "gitee",
    "ref": "main"
  }
}
```

执行结果请到平台「测试报告」查看；若已配置飞书通知，成功/失败也会推送。

---

## curl 示例

将 `BASE`、`TOKEN`、`projectId`、`caseIds` 换成实际值：

```bash
BASE=https://glentest.cn   # 或本机网关 http://127.0.0.1:8000
TOKEN=你的CI_TRIGGER_TOKEN

curl -sS -X POST "$BASE/engine-service/api/v1/ci/trigger" \
  -H "Content-Type: application/json" \
  -H "X-CI-Token: $TOKEN" \
  -d '{
    "projectId": 1,
    "testType": "UI_AI",
    "caseIds": [101],
    "source": "curl",
    "ref": "manual"
  }'
```

按定时计划触发：

```bash
curl -sS -X POST "$BASE/engine-service/api/v1/ci/trigger" \
  -H "Content-Type: application/json" \
  -H "X-CI-Token: $TOKEN" \
  -d '{
    "projectId": 1,
    "planJobId": 5,
    "source": "curl",
    "ref": "plan"
  }'
```

---

## Gitee Go 流水线示例

在 `.gitee/workflows/ci.yml`（或流水线脚本）中：

```yaml
name: Glen CI Trigger
on:
  push:
    branches: [master, main, develop]

jobs:
  trigger-autotest:
    runs-on: ubuntu-latest
    steps:
      - name: Trigger Glen Autotest
        env:
          CI_TOKEN: ${{ secrets.GLEN_CI_TOKEN }}
          GLEN_BASE: https://glentest.cn
        run: |
          curl -sS -X POST "$GLEN_BASE/engine-service/api/v1/ci/trigger" \
            -H "Content-Type: application/json" \
            -H "X-CI-Token: $CI_TOKEN" \
            -d "{
              \"projectId\": 1,
              \"testType\": \"UI_AI\",
              \"caseIds\": [101],
              \"source\": \"gitee\",
              \"ref\": \"${{ gitee.ref }}\"
            }"
```

在 Gitee 仓库 **设置 → 流水线/密钥** 中配置 `GLEN_CI_TOKEN`，值与服务器 `CI_TRIGGER_TOKEN` 一致。

---

## GitHub Actions 示例

```yaml
name: Glen CI Trigger
on:
  push:
    branches: [main, master, develop]

jobs:
  trigger-autotest:
    runs-on: ubuntu-latest
    steps:
      - name: Trigger Glen Autotest
        env:
          CI_TOKEN: ${{ secrets.GLEN_CI_TOKEN }}
          GLEN_BASE: https://glentest.cn
        run: |
          curl -sS -X POST "$GLEN_BASE/engine-service/api/v1/ci/trigger" \
            -H "Content-Type: application/json" \
            -H "X-CI-Token: $CI_TOKEN" \
            -d "{
              \"projectId\": 1,
              \"testType\": \"UI_AI\",
              \"caseIds\": [101],
              \"source\": \"github\",
              \"ref\": \"${{ github.ref_name }}\"
            }"
```

在 GitHub 仓库 **Settings → Secrets and variables → Actions** 中新增 `GLEN_CI_TOKEN`。

---

## 运维注意

1. Token 仅放在服务器环境变量与 CI Secrets，不要写入仓库明文。
2. 修改 Token 后需重启 `glen-engine`（并确保网关已部署含放行规则的版本）。
3. UI / Playwright 用例执行时间较长，接口只负责受理，勿在流水线里同步等待完整结果。
4. 若返回「CI Token 无效」：检查 Header 名称与环境变量是否一致、网关是否指向新版本 engine。
