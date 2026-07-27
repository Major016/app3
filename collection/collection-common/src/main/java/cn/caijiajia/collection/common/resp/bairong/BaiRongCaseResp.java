package cn.caijiajia.collection.common.resp.bairong;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * BaiRongCaseResp
 *
 * @Description : 百融案件上传和更新响应参数
 * @Author : XianFu Zhao
 * @Date : 2021/6/24 11:47 上午
 * @Version : 1.0.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongCaseResp {

    /**
     * 响应码
     */
    private String code;

    /**
     * 响应码说明
     */
    private String message;

    /**
     * 返回结果
     */
    private JSONObject data;

//    @AllArgsConstructor
//    @NoArgsConstructor
//    @Data
//    @Builder
//    public static class ResultData {
//
//        /**
//         * 上传任务编号(百融生成返回),编号是唯一的
//         */
//        private String uploadTaskNumber;
//    }

}
