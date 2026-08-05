#!/usr/bin/env bash
# Glen 云测平台 - 简易接口压测脚本（基于项目内置 JMeter 5.5）
# 用法:
#   ./stress-api.sh                         # 默认压测登录接口
#   ./stress-api.sh 20 60 http://127.0.0.1:8000/account-service/api/v1/account/login
# 参数: 并发数  时长(秒)  URL

set -euo pipefail

THREADS="${1:-10}"
DURATION="${2:-60}"
URL="${3:-http://127.0.0.1:8000/account-service/api/v1/account/login}"
METHOD="${4:-POST}"
BODY="${5:-{\"identifier\":\"admin\",\"credential\":\"123456\",\"identityType\":\"mail\"}}"

JMETER_HOME="/home/yun-glenautotest/backend/glen-engine/source/apache-jmeter-5.5"
JMETER_BIN="${JMETER_HOME}/bin/jmeter"
WORK_DIR="/home/yun-glenautotest/monitoring/jmeter"
TS="$(date +%Y%m%d_%H%M%S)"
JMX="${WORK_DIR}/api-stress-${TS}.jmx"
RESULT="${WORK_DIR}/result-${TS}.jtl"
REPORT_DIR="${WORK_DIR}/report-${TS}"

if [[ ! -x "${JMETER_BIN}" ]]; then
  echo "未找到 JMeter: ${JMETER_BIN}"
  exit 1
fi

mkdir -p "${WORK_DIR}" "${REPORT_DIR}"

# 生成最小可运行的 HTTP 压测计划
cat > "${JMX}" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2" properties="5.0" jmeter="5.5">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="Glen API Stress" enabled="true">
      <stringProp name="TestPlan.comments">auto generated</stringProp>
      <boolProp name="TestPlan.functional_mode">false</boolProp>
      <boolProp name="TestPlan.serialize_threadgroups">false</boolProp>
      <elementProp name="TestPlan.user_defined_variables" elementType="Arguments" guiclass="ArgumentsPanel" testclass="Arguments" testname="User Defined Variables" enabled="true">
        <collectionProp name="Arguments.arguments"/>
      </elementProp>
    </TestPlan>
    <hashTree>
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="API Thread Group" enabled="true">
        <stringProp name="ThreadGroup.on_sample_error">continue</stringProp>
        <elementProp name="ThreadGroup.main_controller" elementType="LoopController" guiclass="LoopControlPanel" testclass="LoopController" testname="Loop Controller" enabled="true">
          <boolProp name="LoopController.continue_forever">true</boolProp>
          <intProp name="LoopController.loops">-1</intProp>
        </elementProp>
        <stringProp name="ThreadGroup.num_threads">${THREADS}</stringProp>
        <stringProp name="ThreadGroup.ramp_time">5</stringProp>
        <boolProp name="ThreadGroup.scheduler">true</boolProp>
        <stringProp name="ThreadGroup.duration">${DURATION}</stringProp>
        <stringProp name="ThreadGroup.delay"></stringProp>
      </ThreadGroup>
      <hashTree>
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="HTTP Request" enabled="true">
          <boolProp name="HTTPSampler.postBodyRaw">true</boolProp>
          <elementProp name="HTTPsampler.Arguments" elementType="Arguments">
            <collectionProp name="Arguments.arguments">
              <elementProp name="" elementType="HTTPArgument">
                <boolProp name="HTTPArgument.always_encode">false</boolProp>
                <stringProp name="Argument.value">${BODY}</stringProp>
                <stringProp name="Argument.metadata">=</stringProp>
              </elementProp>
            </collectionProp>
          </elementProp>
          <stringProp name="HTTPSampler.domain"></stringProp>
          <stringProp name="HTTPSampler.port"></stringProp>
          <stringProp name="HTTPSampler.protocol"></stringProp>
          <stringProp name="HTTPSampler.contentEncoding">UTF-8</stringProp>
          <stringProp name="HTTPSampler.path">${URL}</stringProp>
          <stringProp name="HTTPSampler.method">${METHOD}</stringProp>
          <boolProp name="HTTPSampler.follow_redirects">true</boolProp>
          <boolProp name="HTTPSampler.auto_redirects">false</boolProp>
          <boolProp name="HTTPSampler.use_keepalive">true</boolProp>
          <boolProp name="HTTPSampler.DO_MULTIPART_POST">false</boolProp>
          <stringProp name="HTTPSampler.embedded_url_re"></stringProp>
          <stringProp name="HTTPSampler.connect_timeout">5000</stringProp>
          <stringProp name="HTTPSampler.response_timeout">30000</stringProp>
        </HTTPSamplerProxy>
        <hashTree>
          <HeaderManager guiclass="HeaderPanel" testclass="HeaderManager" testname="HTTP Header Manager" enabled="true">
            <collectionProp name="HeaderManager.headers">
              <elementProp name="" elementType="Header">
                <stringProp name="Header.name">Content-Type</stringProp>
                <stringProp name="Header.value">application/json</stringProp>
              </elementProp>
            </collectionProp>
          </HeaderManager>
          <hashTree/>
        </hashTree>
      </hashTree>
    </hashTree>
  </hashTree>
</jmeterTestPlan>
EOF

echo "=========================================="
echo "  Glen 接口压测"
echo "=========================================="
echo "并发: ${THREADS}"
echo "时长: ${DURATION}s"
echo "方法: ${METHOD}"
echo "URL : ${URL}"
echo "结果: ${RESULT}"
echo "报告: ${REPORT_DIR}"
echo "Grafana: http://<服务器IP>:3000  (admin / glen123456)"
echo "Prometheus: http://<服务器IP>:9091"
echo "=========================================="
echo "建议另开终端观察:"
echo "  - Grafana Explore: process_cpu_usage / jvm_memory_used_bytes / hikaricp_connections_active"
echo "  - node: node_cpu_seconds_total / node_memory_MemAvailable_bytes / node_disk_io_time_seconds_total"
echo "=========================================="

cd "${JMETER_HOME}/bin"
./jmeter -n -t "${JMX}" -l "${RESULT}" -e -o "${REPORT_DIR}"

echo ""
echo "压测完成。"
echo "JMeter HTML 报告: ${REPORT_DIR}/index.html"
echo "可用浏览器打开，或: python3 -m http.server 18080 -d ${REPORT_DIR}"
