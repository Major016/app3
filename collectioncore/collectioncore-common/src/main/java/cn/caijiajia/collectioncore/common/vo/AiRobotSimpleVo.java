package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI机器人简单信息VO
 * 用于返回机器人的ID和名称
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRobotSimpleVo {
    /**
     * 机器人ID
     */
    private String aiRobotId;

    /**
     * 机器人名称
     */
    private String name;

    /**
     * 機器人版本
     */
    private Integer version;

    /**
     * 機器人版本主键id
     */
    private Long robotVersionId;

    /**
     * 权限
     */
    private Boolean canAccess;

    /**
     * 创建人
     */
    private String createdBy;
}