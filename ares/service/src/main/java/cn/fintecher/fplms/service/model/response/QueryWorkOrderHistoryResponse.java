package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.bo.QueryWorkOrderHistoryBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryWorkOrderHistoryResponse {

    List<QueryWorkOrderHistoryBo> data;

}
