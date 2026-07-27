package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI决策动作联系人信息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionContactInfo {

    /**
     * uid
     */
    private String uid;


    /**
     * 本人姓名，兼容旧字段
     */
    private String name;


    /**
     * 三方联系人姓名
     */
    private String contactName;


    /**
     * 联系人关系
     */
    private String relation;

    /**
     * 联系电话
     */
    private String mobile;
}
