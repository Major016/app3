package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.PublishStatus;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
public class SystemNoticeResponse {
    @ApiModelProperty("广播Id")
    private Long id;

    @ApiModelProperty("广播内容")
    private String noticeContent;

    @ApiModelProperty("发布状态")
    @Enumerated(EnumType.STRING)
    private PublishStatus publishStatus;

    @ApiModelProperty("消息失效时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date noticeDueTime;

    @ApiModelProperty("创建人姓名")
    private String createdRealName;

    @ApiModelProperty("更新人姓名")
    private String updateRealName;

    @ApiModelProperty("创建人Id")
    private Long createdId;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
