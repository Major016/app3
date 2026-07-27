package cn.caijiajia.textengine.repository.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * AI接入方与文本机器人授权关系表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "text_engine_accessor_robot_auth")
public class TextEngineAccessorRobotAuth {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 接入方ID
     */
    @Column(name = "accessor_id", nullable = false)
    private Long accessorId;

    /**
     * 接入方编码(唯一标识)
     */
    @Column(name = "accessor_code", length = 64, nullable = false)
    private String accessorCode;

    /**
     * 模型编码
     */
    @Column(name = "robot_uuid", length = 64, nullable = false)
    private String robotUuid;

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
