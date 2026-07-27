package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * 短信查询
 */
@Data
@Component
public class SmsQueryRecordRequest {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("手机号")
    private String mobile;
    @ApiModelProperty("操作开始时间")
    private String from;
    @ApiModelProperty("操作结束时间")
    private String to;
    @ApiModelProperty("页码")
    private Integer pageNum;
    @ApiModelProperty("页面大小")
    private Integer pageSize;
    @ApiModelProperty("发送类型 S代表坐席，C代表客户")
    private String role;
}
