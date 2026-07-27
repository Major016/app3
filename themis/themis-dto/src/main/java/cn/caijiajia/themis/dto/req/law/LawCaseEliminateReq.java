package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 案件剔除请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "案件剔除请求")
public class LawCaseEliminateReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 3087920566513426091L;
    @ApiModelProperty("备注")
    private String remark;
}

