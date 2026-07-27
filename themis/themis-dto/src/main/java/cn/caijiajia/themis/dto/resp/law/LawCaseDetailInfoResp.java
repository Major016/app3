package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law case detail info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/18
 */
@Data
@ApiModel(value = "LawCaseDetailInfoResp",description = "案件详情-订单详情响应实体")
public class LawCaseDetailInfoResp {
    //客户信息

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户姓名")
    private String cusNam;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("性别")
    private String sexTyp;

    @ApiModelProperty("民族")
    private String minZu;

    @ApiModelProperty("手机号")
    private String regMob;

    @ApiModelProperty("身份证号")
    private String idtNo;

    @ApiModelProperty("身份证地址")
    private String idtAdr;

    //订单信息

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("资方订单号")
    private String fndOrdNo;

    @ApiModelProperty("资金方名称")
    private String bnkNam;

    @ApiModelProperty("担保公司")
    private String guaCmp;

    @ApiModelProperty("债权主体")
    private String subMai;

    @ApiModelProperty("放款金额(单位:元)")
    private double prcAmt;

    @ApiModelProperty("放款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date fstItsDte;

    @ApiModelProperty("借款期数")
    private Integer stgNum;


    @ApiModelProperty("综合利率")
    private double yerFeeRat;

    @ApiModelProperty("还款方式")
    private String repayment;

    @ApiModelProperty("收款银行卡卡号")
    private String crdNo;

    @ApiModelProperty("收款银行卡开户行")
    private String crdBnkNam;

    @ApiModelProperty("首逾日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date fstOvdDte;

    @ApiModelProperty("逾期天数")
    private Integer ovdDay;

    @ApiModelProperty("已还期数")
    private Integer payOffCnt;

    @ApiModelProperty("剩余总额")
    private double unpaidAmt;

    @ApiModelProperty("剩余本金")
    private double lftRepPrc;

    @ApiModelProperty("剩余利息")
    private double lftRepInt;

    @ApiModelProperty("剩余担保费")
    private double lftRepGuaFee;

    @ApiModelProperty("剩余罚息")
    private double lftRepIts;

    @ApiModelProperty("剩余滞纳金")
    private double lftRepLatFee;

    @ApiModelProperty("最后一次还款时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lstRepTim;

    @ApiModelProperty("委案到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("实际代偿金额")
    private double actAmt;

    @ApiModelProperty("最后一次代偿日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date repBnkDte;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("剩余未还总额")
    @NumberFormat("##.00")
    private double lftUnpaidAmt;

    @ApiModelProperty("剩余未还本金")
    @NumberFormat("##.00")
    private double lftUnpaidPrc;
}
