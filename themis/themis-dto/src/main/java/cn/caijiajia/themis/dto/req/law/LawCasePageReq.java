package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 案件查询Req
 *
 * @author shijianpeng
 */
@ApiModel("案件查询Req")
@EqualsAndHashCode(callSuper = true)
@Data
public class LawCasePageReq extends PageReq {
    private static final long serialVersionUID = -4266942495160738169L;
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
}
