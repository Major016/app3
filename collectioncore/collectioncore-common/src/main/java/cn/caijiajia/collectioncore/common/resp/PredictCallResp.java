package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallResp {
    private boolean success;
    private int code;
    private String msg;

    public static PredictCallResp success(){
        PredictCallResp resp = new PredictCallResp();
        resp.setCode(200);
        resp.setMsg("成功");
        resp.setSuccess(true);
        return resp;
    }

    public static PredictCallResp error(int code, String msg){
        PredictCallResp resp = new PredictCallResp();
        resp.setCode(code);
        resp.setMsg(msg);
        resp.setSuccess(false);
        return resp;
    }
}
