package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppealCallbackBo {

    @ApiModelProperty("回调的类型")
    private String event_type;

    @ApiModelProperty("回调发起时间")
    private String create_time;

    @ApiModelProperty("回调的描述:申诉单状态更新")
    private String summary;

    @ApiModelProperty("回调data实体")
    private AppealCallbackDataBo data;

}
