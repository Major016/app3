package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangdayong
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "SmsRecordReq", description = "短信流水查询")
public class SmsRecordReq {

    @ApiModelProperty(value = "uid")
    @NotNull(message = "uid not null")
    private String uid;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "操作开始时间")
    private String from;

    @ApiModelProperty(value = "操作结束时间")
    private String to;

    @ApiModelProperty(value = "页码")
    private Integer pageNum;

    @ApiModelProperty(value = "页面大小")
    private Integer pageSize;

    @ApiModelProperty(value = "发送类型 S代表坐席，C代表客户")
    private String role;
}
