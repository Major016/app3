package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 减免月度数据上传响应
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReductionMonthDataResponse implements Serializable {
    private static final long serialVersionUID = 7044321529477309457L;
    @ApiModelProperty(value = "是否成功")
    private CommonFlag isSuccess;
    @ApiModelProperty("上传-错误信息")
    private List<String> errorMsg;
}
