package cn.caijiajia.collectioncore.common.resp;

import lombok.Data;

import java.util.List;

@Data
public class CaseStopFeignResponse {
    private int code;
    private String message;
    private List<CaseStopDetailFeignData> data;

    public CaseStopFeignResponse(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Data
    public static class CaseStopDetailFeignData {
        private String caseNumber;
        private Long contId;
        private String contValue;
        private Long stopCollectionId;
        private String bizNo;
    }

}
