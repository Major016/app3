package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * DxAiCallController
 * @author liuxiang2640
 * @date 2024/09/05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DxAiCallTaskParamPushRequest", description = "通知中心电销AI外呼任务参数推送请求实体")
public class DxAiCallTaskParamPushRequest {
    /**
     * 服务商账号密码
     */
    private String appKey;
    /**
     * 服务商账号
     */
    private String apiCode;
    /**
     * 业务json数据先URL编码，再Aes加密后的秘文（秘钥为明文appKey = 供应商账号密码）
     *
     * 加解密参考接口文档： 数据加解密-方案2
     */
    @NotBlank(message = "jsonData不能为空")
    private String jsonData;
    /**
     * 服务商账号密码
     */
    private String checkCode;


    /**
     * 业务json数据
     */
    @NoArgsConstructor
    @Data
    public static class JsonData {
        /**
         * orderId
         */
        private String orderId;
        /**
         * uid
         */
        private String uid;
        /**
         * mobile
         */
        private String mobile;
        /**
         * templateCode
         */
        private String templateCode;
        /**
         * bizType
         */
        private String bizType;
        /**
         * 标签属性
         */
        private Map<String, Map<String,String>> labelProperty;
        /**
         * 扩展字段
         */
        private Map<String,String> dataItem;
    }

}
