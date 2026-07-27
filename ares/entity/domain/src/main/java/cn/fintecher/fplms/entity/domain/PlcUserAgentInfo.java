package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CallServiceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 员工服务商账号表
* @TableName plc_user_agent_info
*/
@Data
@Entity
@Table(name = "plc_user_agent_info")
@org.hibernate.annotations.Table(appliesTo = "plc_user_agent_info",comment = "员工坐席表")
public class PlcUserAgentInfo implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10875566210L;

    /**
    * 主键ID
    */
    @ApiModelProperty("主键ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 员工ID
    */
    @ApiModelProperty("员工ID")
    private Long userId;
    /**
    * 账号坐席号
    */
    @ApiModelProperty("账号坐席号")
    private String accountId;
    /**
    * 分机号
    */
    @ApiModelProperty("分机号")
    private String agentExt;
    /**
    * 话务商 度言:duyan
    */
    @ApiModelProperty("话务商")
    @Enumerated(EnumType.STRING)
    private CallServiceType callService;
    /**
    * 删除状态  0：未删除；1：已删除
    */
    @ApiModelProperty("删除状态  0：未删除；1：已删除")
    private Integer deleteStatus;
    /**
    * 创建人ID
    */
    @ApiModelProperty("创建人ID")
    private Long createdId;
    /**
    * 创建人姓名
    */
    @ApiModelProperty("创建人姓名")
    private String createdRealName;
    /**
    * 修改人ID
    */
    @ApiModelProperty("修改人ID")
    private Long updatedId;
    /**
    * 修改人姓名
    */
    @ApiModelProperty("修改人姓名")
    private String updatedRealName;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    private Date updatedAt;




}
