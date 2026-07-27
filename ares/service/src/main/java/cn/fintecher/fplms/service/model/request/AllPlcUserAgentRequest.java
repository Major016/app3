package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/22 11:38
 * @Desc
 */
@Data
public class AllPlcUserAgentRequest {
    @ApiModelProperty(value = "工号集")
    @NotBlank(message = "请输入需要分配的员工工号")
    private String employeeNums;

}
