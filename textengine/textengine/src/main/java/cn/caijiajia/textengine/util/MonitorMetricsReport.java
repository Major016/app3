package cn.caijiajia.textengine.util;

import cn.caijiajia.metrics.client.api.ServiceMetrics;
import cn.caijiajia.operationcommon.configs.OperationCommonConfigs;
import cn.caijiajia.operationcommon.monitor.domain.BaseBizAction;
import cn.caijiajia.operationcommon.monitor.domain.SLO;
import cn.caijiajia.operationcommon.monitor.service.BusinessMetricsCollector;
import cn.caijiajia.textengine.common.domain.log.RobotLatencyMetrics;
import io.micrometer.core.instrument.Tags;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

/**
 * 监控指标采集器
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class MonitorMetricsReport {


    @Autowired
    private BusinessMetricsCollector businessMetricsCollector;


    @Autowired
    private ServiceMetrics serviceMetrics;

    @Autowired
    private OperationCommonConfigs bizConf;


    /**
     * 耗时指标采集
     *
     * @param action         action
     * @param robotLatencyMetrics robotLatencyMetrics
     */
    public void latencyMetricsReport(String action, RobotLatencyMetrics robotLatencyMetrics) {
        try {
            Tags tags = Tags.empty();
            if (StringUtils.isNotBlank(robotLatencyMetrics.getIsFistChat())) {
                tags = Tags.of("isFistChat", robotLatencyMetrics.getIsFistChat());
            }
            businessMetricsCollector.latency(SLO.LOW_LATENCY, "llm", action, tags, robotLatencyMetrics.getLatencyMs());
        } catch (Exception e) {
            log.warn("[MonitorMetricsReport][latencyMetricsReport] Exception", e);
        }
    }


    /**
     * errorReport
     *
     * @param action action
     */
    public void errorReport(String action) {
        try {
            LinkedHashMap<String, String> tags = new LinkedHashMap<>();
            serviceMetrics.countWithEnv(this.generateMetricsName(action, "count"), tags);
        } catch (Exception e) {
            log.warn("[MonitorMetricsReport][errorReport] Exception", e);
        }
    }




    /**
     * latencyMetricsReport
     *
     * @param action      action
     * @param isHaveValue 是否有值 1有值，0没值，2没有意图
     */
    public void latencyMetricsReport(String action, String isHaveValue) {
        try {
            LinkedHashMap<String, String> tags = new LinkedHashMap<>();
            tags.put("isHaveValue", isHaveValue);
            serviceMetrics.countWithEnv(this.generateMetricsName(action, "count"), tags);
        } catch (Exception e) {
            log.warn("[MonitorMetricsReport][latencyMetricsReport] Exception", e);
        }

    }

    /**
     * generateMetricsName
     *
     * @param action      action
     * @param metricsType metricsType
     * @return String
     */
    private String generateMetricsName(String action, String metricsType) {
        return this.bizConf.getBizConfig().getBizStage() + "_llm" + "_" + action + "_" + metricsType;
    }
}
