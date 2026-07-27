package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 案件查询Req
 *
 * @author shijianpeng
 */
@ApiModel("案件查询Req")
@Data
public class LawCaseReq implements Serializable {
    private static final long serialVersionUID = -6209619903832575963L;
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
}
