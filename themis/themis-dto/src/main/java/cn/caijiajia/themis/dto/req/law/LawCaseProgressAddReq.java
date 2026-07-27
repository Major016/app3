package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * The type Law case progress add req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "LawCaseProgressAddReq",description = "新增案件进展请求体")
public class LawCaseProgressAddReq {
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不为空")
    private String orderNo;

    @ApiModelProperty("案件进展")
    @NotBlank(message = "案件进展不为空")
    private String progressType;

    @ApiModelProperty("案件内容")
    private String progressContent;

    @ApiModelProperty("附件内容")
    @Valid
    private List<LawCaseProgressAttachInfoReq> attachContent;

}
