package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 全部案件池-案件批量打标请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "全部案件池-案件批量打标请求")
public class LawCaseBatchTagReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 4661916291687206319L;
    @ApiModelProperty("打标类型")
    @NotBlank(message = "打标类型不能为空")
    private String tagType;
}