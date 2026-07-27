package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/20 11:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallSendGetwayRequest {

    /*
     *请求流水号
     */
    private String bizSerial;

    /*
     *渠道模板号
     */
    private String templateCode;

    /*
     *被叫手机号
     */
    private String mobile;

    /*
     *用户id
     */
    private String uid;

    /*
     *用户姓名
     */
    private String name;

    /*
     *外呼属性
     */
    private Map properties;

    /*
     *渠道账户
     */
    private String channelAccount;

    /*
     *客户号
     */
    private String caseNumber;

    /*
     *联系人ID
     */
    private Long contId;
    /*
     *外呼对象
     */
    private String outbondTarget;
    /*
     *线路前缀
     */
    private String phoneCircuitPrefix;
    /*
     *主叫号码
     */
    private String callingNumber;

    /*
     *AI音色key
     */
    private String audioKey;
    /*
     *AI音量
     */
    private Integer audioVolume;
    /*
     *AI语速
     */
    private Integer audioSpeed;
    /*
     *tts渠道
     */
    private String ttsChannel;

    /*
     *tts渠道附带参数
     */
    private Map<String, Object> ttsChannelProperties;

}
