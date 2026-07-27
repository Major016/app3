package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QPlcWorkOrder;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class OrderTransferRequest {

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("bpmNo工单号")
    @NotNull(message = "工单号不能为空")
    private List<String> bpmNos;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("转派至对应工单类型的处理专员")
    private String transferByOrderType;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QPlcWorkOrder plcWorkOrder = QPlcWorkOrder.plcWorkOrder;
        // 用户名
        if (!CollectionUtils.isEmpty(bpmNos)) {
            builder.and(plcWorkOrder.bpmNo.in(bpmNos));
        }
        return builder;
    }


}
