package cn.caijiajia.collectionengine.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchJobStatusResp {


    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 状态
     */
    private String status;
}
