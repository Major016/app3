package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.TagStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Auther: xiaqun
 * @Description: 修改标签状态请求参数
 * @Date: 3:27 下午 2020/11/18
 */

@Data
public class UpdateStatusRequest {
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "tag.id.is.not.null")
    private Long id;

    @ApiModelProperty(value = "标签状态")
    @NotNull(message = "tagStatus.is.not.null")
    private CommonState status;
}
