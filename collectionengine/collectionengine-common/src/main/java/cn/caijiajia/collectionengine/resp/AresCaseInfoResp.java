package cn.caijiajia.collectionengine.resp;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AresCaseInfoResp {

    /**
     * 分案规则码
     */
    private String ruleCode;

    /**
     * 短信模版
     */
    private String smsTemplate;

}
