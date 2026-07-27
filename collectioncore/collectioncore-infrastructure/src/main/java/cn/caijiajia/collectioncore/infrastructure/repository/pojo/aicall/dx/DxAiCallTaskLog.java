package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 电销AI外呼任务接收流水表
 * Description: 电销AI外呼任务接收流水表
 * Copyright: 数禾科技 Copyright(c) 2024-09-04
 *
 * @author andone1024
 */
@Getter
@Setter
@Table(name = "dx_ai_call_task_log")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxAiCallTaskLog {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 批次号
     */
    private String batchCode;
    /**
     * 批次信息
     */
    private String batchInfo;
    /**
     * 经营计划编号对应通知中心模板号下拉列表接口配置
     */
    private String bizPlanCode;
    /**
     * 经营计划名称
     */
    private String bizPlanName;
    /**
     * 名单id
     */
    private String orderId;
    /**
     * uid信息
     */
    private String uid;
    /**
     * 客户姓或姓名
     */
    private String cusName;
    /**
     * 联系手机号
     */
    private String phone;
    /**
     * 案件变量
     */
    private String varData;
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
