package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * 文件名：AiRobotNameListReq
 * 创建日期：2025/11/17
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotNameListReq", description = "机器人列表")
public class AiRobotNameListReq {

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("业务类型")
    private List<String> businessTypes;

    @ApiModelProperty("是否过滤生效中")
    private Boolean active;


}
