package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/11 9:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CancelRequest {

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
