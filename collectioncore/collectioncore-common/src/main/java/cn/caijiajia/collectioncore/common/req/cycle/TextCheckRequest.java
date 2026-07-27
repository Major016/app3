package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "TextCheckRequest", description = "上传文本质检请求实体")
public class TextCheckRequest {

    @NotNull
    @ApiModelProperty("会话在客户内部系统中唯一标识")
    private String source_id;

    @NotNull
    @ApiModelProperty("坐席id")
    private Map<String, String> staff;

    @NotNull
    @ApiModelProperty("客户id")
    private Map<String, String> customer;

    @NotNull
    @ApiModelProperty("会话类型")
    private String category;

    @NotNull
    @ApiModelProperty("开始时间（s）")
    private long start_time;

    @NotNull
    @ApiModelProperty("结束时间（s）")
    private long end_time;

    @NotNull
    @ApiModelProperty("文本列表")
    private List<MessageDetail> messages;

    @ApiModelProperty("用户自定义的参数")
    private Map<String, String> user_defined_values;
}
