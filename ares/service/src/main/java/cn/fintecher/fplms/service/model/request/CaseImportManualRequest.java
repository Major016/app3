package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.service.caseimport.enums.CaseImportSceneEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CaseImportManualRequest {
    @NotBlank(message = "bizNo不能为空")
    private String bizNo;

    private String caseNumber;
    /**
     * 场景
     * @see CaseImportSceneEnum
     */
    @NotBlank(message = "场景枚举不能为空")
    private String scene;
    /**
     * {"aiSupplierCode":"kunli_94)"}
     */
    private JSONObject sceneInfo;
    private String uid;
    private String timeStamp;
    //智催平台bizSerial
    private String bizSerial;
}
