package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallBackReq {

    /**
     * id
     */
    String id;

    /**
     * 状态
     */
    String status;

    /**
     * 备注
     */
    String result;


}
