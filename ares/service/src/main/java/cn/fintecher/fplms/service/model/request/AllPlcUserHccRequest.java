package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 呼叫中心用户账号分配
 *
 * @ClassName AllPlcUserHccRequest
 * @Author liuyafei
 * @Date 2025/6/30 14:41
 * @Version 1.0
 */
@Data
public class AllPlcUserHccRequest {
    @ApiModelProperty(value = "工号集")
    @NotBlank(message = "请输入需要分配的员工工号")
    private String employeeNums;

}
