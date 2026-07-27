package cn.caijiajia.themis.dto.resp.asset;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * AssetBatchInfoResp
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetBatchInfoResp", description = "批次信息查询响应实体")
public class AssetBatchInfoResp implements Serializable {
    private static final long serialVersionUID = 748953425495766718L;
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("资产包批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("债权主体-描述")
    private String transferSubjectDesc;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("状态")
    private String batchStatus;

    @ApiModelProperty("状态-描述")
    private String batchStatusDesc;

    @ApiModelProperty("是否发送短信回执:0-未发起,1-已发起")
    private Integer sendSmsReceipt;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("债转本金总额（单位:元）:剩余未还本金之和")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("资产总额（单位:元）:剩余未还总额")
    private BigDecimal totalUnpaidAmt;

    @ApiModelProperty("封包时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date packetTime;

    @ApiModelProperty("出让时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date soldTime;

    @ApiModelProperty("材料是否推送:1-是,0-否")
    private String sftpSend;

    @ApiModelProperty("备注")
    private List<String> remarks;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("债转协议状态:1-已生成,0-未生成")
    private String debtContractStatus;

    @ApiModelProperty("是否支持APP还款:1-支持,0-不支持")
    private Integer supportAppRepay;
}
