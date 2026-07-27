package cn.caijiajia.textengine.acl.resp.collectioncallservice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意图识别接口响应数据
 *
 * @author yaosongbing
 **/
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class IntentRecognizeResp {

    /**
     * 识别的具体意图（如：承诺还款、拒绝还款、询问详情等）
     */
    private String intent;


    /**
     * 模型执行标识：目前是意图识别模型参数
     * 0: 未调用模型,执行正则匹配
     * 1: 调用模型
     * 2: 未调用模型,未匹配正则
     */
    private String execModel;
}
