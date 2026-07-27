package cn.caijiajia.textengine.acl.resp.collectioncallservice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开场白生成接口响应数据
 *
 * @author yaosongbing
 **/
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class GreetingGenerateResp {

    /**
     * 意图
     */
    private String intent;

    /**
     * 情绪
     */
    private String emotion;
    /**
     * 开场白内容
     */
    private String response;
}
