package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictStopCallResp {
    private boolean success;
    private int code;
    private String msg;

    public static PredictStopCallResp success(){
        PredictStopCallResp resp = new PredictStopCallResp();
        resp.setCode(200);
        resp.setMsg("成功");
        resp.setSuccess(true);
        return resp;
    }

    public static PredictStopCallResp error(int code,String msg){
        PredictStopCallResp resp = new PredictStopCallResp();
        resp.setCode(code);
        resp.setMsg(msg);
        resp.setSuccess(false);
        return resp;
    }
}
