package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 案件打标
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "LawCaseTagReq", description = "案件打标请求")
public class LawCaseTagReq implements Serializable {
    private static final long serialVersionUID = -7483843123090412679L;
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    @ApiModelProperty("打标类型")
    @NotBlank(message = "打标类型不能为空")
    private String tagType;
}
