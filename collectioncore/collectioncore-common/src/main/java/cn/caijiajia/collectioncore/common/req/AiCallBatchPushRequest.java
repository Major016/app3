package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallBatchPushRequest {

    private List<AiCallSendGetwayRequest> callList;

}
