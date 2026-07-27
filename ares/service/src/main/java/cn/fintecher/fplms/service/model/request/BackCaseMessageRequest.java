package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 标签请求参数
 * @Date: 4:51 下午 2020/11/21
 */

@Data
public class BackCaseMessageRequest {
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "锁定时间")
    private Date lockTime;

}
