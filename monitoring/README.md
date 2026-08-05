# Glen 监控与接口压测

## 已安装组件

| 组件 | 地址 | 账号 |
|------|------|------|
| Grafana | **https://glentest.cn/grafana/** | admin / glen123456 |
| Prometheus | **https://glentest.cn/prometheus/** | 无 |
| Node Exporter | 容器内 9100（由 Prometheus 抓取） | - |

> 说明：云安全组通常未放行 `3000/9091`，外网请走已开放的 **443** 反代地址。  
> 直连 `http://IP:3000` 会超时属正常现象；本机仍可访问 `127.0.0.1:3000`。

## 启停

```bash
cd /home/yun-glenautotest/monitoring
docker compose up -d
docker compose ps
docker compose logs -f grafana
docker compose down   # 停止（保留数据卷）
```

## Grafana 快速看板

1. 打开 Grafana → Explore → 选择 **Prometheus**
2. 常用查询（压测时对照）：

```promql
# CPU 使用率（进程）
process_cpu_usage{application="glen-engine"}

# JVM 堆内存
jvm_memory_used_bytes{application="glen-engine",area="heap"}

# DB 连接池活跃连接
hikaricp_connections_active{application="glen-engine"}

# 主机 CPU（1 - idle）
1 - avg(rate(node_cpu_seconds_total{mode="idle"}[1m]))

# 主机可用内存
node_memory_MemAvailable_bytes

# 磁盘 IO 时间占比
rate(node_disk_io_time_seconds_total[1m])
```

也可导入官方仪表盘：Grafana → Dashboards → Import  
- Node Exporter: `1860`  
- JVM Micrometer: `4701`

## 接口压测怎么做（对齐简历流程）

### 1. 算目标 TPS（二八法则）

```text
基准 TPS = (日 PV × 0.8) ÷ (24 × 3600 × 0.2) = (日 PV × 0.8) ÷ 17280
挑战 TPS = 基准 TPS × 2
并发数 ≈ TPS × 平均响应时间(秒)
```

例：日 PV 15 万 → 基准 TPS ≈ 7，挑战 TPS ≈ 14；若 RT≈1s，则约 7～14 并发。

### 2. 用项目内 JMeter 压测

脚本已放在：

```bash
chmod +x /home/yun-glenautotest/monitoring/jmeter/stress-api.sh

# 默认：10 并发，压测 60 秒，登录接口
./monitoring/jmeter/stress-api.sh

# 自定义：并发 时长 URL
./monitoring/jmeter/stress-api.sh 14 120 \
  'http://127.0.0.1:8000/account-service/api/v1/account/login'
```

梯度加压建议（与简历一致）：

```bash
for c in 10 20 30 50 70; do
  echo "==== ${c} 并发 ===="
  ./monitoring/jmeter/stress-api.sh "$c" 60 \
    'http://127.0.0.1:8000/account-service/api/v1/account/login'
  sleep 30
done
```

### 3. 压测时看什么

| 现象 | 可能原因 |
|------|----------|
| RT↑ + CPU >80% | 应用/服务器计算瓶颈 |
| RT↑ + HikariCP 连接高 / 慢查询 | 慢 SQL、缺索引、连接池不足 |
| RT↑ + CPU 不高 | 下游慢、锁等待、网络 |
| 错误率↑ + 内存持续涨 | 可能内存泄漏 |
| 缓存未命中升高 | RT↑，DB/CPU 压力升高 |

对照方式：左边看 JMeter Aggregate Report（TPS / RT / Error%），右边看 Grafana。

### 4. 需要登录态的接口

先登录拿 `satoken`，再在 JMeter Header Manager 加：

```text
satoken: <登录返回的 tokenValue>
Content-Type: application/json
```

平台网关地址一般为：`http://127.0.0.1:8000`

### 5. 指标来源

各 Java 服务已暴露：

- `http://127.0.0.1:8000/actuator/prometheus`（gateway）
- `http://127.0.0.1:8081/actuator/prometheus`（account）
- `http://127.0.0.1:8082/actuator/prometheus`（data）
- `http://127.0.0.1:8083/actuator/prometheus`（engine）
