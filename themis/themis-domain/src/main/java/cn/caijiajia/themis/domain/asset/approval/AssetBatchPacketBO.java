package cn.caijiajia.themis.domain.asset.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 批次封包
 *
 * @author shijianpeng
 */
@Data
public class AssetBatchPacketBO implements Serializable {
    private static final long serialVersionUID = -6137285286938365380L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("债权主体-描述")
    private String transferSubjectDesc;
    @ApiModelProperty("客户数")
    private Long customerCount;
    @ApiModelProperty("资产笔数")
    private Long caseCount;
    @ApiModelProperty("案件总额（单位:元）:剩余未还本金之和")
    private String totalUnpaidPrincipal;
    @ApiModelProperty("案件总额（单位:元）:剩余未还总额")
    private String totalUnpaidAmt;
    @ApiModelProperty("备注")
    private String remark;
}