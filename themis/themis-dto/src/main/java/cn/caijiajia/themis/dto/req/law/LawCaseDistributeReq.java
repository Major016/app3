package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 手动委案请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "手动委案请求")
public class LawCaseDistributeReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 5423093256234334386L;
    @ApiModelProperty("订单号")
    private List<String> orderNos;
    @ApiModelProperty("公司Code")
    @NotBlank(message = "公司不为空")
    private String companyCode;
}

