package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 20:59
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallChannelResp", description = "渠道查询返回实体")
public class AiCallChannelResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("租户号")
    private String tenant;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("渠道code")
    private String channelCode;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("删除标记")
    private String delFlag;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
