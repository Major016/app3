package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 模型决策异步回调流水 POJO - 对应 decision_callback_log 表
 * <p>
 * 记录小脑异步回调的响应内容，action_serial 关联决策侧返回的唯一流水号，
 * 用于将 Kafka 异步结果与同步请求关联。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Getter
@Setter
@Builder
@Table(name = "decision_callback_log")
@NoArgsConstructor
@AllArgsConstructor
public class DecisionCallbackLog {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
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
