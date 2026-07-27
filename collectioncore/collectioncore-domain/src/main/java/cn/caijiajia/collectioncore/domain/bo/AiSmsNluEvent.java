package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交互式短信，NLU事件实体
 * @author liuxiang2640
 * @date 2024/8/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiSmsNluEvent {

    private String uid;
    //短信流水号，英文逗号隔开
    private String smsSerials;
    //短信内容，英文逗号隔开
    private String smsContents;
    //nlu结果（扩展问或标准问）
    private String nluResult;
    //nlu标准问
    private String standardQuestion;

}
