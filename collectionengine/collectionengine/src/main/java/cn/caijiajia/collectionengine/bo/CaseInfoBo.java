package cn.caijiajia.collectionengine.bo;

import cn.caijiajia.collectionengine.enums.ModelScoreTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseInfoBo {

    /**
     * 客户信息表id
     */
    private Long customerId;


    /**
     * 用户id
     */
    private String uid;

    /**
     * 案件号，唯一健，格式:batchNo_customerNo
     */
    private String caseId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 输入项
     */
    private Map<String, Object> facts;

    /**
     * 输出
     */
    private Map<String, Object> outs;

    /**
     * jobType
     */
    private String jobType;

    /**
     * bizKey
     */
    private String bizKey;

    /**
     * taskId
     */
    private String taskId;

    /**
     * 模型分类型
     */
    private ModelScoreTypeEnum modelScoreType;
}
