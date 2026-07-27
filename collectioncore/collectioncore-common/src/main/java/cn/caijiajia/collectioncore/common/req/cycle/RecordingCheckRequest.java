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
 * @date 2022/03/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "RecordingCheckRequest", description = "上传录音质检请求实体")
public class RecordingCheckRequest {

    @NotNull
    @ApiModelProperty("电话在客户内部系统中唯一标识")
    private String source_id;

    @NotNull
    @ApiModelProperty("电话录音下载地址")
    private String url;

    @NotNull
    @ApiModelProperty("拨打时间")
    private long timestamp;

    @NotNull
    @ApiModelProperty("会话类型")
    private String category;

    @ApiModelProperty("录音声道（s为坐席，c为客户）")
    private List<String> roles;

    @ApiModelProperty("是否为被呼叫人的首通电话")
    private Boolean is_initial;

    /**
     * name,id
     */
    @NotNull
    @ApiModelProperty("坐席对象")
    private Map<String, Object> staff;

    /**
     * id,phone,name,url,source,level,is_high_sea,user_defined_values
     */
    @NotNull
    @ApiModelProperty("客户对象")
    private Map<String, Object> customer;

    @ApiModelProperty("该通录音的回调地址")
    private String callback;

    @ApiModelProperty("录音优先级")
    private Integer priority;

    @ApiModelProperty("用户自定义的参数")
    private Map<String, String> user_defined_values;
}
