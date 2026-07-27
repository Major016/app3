package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI决策短信动作参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsActionParams {


    /**
     * 规则码
     */
    private String  ruleCode;


    /**
     * 发送目标
     */
    private ActionTarget target;

    /**
     * 短信模板ID
     */
    @JSONField(name = "template_id")
    private String templateId;
}
