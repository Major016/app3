package cn.caijiajia.collection.common.resp.tencent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AudioFinishedNotifyResp {
    private String code;

    private String msg;

    private String bizSeqNo;

    private Result result;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Result {
        private String msg;

        private Boolean isSuccess;
    }
}
