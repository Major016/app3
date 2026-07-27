package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI决策动作目标对象
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionTarget {

    /**
     * 联系人ID
     */
    @JSONField(name = "contact_id")
    private String contactId;

    /**
     * 联系人姓名
     */
    private String name;

    /**
     * 联系人关系
     */
    private String relation;
}
