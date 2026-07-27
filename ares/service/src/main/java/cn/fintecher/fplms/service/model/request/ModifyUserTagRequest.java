package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 修改标签请求参数
 * @Date: 4:48 下午 2020/11/18
 */

@Data
public class ModifyUserTagRequest {
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "tag.id.is.not.null")
    private Long id;

    @ApiModelProperty(value = "标签代码")
    private String code;

    @ApiModelProperty(value = "标签描述")
    private String description;

    @ApiModelProperty(value = "标签状态")
    @NotNull(message = "tagStatus.is.not.null")
    private CommonState tagStatus;

    @ApiModelProperty(value = "标签性质")
    @NotNull(message = "property.is.not.null")
    private CommonFlag property;

    @ApiModelProperty(value = "优先级")
    @NotNull(message = "priority.is.not.null")
    private Integer priority;

    @ApiModelProperty(value = "所属组别")
    @NotNull(message = "systemGroup.is.not.null")
    private SystemGroup systemGroup;

    @ApiModelProperty(value = "是否可维护")
    @NotNull(message = "isMaintain.is.not.null")
    private CommonFlag isMaintain;

    @ApiModelProperty(value = "过期日类型")
    @NotNull(message = "expireType.is.not.null")
    private ExpireType expireType;

    @ApiModelProperty(value = "过期日期")
    private Date expirationDate;

    @ApiModelProperty(value = "过期自然月")
    private Integer expirationMonth;

    @ApiModelProperty(value = "标记注记")
    private String note;

    @ApiModelProperty(value = "标签来源")
    @NotNull(message = "tagSource.is.not.null")
    private TagSourceCategory tagSource;

    @ApiModelProperty(value = "特征值是否可见")
    @NotNull(message = "visible.is.not.null")
    private Integer visible;

}
