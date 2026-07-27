package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 绩效详单发送
 * @author qiumingli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportSendReq implements Serializable {
    private static final long serialVersionUID = -997600836188337032L;
    @ApiModelProperty(value = "详单Id", required = true)
    @NotNull(message = "任务Id不能为空")
    private Long reportId;
    @ApiModelProperty(value = "邮箱", required = true)
    @NotNull(message = "邮箱不能为空")
    private List<String> emails;
}
