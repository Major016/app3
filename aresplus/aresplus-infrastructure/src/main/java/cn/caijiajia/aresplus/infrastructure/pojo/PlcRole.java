package cn.caijiajia.aresplus.infrastructure.pojo;

import lombok.Data;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色表
 * @TableName plc_role
 */
@Table(name = "plc_role")
@Data
public class PlcRole implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorRealName;

    /**
     * 更新人姓名
     */
    private String updateRealName;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 更新人ID
     */
    private Long updateUserId;

    /**
     * 公司CODE
     */
    private String companyCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色状态
     */
    private String roleStatus;

    /**
     * 操作人代号
     */
    private String operatorCode;

    /**
     * 创建时间
     */
    private Date timeCreated;

    /**
     * 修改时间
     */
    private Date timeModified;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;

    private static final long serialVersionUID = 1L;
}