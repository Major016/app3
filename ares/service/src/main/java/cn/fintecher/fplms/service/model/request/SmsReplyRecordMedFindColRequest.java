package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * SmsReplyRecordRequest
 *  @author qiumingli
 */
@Data
public class SmsReplyRecordMedFindColRequest {


    @ApiModelProperty("客户号")
    @NotEmpty(message = "客户号不能为空")
    private String caseNumber;

    @ApiModelProperty(value = "发送时间--开始时间")
    private String timeStart;

    @ApiModelProperty(value = "发送时间--结束时间")
    private String timeEnd;

    @ApiModelProperty(value = "电话号码集合")
    private List<String> phones;

    @ApiModelProperty("当前页，从1开始")
    @NotNull(message = "当前页不能为空")
    private Integer page;

    @ApiModelProperty("每页大小")
    @NotNull(message = "每页大小不能为空")
    private Integer size;

}
