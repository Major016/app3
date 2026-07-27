package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/20 20:06
 * @Description:
 */
@Data
public class ErrorMsgRequest {

    @ApiModelProperty("上传分配-错误信息")
    private List<String> errorMsg;
}
