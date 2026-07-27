package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.util.Date;

/**
 * AI策略引擎案件表 BO
 * <p>
 * 案件主表业务对象，大脑调度入口。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Data
public class BizCaseBo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 案件号（DataPhin customer_no，全局唯一）
     */
    private String caseId;

    /**
     * 用户唯一 ID（DataPhin uid）
     */
    private String uid;

    /**
     * 批次号（来自 DataPhin，格式：yyyyMMdd001）
     */
    private String batchNo;

    /**
     * 业务类型：DH-贷后，DX-电销
     */
    private String bizType;

    /**
     * 当日调度初始化状态
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus
     */
    private String initStatus;

    /**
     * 业务上下文扩展字段（DataPhin 案件表全量字段 JSON）
     */
    private String bizContextJson;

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
