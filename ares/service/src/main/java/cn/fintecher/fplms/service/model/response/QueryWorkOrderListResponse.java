package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.bo.WorkOrderQueryWorkOrderBo;
import lombok.Data;

import java.util.List;

@Data
public class QueryWorkOrderListResponse {

    private List<WorkOrderQueryWorkOrderBo> date;

    private long total;
}
