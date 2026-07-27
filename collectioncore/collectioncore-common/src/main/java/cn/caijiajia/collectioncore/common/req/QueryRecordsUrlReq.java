package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-03-02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryRecordsUrlReq {
    List<String> callIds;
}
