package cn.caijiajia.textengine.common.resp.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * openAi错误信息返回
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OpenAiErrorResp {

    /**
     * 错误信息
     */
    private OpenAiError error;


    /**
     * openAi错误信息
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OpenAiError {

        /**
         * 错误描述
         */
        private String message;

        /**
         * 错误类型（官方枚举）
         */
        private String type;

        /**
         * 触发错误的参数（无则为null）
         */
        private String param;

        /**
         * 错误码（官方枚举）
         */
        private String code;

    }

}
