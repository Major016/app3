package cn.caijiajia.themis.dto.req.mediate;

import cn.caijiajia.themis.dto.req.PageReq;
import cn.caijiajia.themis.dto.serializer.PriceToFenSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author qiumingli3368
 * @Description
 * @Date 2024/7/30
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Data
@ApiModel(value = "MediateCaseInfoQueryReq",description = "调解案件池查询请求")
public class MediateCaseInfoQueryReq extends PageReq {

    private static final long serialVersionUID = -8487198425746563968L;

    @ApiModelProperty("调解案件号，精确查询")
    private String medNo;
    @ApiModelProperty("申请方姓名，精确查询")
    private String applyName;
    @ApiModelProperty("被申请方姓名，精确查询")
    private String respondentName;
    @ApiModelProperty("客户唯一标识，最大100个")
    private List<String> channelCustNs;
    @ApiModelProperty("案件状态")
    private List<String> caseStatus;
    @ApiModelProperty("分案状态")
    private List<String> allotStatus;
    @ApiModelProperty("调解员姓名，精确查询")
    private String medOperatorName;
    @ApiModelProperty("调解状态")
    private List<String> medStatus;
    @ApiModelProperty("申请调解金额，最小值(包含)")
    @JSONField(deserializeUsing = PriceToFenSerializer.class)
    private BigDecimal medMoneyMin;
    @ApiModelProperty("申请调解金额，最大值(包含)")
    @JSONField(deserializeUsing = PriceToFenSerializer.class)
    private BigDecimal medMoneyMax;
    @ApiModelProperty("调解受理日期开始(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medAcceptDateStart;
    @ApiModelProperty("调解受理日期结束(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medAcceptDateEnd;
    @ApiModelProperty("调解立案日期开始(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medFilingDateStart;
    @ApiModelProperty("调解立案日期结束(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medFilingDateEnd;
    @ApiModelProperty("调解截止日期开始(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medExpiryDateStart;
    @ApiModelProperty("调解截止日期结束(包含)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date medExpiryDateEnd;

    @ApiModelProperty("调解中心")
    private String medCenterCode;
}
