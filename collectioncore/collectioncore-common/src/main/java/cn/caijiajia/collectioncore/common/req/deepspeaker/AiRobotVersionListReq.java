package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 文件名：AiRobotVersionListReq
 * 创建日期：2025/10/31
 * 作者：guorenjie
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionListReq", description = "机器人版本查詢请求")
public class AiRobotVersionListReq {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小")
    private Integer pageSize;

}
