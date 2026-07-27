package cn.caijiajia.textengine.repository.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 机器人模型映射关系
 * 
 * @author admin
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "text_engine_robot_model_relation")
public class TextEngineRobotModelRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ApiModelProperty("主键ID")
    private Long id;

    @Column(name = "robot_uuid")
    @ApiModelProperty("文本机器人编码")
    private String robotUuid;

    @Column(name = "relation_uuid")
    @ApiModelProperty("关系编码")
    private String relationUuid;

    @Column(name = "relation_name")
    @ApiModelProperty("关系名称")
    private String relationName;

    @Column(name = "relation_type")
    @ApiModelProperty("DH(贷后)、DX(电销)、KF(客服)等")
    private String relationType;

    @Column(name = "business_type")
    @ApiModelProperty("业务场景:DHS3BR、DHS3SF、DHS1BR、DHS1SF等等等")
    private String businessType;

    @Column(name = "relation_data")
    @ApiModelProperty("关系信息(JSON)")
    private String relationData;

    /**
     * 状态: ENABLED-启用, DISABLED-禁用
     * 默认值：'ENABLED'
     */
    @Column(name = "status")
    @ApiModelProperty("状态: ENABLED-启用, DISABLED-禁用")
    private String status;

    @Column(name = "remark")
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 是否系统默认: 0-否, 1-是
     * 默认值：0
     */
    @Column(name = "is_system")
    @ApiModelProperty("是否系统默认: 0-否, 1-是")
    private Byte isSystem;

    /**
     * 是否删除: 0-否, 1-是
     * 默认值：0
     */
    @Column(name = "is_deleted")
    @ApiModelProperty("是否删除: 0-否, 1-是")
    private Byte isDeleted;

    @Column(name = "created_by")
    @ApiModelProperty("创建人")
    private String createdBy;

    @Column(name = "updated_by")
    @ApiModelProperty("修改人")
    private String updatedBy;

    @Column(name = "created_at")
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @Column(name = "updated_at")
    @ApiModelProperty("更新时间")
    private Date updatedAt;


}
