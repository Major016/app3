package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * AI策略引擎案件表 POJO - 对应 biz_case 表
 * <p>
 * 案件主表，大脑调度入口。每日凌晨从 DataPhin OSS 导入案件数据，
 * 拉取大脑 Schedule 后更新 init_status 为 INITIALIZED。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Getter
@Setter
@Builder
@Table(name = "biz_case")
@NoArgsConstructor
@AllArgsConstructor
public class BizCase {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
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
     * 当日调度初始化状态：PENDING_INIT-待初始化，INITIALIZED-已完成初始化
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
