package cn.caijiajia.aresplus.dto.vo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * FollowupAttributeVO
 *
 * @author shijianpeng
 */
@Data
public class FollowupAttributeVO {
    @ApiModelProperty("属性code")
    private String attributeCode;
    @ApiModelProperty("属性值")
    private String attributeValue;
}