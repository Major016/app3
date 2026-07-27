package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: gufeng
 * @Description: 停催案件查找request
 * @Date 2022/03/01
 */
@Data
public class CaseStopQueryRequest {

    @ApiModelProperty(value = "uid")
    @NotNull(message = "uid不能为空")
    private String uid;

    @ApiModelProperty(value = "停催类型")
    @NotNull(message = "停催类型不能为空")
    private String type;

    @ApiModelProperty(value = "电话号码")
    private String mobile;

}
