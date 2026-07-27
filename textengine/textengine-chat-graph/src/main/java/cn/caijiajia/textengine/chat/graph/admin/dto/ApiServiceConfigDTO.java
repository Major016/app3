package cn.caijiajia.textengine.chat.graph.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * API服务YAML配置解析后的结构化对象。
 * <p>
 * 对应PRD中API服务的YAML配置结构，包含服务基本信息和入参/出参定义。
 * 由 {@code api_service.config_content} 字段中的YAML原文解析而来。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiServiceConfigDTO {

    /**
     * 服务唯一标识（创建后不可修改）
     * <p>命名规范：r前缀-读服务，w前缀-写服务，camelCase格式
     */
    private String code;

    /**
     * 服务描述
     */
    private String desc;

    /**
     * 应用标识（网关路由标识）
     * <p>完整调用地址 = http://{gateway}/{appName}/{url}
     */
    private String appName;

    /**
     * HTTP请求方法：GET / POST
     */
    private String method;

    /**
     * 接口地址
     */
    private String url;

    /**
     * 超时时间（毫秒），默认3000
     */
    private Integer timeout;

    /**
     * 入参列表
     */
    private List<ApiServiceFieldDTO> input;

    /**
     * 出参列表
     */
    private List<ApiServiceFieldDTO> output;

    /**
     * 顶层响应体 schema，用于描述直接返回 array 的服务响应体。
     */
    private ApiServiceFieldDTO outputSchema;
}
