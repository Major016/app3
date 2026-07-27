package cn.caijiajia.textengine.agent.cs.config;

import cn.caijiajia.textengine.agent.cs.tool.ToolRegistry;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 工具自动注册配置
 *
 * <ul>
 *   <li>注解工具：启动时自动扫描所有包含 @Tool 方法的 Spring Bean 并注册到 ToolRegistry</li>
 *   <li>Api工具：从 CsAgentProperties 加载声明式 Api 工具并注册到ToolRegistry</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ToolAutoRegisterConfig {

    private final ToolRegistry toolRegistry;
    private final ApplicationContext applicationContext;
    private final CsAgentProperties csAgentProperties;

    /**
     * 自动扫描并注册所有工具
     */
    @PostConstruct
    public void registerAllTools() {
        log.info("开始自动扫描并注册工具...");

        // 1. 扫描 @Tool 注解工具
        this.registerAnnotatedTools();

        // 2. 加载 Api 工具
        this.registerApiTools();

        log.info("工具自动注册完成，总计 {} 个工具", toolRegistry.getToolCount());
    }

    /**
     * 扫描并注册 @Tool 注解工具
     */
    private void registerAnnotatedTools() {
        List<Object> toolProviders = findAllToolProviders();

        if (toolProviders.isEmpty()) {
            log.warn("未发现任何包含 @Tool 方法的 Bean");
            return;
        }

        log.info("发现 {} 个包含 @Tool 方法的 Bean，开始注册", toolProviders.size());

        for (Object toolProvider : toolProviders) {
            try {
                toolRegistry.register(toolProvider);
            } catch (Exception e) {
                log.error("注册注解工具失败: class={}", toolProvider.getClass().getName(), e);
            }
        }
    }

    /**
     * 加载声明式 Api 工具并注册
     */
    private void registerApiTools() {
        try {
            List<CsAgentProperties.ToolDef> toolDefs = toolRegistry.loadApiToolConfig(csAgentProperties.getTools());

            if (CollectionUtils.isEmpty(toolDefs)) {
                log.info("Api 工具配置为空，跳过Api工具注册");
                return;
            }

            for (CsAgentProperties.ToolDef def : toolDefs) {
                try {
                    ToolSpecification spec = toolRegistry.toToolSpecification(def);
                    toolRegistry.registerApiTool(spec, def);
                } catch (Exception e) {
                    log.error("注册Api工具失败: name={}", def.getName(), e);
                }
            }

            log.info("Api工具注册完成，共 {} 个", toolDefs.size());

        } catch (Exception e) {
            log.error("加载Api工具配置失败，Api工具注册跳过", e);
        }
    }

    /**
     * 查找所有包含 @Tool 方法的 Bean
     *
     * @return toolProvider 列表
     */
    private List<Object> findAllToolProviders() {
        List<Object> toolProviders = new ArrayList<>();

        // 获取所有 Bean
        String[] beanNames = applicationContext.getBeanDefinitionNames();

        for (String beanName : beanNames) {
            try {
                Object bean = applicationContext.getBean(beanName);

                // 检查 Bean 是否包含 @Tool 方法
                if (hasToolMethods(bean)) {
                    toolProviders.add(bean);
                    log.debug("发现 toolProvider: beanName={}, class={}",
                            beanName, bean.getClass().getSimpleName());
                }

            } catch (Exception e) {
                // 忽略无法获取的 Bean
                log.trace("无法获取 Bean: beanName={}", beanName);
            }
        }

        return toolProviders;
    }

    /**
     * 检查对象是否包含 @Tool 方法
     *
     * @param bean Bean 对象
     * @return 是否包含 @Tool 方法
     */
    private boolean hasToolMethods(Object bean) {
        if (bean == null) {
            return false;
        }

        Class<?> clazz = bean.getClass();

        // 遍历所有方法
        for (Method method : clazz.getDeclaredMethods()) {
            // 检查是否有 @Tool 注解
            if (method.isAnnotationPresent(dev.langchain4j.agent.tool.Tool.class)) {
                return true;
            }
        }

        return false;
    }
}
