package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 客户信息返回对象
 * @Date: 10:52 上午 2020/11/24
 */

@Data
public class PersonalInfo {
    @ApiModelProperty(value = "客户号")
    private String personalAccount;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "队列名称")
    private String queueName;

    @ApiModelProperty(value = "经办代号")
    private String agentCode;
}
