package cn.caijiajia.collection.common.resp.bairong;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 上传数据结果查询接口响应参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongCaseQueryResp {

    /**
     * 响应码
     */
    private String code;

    /**
     * 响应码说明
     */
    private String message;

    private JSONObject data;

//    @AllArgsConstructor
//    @NoArgsConstructor
//    @Data
//    @Builder
//    public static class Result {
//
//        /**
//         * 错误信息
//         */
//        private String errorMessage;
//
//        /**
//         * 查询时任务的状态，状态码
//         * UPLOAD 上传完成
//         * RUNING 执行中
//         * OVER 完成
//         * FAIL 出错了
//         * ERROR 系统异常
//         */
//        private String result;
//    }
}

