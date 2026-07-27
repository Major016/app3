package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallSendFileResp {
    private boolean status;
    private String result;

    public static PredictCallSendFileResp res(boolean status, String result){
        PredictCallSendFileResp resp = new PredictCallSendFileResp();
        resp.setStatus(status);
        resp.setResult(result);
        return resp;
    }

}
