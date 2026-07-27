package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QSmsRecord;
import com.alibaba.fastjson.annotation.JSONField;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * SmsReplyRecordRequest
 *  @author qiumingli
 */
@Data
public class SmsReplyRecordRequest {


    @ApiModelProperty("客户号")
    @NotEmpty(message = "客户号不能为空")
    private String caseNumber;

    @ApiModelProperty(value = "发送时间--开始时间")
    private String timeStart;

    @ApiModelProperty(value = "发送时间--结束时间")
    private String timeEnd;

    @ApiModelProperty(value = "用户id集合")
    @NotNull(message = "用户id不能为空")
    private List<Long> ids;

    @ApiModelProperty("当前页，从1开始")
    @NotNull(message = "当前页不能为空")
    private Integer page;

    @ApiModelProperty("每页大小")
    @NotNull(message = "每页大小不能为空")
    private Integer size;

}
