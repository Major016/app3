package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataRecoveryResponse {
    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("异常信息")
    private String errorMsg;

    public static DataRecoveryResponse SUCCESS() {
        DataRecoveryResponse response = new DataRecoveryResponse();
        response.setStatus("200");
        return response;
    }

    public static DataRecoveryResponse ERROR(String msg) {
        DataRecoveryResponse response = new DataRecoveryResponse();
        response.setStatus("500");
        response.setErrorMsg(msg);
        return response;
    }
}
