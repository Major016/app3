package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * API服务注册表实体。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "api_service")
public class ApiService {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 租户编码
     */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /**
     * 服务唯一标识（r_前缀-读服务, w_前缀-写服务）
     */
    @Column(name = "service_code", length = 64, nullable = false)
    private String serviceCode;

    /**
     * 服务名称
     */
    @Column(name = "service_name", length = 128, nullable = false)
    private String serviceName;

    /**
     * 服务描述
     */
    @Column(name = "service_desc", length = 256)
    private String serviceDesc;

    /**
     * 业务域
     */
    @Column(name = "biz_domain", length = 32)
    private String bizDomain;

    /**
     * 应用名称
     */
    @Column(name = "app_name", length = 64)
    private String appName;

    /**
     * 请求方法（GET/POST）
     */
    @Column(name = "method", length = 8, nullable = false)
    private String method;

    /**
     * 接口地址
     */
    @Column(name = "url", length = 512, nullable = false)
    private String url;

    /**
     * 超时时间（毫秒），默认3000
     */
    @Column(name = "timeout_ms", nullable = false)
    private Integer timeoutMs;

    /**
     * 重试次数，默认0
     */
    @Column(name = "retry", nullable = false)
    private Integer retry;

    /**
     * 配置原文（YAML/JSON）
     */
    @Column(name = "config_content")
    private String configContent;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 150, nullable = false)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 150, nullable = false)
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
}
