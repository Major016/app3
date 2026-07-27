package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


/**
 * 电销ai外呼接入机器人平台相关配置项
 * @author liuxiang2640
 * @date 2024/9/5
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallConfig {

    //=======电销AI外呼====与通知中心接口交互相关配置开始======
    /**
     * 通知中心手机号加解密aes key
     */
    private String phoneAesKey;
    /**
     * 通知中心报文加解密aes key
     */
    private String jsonDataAesKey;

    /**
     * 话务结果回调通知中心接口地址
     */
    private String callbackMessageCoreUrl;

    /**
     * 查询模板列表分页的数量
     */
    private Integer dxPageSize=100;

    //=======电销AI外呼====与通知中心接口交互相关配置结束======


    //===========与供应商捷通接口交互相关配置开始======

    /**
     * 捷通不同租户之间加密相关信息
     * {
     *     "DX": {
     *         "appKey": "xxx",
     *         "appSecret": ""
     *     },
     *     "DH": {
     *         "appKey": "xxx",
     *         "appSecret": ""
     *     }
     * }
     */
    private Map<String,Map<String,String>> appKeyAndSecret;

    /**
     * 与捷通约定的手机号加密秘钥
     */
    private String aesPwd;

    /**
     * 捷通单条任务上传接口地址
     */
    private String outboundCallSendPushUrl;
    /**
     * 捷通单条任务上传接口接口响应超时readTimeOut时间设置
     */
    private Integer outboundCallReadTimeOut;
    /**
     * 捷通单条任务话务结果查询接口地址
     */
    private String aiCallResultQueryUrl;
    /**
     * 捷通单条任务话务结果查询接口响应超时readTimeOut时间设置
     */
    private Integer aiCallResultQueryReadTimeOut;
    /**
     * 捷通单条任务外呼任务取消接口地址
     */
    private String aiCallTaskCancelUrl;
    /**
     * 捷通单条任务外呼任务取消接口接口响应超时readTimeOut时间设置
     */
    private Integer aiCallTaskCancelReadTimeOut;



//===========与供应商捷通接口交互相关配置结束======


    /**
     * 话务结果回调超时监听延时时间配置
     * {
     *     "DX":60000*30
     * }
     */
    private Map<String,Long> delayMillis;


}
