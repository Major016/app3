package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.model.TagModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 标签调整请求参数
 * @Date: 3:21 下午 2020/11/21
 */

@Data
public class TagSingleAdjustmentRequest {
    @ApiModelProperty(value = "账户号")
    @NotBlank(message = "请输入客户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户ID")
    private String personalId;

    @ApiModelProperty(value = "新增标签模型集合")
    private List<TagModel> addTags;

    @ApiModelProperty(value = "释放标签模型集合")
    private List<TagModel> delTags;

    @ApiModelProperty(value = "调整注记")
    @NotBlank(message = "请填写调整原因")
    private String note;
}
