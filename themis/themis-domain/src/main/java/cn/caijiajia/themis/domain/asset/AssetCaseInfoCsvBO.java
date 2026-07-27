package cn.caijiajia.themis.domain.asset;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * AssetCaseInfoCsvBO
 *
 * @author shijianpeng
 */
@Data
public class AssetCaseInfoCsvBO implements Serializable {
    private static final long serialVersionUID = -4339497182105259264L;
    @ApiModelProperty("客户姓名")
    @ExcelProperty(value = "客户姓名")
    private String cusNam;
    @ApiModelProperty("身份证号")
    @ExcelProperty(value = "身份证号")
    private String idtNo;
    @ApiModelProperty("性别")
    @ExcelProperty(value = "性别")
    private String sexTyp;
    @ApiModelProperty("民族")
    @ExcelProperty(value = "民族")
    private String minZu;
    @ApiModelProperty("手机号")
    @ExcelProperty(value = "手机号")
    private String regMob;
    @ApiModelProperty("身份证地址")
    @ExcelProperty(value = "身份证地址")
    private String idtAdr;
    @ApiModelProperty("客户uid")
    @ExcelProperty(value = "uid")
    private String uid;
    @ApiModelProperty("资方名称")
    @ExcelProperty(value = "资方名称")
    private String bnkNam;
    @ApiModelProperty("订单号")
    @ExcelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty("资方订单号")
    @ExcelProperty(value = "资方订单号")
    private String fndOrdNo;
    @ApiModelProperty("放款金额(单位:元)")
    @ExcelProperty(value = "放款金额")
    @NumberFormat("##.00")
    private double prcAmt;
    @ApiModelProperty("借款期限")
    @ExcelProperty(value = "借款期限")
    private Integer stgNum;
    @ApiModelProperty("借款渠道")
    @ExcelProperty(value = "借款渠道")
    private String loanChannel;
    @ApiModelProperty("还款方式")
    @ExcelProperty(value = "还款方式")
    private String repayment;
    @ApiModelProperty("放款日期")
    @ExcelProperty(value = "放款日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date fstItsDte;
    @ApiModelProperty("综合利率")
    @ExcelProperty(value = "综合利率")
    @NumberFormat("##.00")
    private double yerFeeRat;
    @ApiModelProperty("收款银行卡卡号")
    @ExcelProperty(value = "收款银行卡卡号")
    private String crdNo;
    @ApiModelProperty("收款银行卡开户行")
    @ExcelProperty(value = "收款银行卡开户行")
    private String crdBnkNam;
    @ApiModelProperty("首逾日期")
    @ExcelProperty(value = "首逾日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date fstOvdDte;
    @ApiModelProperty("逾期天数")
    @ExcelProperty(value = "逾期天数")
    private Integer ovdDay;
    @ApiModelProperty("已还期数")
    @ExcelProperty(value = "已还期数")
    private Integer payOffCnt;
    @ApiModelProperty("最后一次还款时间")
    @ExcelProperty(value = "最后一次还款时间")
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date lstRepTim;
    @ApiModelProperty("剩余未还本金(单位:元)")
    @ExcelProperty(value = "剩余未还本金")
    @NumberFormat("##.00")
    private double lftRepPrc;
    @ApiModelProperty("剩余未还利息(单位:元)")
    @ExcelProperty(value = "剩余未还利息")
    @NumberFormat("##.00")
    private double lftRepInt;
    @ApiModelProperty("剩余未还担保费(单位:元)")
    @ExcelProperty(value = "剩余未还担保费")
    @NumberFormat("##.00")
    private double lftRepGuaFee;
    @ApiModelProperty("剩余未还罚息(单位:元)")
    @ExcelProperty(value = "剩余未还罚息")
    @NumberFormat("##.00")
    private double lftRepIts;
    @ApiModelProperty("剩余未还滞纳金(单位:元)")
    @ExcelProperty(value = "剩余未还滞纳金")
    @NumberFormat("##.00")
    private double lftRepLatFee;
    @ApiModelProperty("实际代偿金额(单位:元)")
    @ExcelProperty(value = "实际代偿金额")
    @NumberFormat("##.00")
    private double actAmt;
    @ApiModelProperty("最后一次代偿日期")
    @ExcelProperty(value = "最后一次代偿日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date repBnkDte;
    @ApiModelProperty("担保机构全称")
    @ExcelProperty(value = "担保机构全称")
    private String guaCmp;
    @ApiModelProperty("债权主体")
    @ExcelProperty(value = "债权主体")
    private String subMai;
    @ApiModelProperty("批次号")
    @ExcelProperty(value = "批次号")
    private String batchNo;
    @ApiModelProperty("客户标签")
    @ExcelProperty(value = "客户标签")
    private String userTag;
}
