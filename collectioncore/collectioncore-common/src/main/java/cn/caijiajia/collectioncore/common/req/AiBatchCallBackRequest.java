package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiBatchCallBackRequest {

    @NotEmpty
    @ApiModelProperty("批量外呼任务话务结果")
    @Valid
    private List<AiBatchCallTaskDetail> callDetails;


}
