package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AI任务明细达标情况变更消息BO
 *
 * @author sukailiang
 * @date 2025/11/04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiTaskRecordStandardsChangeBo implements Serializable {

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
     * 是否达标：1.已达标、2.未达标
     */
    private Integer standardStatus;
}
