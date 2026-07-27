package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.PublishStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class SystemNoticeRequest {
    @ApiModelProperty(value = "广播Id")
    private Long id;

    @ApiModelProperty(value = "到期日期")
    @NotNull(message = "请填写到期日期")
    private Date noticeDueTime;

    @ApiModelProperty(value = "内容")
    @NotBlank(message = "请填广播内容")
    private String noticeContent;

    @ApiModelProperty("发布状态")
    @Enumerated(EnumType.STRING)
    private PublishStatus publishStatus;
}
