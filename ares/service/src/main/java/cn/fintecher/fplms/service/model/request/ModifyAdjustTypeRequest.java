package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 修改案件调整类型请求参数
 * @Date: 2:30 下午 2020/11/20
 */

@Data
public class ModifyAdjustTypeRequest {
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "案件调整类型状态")
    private CommonState status;

    @ApiModelProperty(value = "类型名称")
    private String name;

    @ApiModelProperty(value = "标签ID集合")
    private List<Long> tagIds;

    @ApiModelProperty(value = "释放的标签ID集合")
    private List<Long> delTagIds;

    @ApiModelProperty(value = "调整注记")
    private String note;
}
