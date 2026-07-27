package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * AI音色训练任务查询
 * @author wangtianqi
 * @date 2025/1/15 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreTaskPageQueryReq", description = "AI音色管理页面列表接口")
public class AiTimbreTaskTrainPageQueryReq {

    @ApiModelProperty(value = "音色名称")
    private String timbreName;

    @ApiModelProperty("音色key")
    private String timbreKey;

    @ApiModelProperty("音色状态: 0 初始化, 1 训练中, 2 训练完成, 3 上线")
    private List<Integer> status;

    @ApiModelProperty("页码")
    private Integer pageNum;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

}
