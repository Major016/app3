package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/20 17:43
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallQueryStatusRequest {

    /*
     *请求流水号
     */
    private String bizSerial;

    /*
     *渠道模板号
     */
    private String templateCode;

    /*
     *渠道账户
     */
    private String channelAccount;
}
