package cn.caijiajia.aresplus.dto.req.synthesize;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InBoundQueryRequest extends PageRequest {

    private static final long serialVersionUID = 2051366182441751252L;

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
}
