package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI机器人测试响应VO
 * 用于返回机器人的ID和名称
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRobotTestVo {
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
     * 权限
     */
    private Boolean canAccess;

    /**
     * 创建人
     */
    private String createdBy;
}