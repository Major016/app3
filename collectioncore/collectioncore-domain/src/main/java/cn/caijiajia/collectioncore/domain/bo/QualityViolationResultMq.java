package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 质检单MQ消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityViolationResultMq {

    /**
     * 质检单流水号
     */
    private String inspectionOrderNo;

    /**
     * 业务场景
     */
    private String businessScene;

    /**
     * 是否违规（true: 违规, false: 不违规）
     */
    private boolean violation;

    /**
     * 责任人用户名
     */
    private String responsiblePerson;

    /**
     * 质检项code
     */
    private String qualityItemCode;

    /**
     * 创建时间（格式：yyyy-MM-dd hh24:mm:ss）
     */
    private String createTime;

    /**
     * 最终违规项列表（仅在违规时存在）
     */
    private List<ViolationItem> violationItems;

    /**
     * 自定义字段（key-value形式）
     */
    private Map<String, Object> customFields;

    /**
     * 违规项集合
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ViolationItem {

        /**
         * 违规项code
         */
        private String violationCode;

        /**
         * 违规项名称
         */
        private String violationName;

        /**
         * 违规项等级code（1-6，数字越小等级越高）
         */
        private int violationLevelCode;


    }
}
