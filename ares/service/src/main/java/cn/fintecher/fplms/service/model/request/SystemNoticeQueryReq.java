package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.PublishStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class SystemNoticeQueryReq {
    @ApiModelProperty(value = "广播代码")
    private Long id;

    @ApiModelProperty(value = "广播内容")
    private String noticeContent;

    @ApiModelProperty(value = "发布状态")
    @Enumerated(EnumType.STRING)
    private PublishStatus publishStatus;

    @ApiModelProperty(value = "操作起始时间")
    private Date beginTime;

    @ApiModelProperty(value = "操作结束时间")
    private Date endTime;
}
