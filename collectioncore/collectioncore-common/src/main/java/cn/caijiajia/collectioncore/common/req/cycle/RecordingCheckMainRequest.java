package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "RecordingCheckMainRequest", description = "上传录音质检请求主体")
public class RecordingCheckMainRequest {

    @NotNull
    @ApiModelProperty("请求list")
    private List<RecordingCheckRequest> data;
}
