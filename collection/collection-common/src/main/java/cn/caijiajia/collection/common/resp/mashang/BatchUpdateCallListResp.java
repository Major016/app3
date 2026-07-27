package cn.caijiajia.collection.common.resp.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BatchUpdateCallListResp {
    private String code;

    private String message;

    private List<BatchUpdateMetadataResp> data;


    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class BatchUpdateMetadataResp {

        private String audioRecordCode;

        private Integer status;

        private String msg;
    }
}
