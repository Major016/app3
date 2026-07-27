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
 * @author admin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "SmsRecordResp", description = "短信流水")
public class SmsRecordResp {

    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("手机号")
    private String mobile;
    @ApiModelProperty("坐席id")
    private String staffId;
    @ApiModelProperty("短信内容")
    private String content;
    @ApiModelProperty("角色")
    private String role;
    @ApiModelProperty("发送时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
}
