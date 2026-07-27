package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FollowupAttributeDTO {
    @ApiModelProperty("属性code")
    private String attributeCode;

    @ApiModelProperty("属性名")
    private String attributeName;

    @ApiModelProperty("属性值")
    private String attributeValue;
}
