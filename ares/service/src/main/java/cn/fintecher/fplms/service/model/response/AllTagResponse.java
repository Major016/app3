package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.entity.domain.UserTag;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description: 标签返回对象
 * @Date: 4:48 下午 2020/11/21
 */

@Data
public class AllTagResponse {
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "产品类型")
    private String productType;

    @ApiModelProperty(value = "客户ID")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "标签集合")
    private Set<UserTag> userTags;

    @ApiModelProperty(value = "max")
    private String max;

    @ApiModelProperty(value = "标签内容")
    private String tagContent;
}
