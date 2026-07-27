package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 新增案件调整类型请求参数
 * @Date: 10:03 上午 2020/11/20
 */

@Data
public class AddAdjustTypeRequest {
    @ApiModelProperty(value = "类型名称")
    @NotNull(message = "请填写类型名称")
    private String name;

    @ApiModelProperty(value = "案件调整类型状态")
    @NotNull(message = "请选择案件调整状态")
    private CommonState status;

    @ApiModelProperty(value = "标签ID集合")
    private List<Long> tagIds;

    @ApiModelProperty(value = "释放的标签ID集合")
    private List<Long> delTagIds;

    @ApiModelProperty(value = "调整注记")
    @NotNull(message = "请填写调整注记")
    private String note;
}
