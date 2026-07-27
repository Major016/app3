package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AI任务明细状态变更消息BO
 *
 * @author sukailiang
 * @date 2025/11/04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiTaskRecordStatusChangeBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务明细编号
     */
    private String taskRecordNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 任务明细状态：1.运行中、2.已完成、3.未完成
     */
    private Integer status;
}
