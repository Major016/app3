package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: xuanchenxiang
 * @Date: 2018-09-04 10:45
 * @Description:
 */
@Data
public class ManualDeductResponse {

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("异常信息")
    private String errorMsg;

    public static ManualDeductResponse SUCCESS() {
        ManualDeductResponse response = new ManualDeductResponse();
        response.setStatus("200");
        return response;
    }

    public static ManualDeductResponse ERROR(String msg) {
        ManualDeductResponse response = new ManualDeductResponse();
        response.setStatus("500");
        response.setErrorMsg(msg);
        return response;
    }
}
