package cn.caijiajia.collection.common.req.bairong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询通话记录/短信催记详情请求参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongQueryReq {

    /**
     * 账户标识，由数据方分配
     */
    private String apiCode;

    /**
     * tokenid标识，由登录接口生成
     */
    private String tokenid;

    /**
     * 请求数据
     */
    private String jsonData;
    /**
     * 请求数据
     */
    private Param param;

    /**
     * 校验码，MD5( jsonData+MD5(apiCode+tokenid))注：MD5为32位小写
     */
    private String checkCode;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Param {

        private Info info;

        /**
         *
         */
        private String method;
    }
//
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Info {

        /**
         * 案件编号
         */
        private String caseNum;

        /**
         * 通话编号
         */
        private String dialLogId;
        /**
         * 任务编号
         */
        private String uploadTaskNumber;

        public Info(String uploadTaskNumber) {
        }
    }

}
