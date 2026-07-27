package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallTaskPushResp {

    /*
     *状态码
     */
    private String code;

    /*
     *响应信息
     */
    private String message;

    /*
     *响应信息
     */
    private List<FailData> data;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FailData{

        private String bizSerial;

        private String failureReason;
    }
}
