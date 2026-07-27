package cn.caijiajia.aresplus.infrastructure.pojo;

import javax.persistence.Table;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;


import java.util.Date;
import java.math.BigDecimal;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* 预测外呼PTP复核表
* @TableName plc_case_ptp_check_record
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="plc_case_ptp_check_record")
public class CasePtpCheckRecord {

    /**
    * 主键ID
    */
    @NotNull(message="[主键ID]不能为空")
    @ApiModelProperty("主键ID")
    private Long id;
    /**
    * 案件号
    */
    @Size(max= 350,message="编码长度不能超过350")
    @ApiModelProperty("案件号")
    private String caseNumber;
    /**
    * 复核时间yyyy-mm-dd hh:mm:ss
    */
    @ApiModelProperty("复核时间yyyy-mm-dd hh:mm:ss")
    private Date checkAt;
    /**
    * 复核金额
    */
    @ApiModelProperty("复核金额")
    private BigDecimal checkAmount;
    /**
    * 累计还款金额
    */
    @ApiModelProperty("累计还款金额")
    private BigDecimal totalRepayAmount;
    /**
    * BP状态：Y、N
    */
    @Size(max= 32,message="编码长度不能超过32")
    @ApiModelProperty("BP状态：Y、N")
    private String bpStatus;
    /**
    * 经办人id
    */
    @ApiModelProperty("经办人id")
    private Long handlerId;
    /**
    * 操作人ID
    */
    @ApiModelProperty("操作人ID")
    private Long operatorId;
    /**
    * 操作人姓名
    */
    @Size(max= 350,message="编码长度不能超过350")
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
    /**
    * 创建时间
    */
    @NotNull(message="[创建时间]不能为空")
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
    * 更新时间
    */
    @NotNull(message="[更新时间]不能为空")
    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
