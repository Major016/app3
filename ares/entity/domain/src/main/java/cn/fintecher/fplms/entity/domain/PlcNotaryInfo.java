package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 赋强公证信息表
* @TableName plc_notary_info
*/
@Data
@Entity
@Table( name ="plc_notary_info")
@org.hibernate.annotations.Table(appliesTo = "plc_notary_info",comment = "赋强公证信息表")
public class PlcNotaryInfo implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
    * 主键id
    */
    @ApiModelProperty("主键id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 业务流水号
    */
    @ApiModelProperty("业务流水号")
    private String businessNo;
    /**
    * 客户号
    */
    @ApiModelProperty("客户号")
    private String caseNumber;
    /**
    * 订单号
    */
    @ApiModelProperty("订单号")
    private String orderNo;
    /**
    * 业务场景:reduce 减免,stopcall 停催
    */
    @ApiModelProperty("业务场景:reduce 减免,stopcall 停催")
    private String businessScene;
    /**
    * 业务模式:guarantee 融担,loan 小贷
    */
    @ApiModelProperty("业务模式:guarantee 融担,loan 小贷")
    private String businessMode;
    /**
    * 申请时间
    */
    @ApiModelProperty("申请时间")
    private Date applyAt;
    /**
    * 公证申请编号
    */
    @ApiModelProperty("公证申请编号")
    private String applyBusId;
    /**
    * 执行时间
    */
    @ApiModelProperty("执行时间")
    private Date executeAt;
    /**
    * 公证执行编号
    */
    @ApiModelProperty("公证执行编号")
    private String executeBusId;
    /**
    * 状态：SUCCESS:成功,RUNNING:运行中,FAIL:失败.INIT:正在初始化
    */
    @ApiModelProperty("状态：SUCCESS:成功,RUNNING:运行中,FAIL:失败.INIT:正在初始化")
    private String status;
    /**
    * 申请过期时间
    */
    @ApiModelProperty("申请过期时间")
    private Date applyExpireAt;
    /**
    * 执行过期时间
    */
    @ApiModelProperty("执行过期时间")
    private Date executeExpireAt;
    /**
    * 申请理由
    */
    @ApiModelProperty("申请理由")
    private String applyReason;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;
    /**
    * 操作人ID
    */
    @ApiModelProperty("操作人ID")
    private Long operatorId;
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
