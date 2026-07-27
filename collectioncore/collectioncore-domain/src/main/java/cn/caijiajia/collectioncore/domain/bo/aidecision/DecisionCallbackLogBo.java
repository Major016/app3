package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.util.Date;

/**
 * 模型决策异步回调流水领域对象
 * <p>
 * 封装回调流水的核心业务属性，供 Repository 和 Service 层使用，
 * 与基础设施层的 POJO 解耦。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Data
public class DecisionCallbackLogBo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 案件号
     */
    private String caseId;

    /**
     * 模型实时响应唯一流水号（与 decision_api_log.action_serial 对应）
     */
    private String actionSerial;

    /**
     * 响应体 JSON（含 actions[]、next_action 等信号）
     */
    private String responseJson;

    /**
     * 异步消息响应码
     */
    private Integer respCode;

    /**
     * 异步响应信息
     */
    private String respMsg;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
