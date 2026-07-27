package cn.caijiajia.textengine.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * CollectionCallService模型服务相关配置
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollectionCallServiceConfig {


    /**
     * robotModelMap
     */
    private Map<String, CollectionCallServiceUrl> robotModelMap = Map.of("1522b8f0-fa17-dd06-72f9-652d49a0d5ac",new CollectionCallServiceUrl());


    /**
     * CollectionCallServiceUrl
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CollectionCallServiceUrl{
        /**
         * 意图识别接口
         */
        private String intentRecognizeUrl = "http://collectioncallservice.apps01.ali-bj-sit03.shuheo.net/collectioncallservice/v1/intent/recognize";


        /**
         * 对话生成接口
         */
        private String generateDialogueUtl = "http://collectioncallservice.apps01.ali-bj-sit03.shuheo.net/collectioncallservice/v1/dialogue/generate";


        /**
         * 开场白生成接口
         */
        private String generateGreeting = "http://collectioncallservice.apps01.ali-bj-sit03.shuheo.net/collectioncallservice/v1/greeting/generate";
    }


}
