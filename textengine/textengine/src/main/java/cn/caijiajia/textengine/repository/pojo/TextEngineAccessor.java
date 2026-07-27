package cn.caijiajia.textengine.repository.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * AI对话接入方管理表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "text_engine_accessor")
public class TextEngineAccessor {


    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 接入方编码(唯一标识)
     */
    @Column(name = "accessor_code", length = 64, nullable = false)
    private String accessorCode;

    /**
     * 接入方名称
     */
    @Column(name = "accessor_name", length = 128, nullable = false)
    private String accessorName;

    /**
     * API密钥
     */
    @Column(name = "api_key", length = 128, nullable = false)
    private String apiKey;

    /**
     * 状态: ENABLED-启用, DISABLED-禁用
     */
    @Column(name = "status", length = 16, nullable = false)
    private String status;

    /**
     * 备注
     */
    @Column(name = "remark", length = 512)
    private String remark;

    /**
     * 是否删除: 0-否, 1-是
     */
    @Column(name = "is_deleted", nullable = false)
    private Integer isDeleted;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 修改人
     */
    @Column(name = "updated_by", length = 64)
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
