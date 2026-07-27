package cn.caijiajia.collection.common.resp.zixintong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ImportCaseResp {

    private boolean isSuccess;

    private String msg;

    private String code;

    private DataResp data;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class DataResp {

        private String token;

        private String batchId;
    }
}
