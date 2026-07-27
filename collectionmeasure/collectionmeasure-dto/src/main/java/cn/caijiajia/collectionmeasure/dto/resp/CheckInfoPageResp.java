package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 账单分页响应
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInfoPageResp {
    @ApiModelProperty("账单编号")
    private String checkCode;

    @ApiModelProperty("批次编号")
    private String batchNo;

    @ApiModelProperty("客户编号")
    private String uid;

    @ApiModelProperty("经办名称")
    private String staffName;

    @ApiModelProperty("队列")
    private String queue;

    @ApiModelProperty("规则码")
    private String roleCode;

    @ApiModelProperty("费用类型")
    private String feeName;

    @ApiModelProperty("费用类型编号")
    private String feeCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("计费方式")
    private String billingMode;

    @ApiModelProperty("单价")
    private String price;

    @ApiModelProperty("计费数")
    private String chargingNum;

    @ApiModelProperty("佣金比例")
    private String commissionRatio;

    @ApiModelProperty("计费金额")
    private String chargingAmount;

    @ApiModelProperty("账单金额")
    private String checkAmount;

    @ApiModelProperty("关联业务单号")
    private String businessNo;

    @ApiModelProperty("业务发生时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date businessTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("对账单编号")
    private String statementAccountCode;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("额外费用")
    private String extraFee;

    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("业务分类")
    private String bizScene;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商类型名称")
    private String supplierTypeName;
}
