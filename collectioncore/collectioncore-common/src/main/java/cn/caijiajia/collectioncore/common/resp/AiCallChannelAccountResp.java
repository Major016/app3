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
 * @date 2021/7/8 16:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallChannelAccountResp", description = "渠道账号查询返回实体")
public class AiCallChannelAccountResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("渠道code")
    private String channelCode;

    @ApiModelProperty("渠道账户")
    private String accountName;

    @ApiModelProperty("备注")
    private String memo;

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
