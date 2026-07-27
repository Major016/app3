package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallReq {

    /**
     * 批次号
     */
    String batchNo;
    /**
     * id
     */
    String id;

}
