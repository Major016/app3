package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author andone1024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallTaskPushConfigBo {



    private String appKey;

    private String appSecret;

    /**
     *本地化二期供应商批量上传地址
     */
    private String pushUrl;
    /**
     * 本地化二期批量上传接口readTimeOut时间设置
     */
    private Integer pushInterFaceReadTimeOut;


    /**
     *本地化三期供应商批量上传地址
     */
    private String agentAiTaskPushUrl;
    /**
     * 本地化三期批量上传接口readTimeOut时间设置
     */
    private Integer readTimeOutOfAgentAiTaskPush;




    /**
     * 单次推送最大条数
     */
    private Integer pushLimitCount;

    /**
     * 批量推送任务中手机号加密秘钥
     */
    private String aesPwd;



}
