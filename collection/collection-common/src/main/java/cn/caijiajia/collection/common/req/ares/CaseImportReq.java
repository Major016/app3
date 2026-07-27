package cn.caijiajia.collection.common.req.ares;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class CaseImportReq {
    private String bizNo;
    private String caseNumber;
    private String scene = "AI";
    private JSONObject sceneInfo;
    private String uid;
    private String timeStamp;
}
