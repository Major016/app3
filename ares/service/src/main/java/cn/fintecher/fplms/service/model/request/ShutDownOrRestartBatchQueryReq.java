package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/11 11:31
 */
@Data
public class ShutDownOrRestartBatchQueryReq {

    @ApiModelProperty("审批申请号集合")
    @NotNull(message = "{applyNos.is.required}")
    List<String> applyNos;
}
