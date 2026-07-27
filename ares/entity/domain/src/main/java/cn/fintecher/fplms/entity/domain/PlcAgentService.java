package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CallServiceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 供应商账号资源表
* @TableName plc_agent_service
*/
@Data
@Entity
@Table(name = "plc_agent_service")
@org.hibernate.annotations.Table(appliesTo = "plc_agent_service",comment = "员工坐席表")
public class PlcAgentService implements Serializable {

    //序列化版本号
    private static final long serialVersionUID = -10111901L;

    /**
    * 主键id
    */
    @ApiModelProperty("主键id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 账号/坐席号
    */
    @ApiModelProperty("账号/坐席号")
    private String accountId;
    /**
    * 分机号
    */
    @ApiModelProperty("分机号")
    private String agentExt;
    /**
    * 话务商
    */
    @ApiModelProperty("话务商")
    @Enumerated(EnumType.STRING)
    private CallServiceType callService;
    /**
    * 是否占用  0：未占用；1：已占用
    */
    @ApiModelProperty("是否占用  0：未占用；1：已占用")
    private Integer isUse;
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
