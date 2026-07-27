package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

/**
 * @author wdy
 * @date 2022-03-02
 */
@Data
public class QueryRecordsUrlReq {

    List<String> callIds;
}
