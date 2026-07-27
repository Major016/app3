package cn.caijiajia.themis.dto.resp.mediate;

import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * SelectMedCaseInfoResp
 */
@Data
@ApiModel(value = "SelectMedCaseInfoResp",description = "案件列表查询响应实体")
public class SelectMedCaseInfoResp {
    @ApiModelProperty("调解案件号")
    private String medNo;

    @ApiModelProperty("申请人姓名")
    private String applyName;

    @ApiModelProperty("被申请人姓名")
    private String respondentName;

    @ApiModelProperty("被申请人证件号")
    private String respondentIdCard;

    @ApiModelProperty("被申请人联系人电话")
    private String respondentPhone;

    @ApiModelProperty("被申请人证件地址")
    private String respondentIdAddress;

    @ApiModelProperty("案由")
    private String medReason;

    @ApiModelProperty("申请调解金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal medMoney;

    @ApiModelProperty("调解受理日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medAcceptDate;
    /**
     * 调解立案日期
     */
    @ApiModelProperty("调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medFilingDate;

    @ApiModelProperty("调解员")
    private String medOperatorName;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("案件状态描述")
    private String caseStatusDesc;

    @ApiModelProperty("是否展示立案申请书")
    private boolean isMedContract;

    @ApiModelProperty("调解流水号")
    private String medSerial;

    @ApiModelProperty("认证")
    private String authCode;
}
