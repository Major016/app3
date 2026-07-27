package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;
import java.util.List;

/**
 * The type Law case progress edit req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "LawCaseProgressEditReq",description = "编辑案件进展请求体")
public class LawCaseProgressEditReq {
    @ApiModelProperty("进展id")
    @Positive(message = "进展id无效")
    private Long id;

    @ApiModelProperty("案件进展")
    private String progressType;

    @ApiModelProperty("案件内容")
    private String progressContent;

    @ApiModelProperty("附件内容")
    @Valid
    private List<LawCaseProgressAttachInfoReq> attachContent;

}
