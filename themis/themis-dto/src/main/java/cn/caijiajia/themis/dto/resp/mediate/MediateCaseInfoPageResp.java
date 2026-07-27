package cn.caijiajia.themis.dto.resp.mediate;

import cn.caijiajia.themis.dto.converter.DateConverter;
import cn.caijiajia.themis.dto.serializer.PriceToFenSerializer;
import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author qiumingli3368
 * @Description
 * @Date 2024/7/31
 */
@Data
@ApiModel(value = "MediateCaseInfoPageResp",description = "调解案件池查询响应实体")
public class MediateCaseInfoPageResp {


    /**
     * 调解案件号
     */
    @ApiModelProperty("调解案件号")
    @ExcelProperty(value = "调解案号")
    private String medNo;
    /**
     * 申请人名称
     */
    @ApiModelProperty("申请人姓名")
    @ExcelProperty(value = "申请人姓名")
    private String applyName;
    /**
     * 申请人证件号
     */
    @ApiModelProperty("申请人证件号")
    @ExcelIgnore
    private String applyIdCard;
    /**
     * 申请人联系电话
     */
    @ApiModelProperty("申请人联系电话")
    @ExcelIgnore
    private String applyPhone;
    /**
     * 被申请人姓名
     */
    @ApiModelProperty("被申请人姓名")
    @ExcelProperty(value = "被申请人姓名")
    private String respondentName;
    /**
     * 被申请人证件号
     */
    @ApiModelProperty("被申请人证件号")
    @ExcelIgnore
    private String respondentIdCard;
    /**
     * 被申请人联系人电话
     */
    @ApiModelProperty("被申请人联系人电话")
    @ExcelIgnore
    private String respondentPhone;
    /**
     * 客户唯一标识
     */
    @ApiModelProperty("客户唯一标识")
    @ExcelProperty(value = "客户唯一标识")
    private String channelCustNo;
    /**
     * 案件状态描述
     */
    @ApiModelProperty("案件状态描述")
    @ExcelProperty(value = "案件状态")
    private String caseStatusDesc;
    /**
     * 案件状态描述
     */
    @ApiModelProperty("案件状态")
    @ExcelIgnore
    private String caseStatus;
    /**
     * 调解结果描述
     */
    @ApiModelProperty("调解结果描述")
    @ExcelProperty(value = "调解结果")
    private String medStatusDesc;
    /**
     * 分案状态描述
     */
    @ApiModelProperty("分案状态描述")
    @ExcelProperty(value = "分案状态")
    private String allotStatusDesc;
    /**
     * 调解员
     */
    @ApiModelProperty("调解员")
    @ExcelProperty(value = "调解员")
    private String medOperatorName;
    /**
     * 申请调解金额
     */
    @ApiModelProperty("申请调解金额")
    @ExcelProperty(value = "申请调解金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal medMoney;
    /**
     * 调解受理日期
     */
    @ApiModelProperty("调解受理日期")
    @JSONField(format = "yyyy-MM-dd")
    @ExcelProperty(value = "调解受理日期", converter = DateConverter.class)
    private Date medAcceptDate;
    /**
     * 调解立案日期
     */
    @ApiModelProperty("调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    @ExcelProperty(value = "调解立案日期", converter = DateConverter.class)
    private Date medFilingDate;
    /**
     * 调解截至日期
     */
    @ApiModelProperty("调解截至日期")
    @JSONField(format = "yyyy-MM-dd")
    @ExcelProperty(value = "调解截至日期", converter = DateConverter.class)
    private Date medExpiryDate;
    /**
     * 案由
     */
    @ApiModelProperty("案由")
    @ExcelIgnore
    private String medReason;

    @ApiModelProperty("案件流水号")
    @ExcelIgnore
    private String medSerial;

    @ApiModelProperty("是否有案件申请书")
    @ExcelIgnore
    private boolean isMedContract;

    @ApiModelProperty("调解中心")
    private String medCenterCode;
}
