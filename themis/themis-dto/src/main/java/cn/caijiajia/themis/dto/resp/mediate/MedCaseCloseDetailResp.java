package cn.caijiajia.themis.dto.resp.mediate;

import cn.caijiajia.themis.dto.resp.law.FileUploadInfoResp;
import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class MedCaseCloseDetailResp {
    /**
     * 调解案件号
     */
    @ApiModelProperty("调解案件号")
    private String medNo;
    /**
     * 申请人名称
     */
    @ApiModelProperty("申请人姓名")
    private String applyName;
    /**
     * 被申请人姓名
     */
    @ApiModelProperty("被申请人姓名")
    private String respondentName;
    /**
     * 客户唯一标识
     */
    @ApiModelProperty("客户唯一标识")
    @ExcelProperty(value = "客户唯一标识")
    private String channelCustNo;
    /**
     * 申请调解金额
     */
    @ApiModelProperty("申请调解金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal medMoney;
    /**
     * 调解立案日期
     */
    @ApiModelProperty("调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medFilingDate;
    /**
     * 调解员
     */
    @ApiModelProperty("调解员")
    private String medOperatorName;
    /**
     * 案件状态描述
     */
    @ApiModelProperty("案件状态描述")
    private String caseStatusDesc;
    /**
     * 案件状态
     */
    @ApiModelProperty("案件状态")
    private String caseStatus;
    /**
     * 调解结果
     */
    @ApiModelProperty("调解结果描述")
    private String medStatusDesc;
    /**
     * 结案方式枚举
     */
    @ApiModelProperty("结案方式：MANUAL_CLOSING-人工结案，AUTO_CLOSING-自动结案")
    private String resolvedWay;

    /**
     * 结案方式描述
     */
    @ApiModelProperty("结案方式：MANUAL_CLOSING-人工结案，AUTO_CLOSING-自动结案")
    private String resolvedWayDesc;
    /**
     * 结案申请人姓名
     */
    @ApiModelProperty("结案申请人姓名")
    private String resolvedOperatorName;
    /**
     * 结案时间
     */
    @ApiModelProperty("结案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date resolvedDate;
    /**
     * 结案说明
     */
    @ApiModelProperty("结案说明")
    private String resolvedMsg;
    /**
     * 附件
     */
    @ApiModelProperty("附件")
    private FileUploadInfoResp file;
}
