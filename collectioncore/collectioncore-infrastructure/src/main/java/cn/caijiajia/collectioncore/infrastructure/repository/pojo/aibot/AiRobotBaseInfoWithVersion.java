package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 机器人及版本信息响应对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiRobotBaseInfoWithVersion {

    // 基础信息
    private Long id;
    private String aiRobotId;
    private String tenant;
    private String icon;
    private String name;
    private String businessType;
    private String channels;
    private Integer scene;
    private Integer status;
    private String creatorName;
    private Date createdAt;
    private Date updatedAt;
    private String updatedBy;
    private String updatedByName;
    private String createdBy;

    /**
     * 新老数据Flag  0-老版本数据，1-新版本数据
     */
    private Integer dataFlag;

    // 生效版本信息
    private Long effectiveVersionId;
    private String effectiveTimbreKey;
    private String effectiveTimbreProvider;
    private Integer effectiveVersionNumber;
    private Integer effectiveVersionStatus;
    private String effectiveVersionDescription;

    // 最新版本信息
    private Long latestVersionId;
    private String latestTimbreKey;
    private String latestTimbreProvider;
    private Integer latestVersionNumber;
    private Integer latestVersionStatus;
    private String latestVersionDescription;
}