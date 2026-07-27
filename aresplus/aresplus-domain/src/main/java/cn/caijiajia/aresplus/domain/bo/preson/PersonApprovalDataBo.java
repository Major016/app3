package cn.caijiajia.aresplus.domain.bo.preson;

import lombok.Data;

import java.io.Serializable;

/**
 * PersonApprovalDataBo
 *
 * @author shijianpeng
 */
@Data
public class PersonApprovalDataBo implements Serializable {
    private static final long serialVersionUID = 1700112004756209972L;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 客户Uid
     */
    private String uid;
    /**
     * 联系人姓名
     */
    private String contName;
    /**
     * 号码关系
     */
    private String contactRelation;
    /**
     * 社会关系
     */
    private String socialRelation;
    /**
     * 电话类型
     */
    private String phoneType;
    /**
     * 电话号码
     */
    private String contValue;
    /**
     * 号码来源
     */
    private String source;
}
