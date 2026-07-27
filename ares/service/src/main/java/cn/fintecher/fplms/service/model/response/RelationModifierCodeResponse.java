package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: chengyuanbo
 * @Date: 2020-12-30 11:23
 * @Description:
 */
@Data
public class RelationModifierCodeResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("代码名称")
    private String name;
}
