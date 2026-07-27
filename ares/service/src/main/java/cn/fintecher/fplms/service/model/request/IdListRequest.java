package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RecoveryType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 *  @author
 */
@Data
public class IdListRequest {

    @ApiModelProperty(value = "ID 集合")
    @NotEmpty(message = "{id.is.required}")
    private List<Long> ids;

    @ApiModelProperty(value = "案件部门回收类型")
    private RecoveryType recoveryType;
}
