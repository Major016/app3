package cn.caijiajia.themis.dto.resp.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单受让方信息响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssigneeInfoResp {

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    /**
     * 案件状态
     * 取值：已出让、未出让、已失效等
     */
    @ApiModelProperty(value = "案件状态")
    private String caseStatus;

    /**
     * 资产包批次号
     * 如果订单未关联资产包则为 null
     */
    @ApiModelProperty(value = "资产包批次号")
    private String assetPackageBatchNo;

    /**
     * 受让机构编号
     * 如果订单未关联资产包则为 null
     */
    @ApiModelProperty(value = "受让机构编号")
    private String assigneeCode;

    /**
     * 受让机构名称
     * 如果订单未关联资产包则为 null
     */
    @ApiModelProperty(value = "受让机构名称")
    private String assigneeName;

    /**
     * 出让时间
     * 格式：YYYY-MM-DD HH:mm:ss
     * 如果订单未关联资产包则为 null
     */
    @ApiModelProperty(value = "出让时间")
    private String transferTime;

    /**
     * 受让机构联系电话
     * 如果订单未关联资产包或未配置则为空字符串
     */
    @ApiModelProperty(value = "受让机构联系电话")
    private String assigneePhone;

    /**
     * 是否支持APP还款
     * true - 支持（字段值为 1）
     * false - 不支持（字段值为 0）
     * null - 订单未关联资产包或资产包字段未配置
     */
    @ApiModelProperty(value = "是否支持APP还款")
    private Boolean supportAppRepay;
}
