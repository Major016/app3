package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SystemNoticeWebScoketRes {
    private Long id;

    @ApiModelProperty("广播内容")
    private String noticeContent;
}
