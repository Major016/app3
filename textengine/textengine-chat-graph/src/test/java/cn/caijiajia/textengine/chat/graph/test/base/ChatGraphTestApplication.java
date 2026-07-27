package cn.caijiajia.textengine.chat.graph.test.base;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.metrics.client.api.ServiceMetrics;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.LinkedHashMap;
import java.util.concurrent.Executor;

/**
 * chat-graph 集成测试应用。
 *
 * @author AI
 * @since 2026-05-21
 */
@SpringBootApplication(scanBasePackages = "cn.caijiajia.textengine.chat.graph",
        excludeName = {
                "cn.caijiajia.config.starter.core.ConfigStarterAutoConfiguration",
                "cn.caijiajia.simbusiness.starter.SimbusinessStarterAutoConfiguration",
                "cn.caijiajia.confplus.starter.CjjConfplusAutoConfiguration",
                "cn.caijiajia.business.starter.BusinessStarterAutoConfiguration",
                "cn.caijiajia.tp.starter.DtpAutoConfiguration",
                "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration"
        })
public class ChatGraphTestApplication {

    /**
     * 集成测试中同步写入日志，避免异步线程导致断言不稳定。
     *
     * @return 同步执行器
     */
    @Bean("flowLogExecutor")
    @Primary
    public Executor flowLogExecutor() {
        return Runnable::run;
    }

    /**
     * 提供流程引擎默认配置。
     * <p>
     * 集成测试不连接配置中心，使用类内默认值即可覆盖缓存、LLM 兜底和日志配置。
     *
     * @return 流程引擎配置
     */
    @Bean
    @Primary
    public FlowConfigs flowConfigs() {
        return new FlowConfigs();
    }

    /**
     * 提供公司数据源 starter 固定引用的应用信息。
     * <p>
     * chat-graph 模块集成测试不启动主应用 framework starter，因此这里提供最小运行时元信息。
     *
     * @return 应用信息
     */
    @Bean("cjjAppInfo")
    public AppInfo cjjAppInfo() {
        AppInfo appInfo = new AppInfo();
        appInfo.setAppName("textengine-chat-graph-test");
        appInfo.setHostIp("127.0.0.1");
        appInfo.setServerIp("127.0.0.1");
        appInfo.setServerPort(0);
        return appInfo;
    }

    /**
     * 提供公司数据源 starter 固定引用的指标服务。
     * <p>
     * 测试环境关闭 DB metrics，但数据源 BeanDefinition 仍会注入该引用，因此使用无副作用实现。
     *
     * @return 指标服务
     */
    @Bean("serviceMetrics")
    public ServiceMetrics serviceMetrics() {
        return new NoopServiceMetrics();
    }

    /**
     * 无副作用指标实现。
     *
     * @author AI
     * @since 2026-05-21
     */
    public static class NoopServiceMetrics extends ServiceMetrics {

        /**
         * 跳过真实指标初始化。
         */
        @Override
        public void afterPropertiesSet() {
        }

        /**
         * 记录计数指标。
         *
         * @param name 指标名称
         * @param tags 指标标签
         * @return 固定返回值
         */
        @Override
        public double countWithEnv(String name, LinkedHashMap<String, String> tags) {
            return 0D;
        }

        /**
         * 记录计数指标。
         *
         * @param name  指标名称
         * @param tags  指标标签
         * @param count 指标值
         * @return 固定返回值
         */
        @Override
        public double countWithEnv(String name, LinkedHashMap<String, String> tags, double count) {
            return 0D;
        }

        /**
         * 记录 Gauge 指标。
         *
         * @param name  指标名称
         * @param value 指标值
         */
        @Override
        public void gaugeWithEnv(String name, double value) {
        }

        /**
         * 记录 Gauge 指标。
         *
         * @param name  指标名称
         * @param tags  指标标签
         * @param value 指标值
         */
        @Override
        public void gaugeWithEnv(String name, LinkedHashMap<String, String> tags, double value) {
        }
    }
}
