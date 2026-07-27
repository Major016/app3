package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 批量调整返回对象
 * @Date: 5:53 下午 2020/11/25
 */

@Data
public class BatchAdjustResponse {
    @ApiModelProperty(value = "是否成功")
    private CommonFlag isSuccess;

    @ApiModelProperty(value = "文件url")
    private String url;

    @ApiModelProperty("上传分配-错误信息")
    private List<String> errorMsg;
}
