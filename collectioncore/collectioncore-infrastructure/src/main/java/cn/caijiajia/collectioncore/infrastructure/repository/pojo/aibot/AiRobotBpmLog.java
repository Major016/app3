package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * BPM审批流水号 POJO - 对应 ai_robot_bpm_log 表
 * <p>
 * 记录AI机器人版本BPM审批流水，状态流转：3-审批中 → 4-审批失败 / 5-审批成功。
 * bpm_process_no 用于和BPM系统交互，回调时根据工单号更新状态。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name = "ai_robot_bpm_log")
public class AiRobotBpmLog {

    /**
     * 主键
     */
    @Id
    private Long id;

    /**
     * 机器人唯一ID
     */
    private String aiRobotId;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 状态：3-审批中 | 4-审批失败 | 5-审批成功
     * @see cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotBpmStatus
     */
    private Integer status;

    /**
     * BPM工单号
     */
    private String bpmProcessNo;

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
