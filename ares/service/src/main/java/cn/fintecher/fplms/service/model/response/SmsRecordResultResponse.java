package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class SmsRecordResultResponse {
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("坐席id")
    private String staffId;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("短信内容")
    private String content;

    @ApiModelProperty("说话角色 s代表坐席，c代表客户")
    private String role;

    @ApiModelProperty("联系人姓名")
    private String contactName;

    @ApiModelProperty("社会关系")
    private String socialRelation;

    @ApiModelProperty("当前客服")
    private String keFu;

    @ApiModelProperty("发送时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

}
