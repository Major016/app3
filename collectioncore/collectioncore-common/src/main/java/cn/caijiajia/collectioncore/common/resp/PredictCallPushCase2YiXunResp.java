package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallPushCase2YiXunResp {

    /**
     * 0表示成功，1表示失败，2表示上传的文件为空
     */
    private String result;

    /**
     * 请求返回的秒速
     */
    private String message;
}
