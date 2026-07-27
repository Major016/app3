package cn.caijiajia.themis.domain.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * AssetDebtContractBO
 *
 * @author shijianpeng
 */
@Data
public class AssetDebtContractBO implements Serializable {
    private static final long serialVersionUID = -1159340378089759188L;
    @ApiModelProperty("客户姓名")
    private String cusNam;
    @ApiModelProperty("身份证号")
    private String idtNo;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("放款时间")
    private Date fstItsDte;
    @ApiModelProperty("借款本金")
    private BigDecimal prcAmt;
    @ApiModelProperty("借款期限")
    private Integer stgNum;
    @ApiModelProperty("剩余未还本金(单位:元)")
    private BigDecimal lftRepPrc;
    @ApiModelProperty("剩余未还滞纳金(单位:元)")
    private BigDecimal lftRepLatFee;
    @ApiModelProperty("剩余未还罚息(单位:元)")
    private BigDecimal lftRepIts;
    @ApiModelProperty("剩余未还利息(单位:元)")
    private BigDecimal lftRepInt;
    @ApiModelProperty("剩余未还担保费(单位:元)")
    private BigDecimal lftRepGuaFee;
}
