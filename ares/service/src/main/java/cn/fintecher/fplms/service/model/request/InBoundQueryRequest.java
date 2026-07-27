package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

@Data
public class InBoundQueryRequest {

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "uidList")
    private List<String> uidList;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiCnlLst;

    private List<String> caseNumberList;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        if (StringUtils.isNotBlank(this.uid)) {
            builder.and(qCaseInfo.uid.eq(this.uid));
        }
        if (CollectionUtils.isNotEmpty(this.uidList)) {
            builder.and(qCaseInfo.uid.in(this.uidList));
        }
        if (StringUtils.isNotBlank(this.personalName)) {
            builder.and(qCaseInfo.customerName.eq(this.personalName));
        }
        if (StringUtils.isNotBlank(this.idCard)) {
            builder.and(qCaseInfo.idCard.eq(this.idCard));
        }
        if(Objects.nonNull(this.apiCustomer)){
            builder.and(qCaseInfo.apiCustomer.contains(this.apiCustomer));
        }
        if(Objects.nonNull(this.apiCnlLst)){
            builder.and(qCaseInfo.apiChannelList.contains(this.apiCnlLst));
        }
        return builder;
    }

}
