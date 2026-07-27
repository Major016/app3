package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: AI机器人基础配置表
 * Description: 存储AI机器人的基础配置信息，包括名称、场景、状态等
 * Copyright: 数禾科技 Copyright(c) 2025-10-21
 *
 * @author system
 */
@Table(name = "ai_robot_base_info")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AiRobotBaseInfo {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 机器人唯一ID
     */
    @Column(name = "ai_robot_id")
    @ApiModelProperty("ai_robot_id")
    private String aiRobotId;
    /**
     * 租户标识
     */
    private String tenant;
    /**
     * 头像图标URL
     */
    private String icon;
    /**
     * 机器人名称
     */
    private String name;
    /**
     * 业务场景类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channels;
    /**
     * 功能场景，1:提示场景|2:外呼场景|3:客服场景
     */
    private Integer scene;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 创建人姓名
     */
    private String creatorName;
    /**
     * 逻辑删除标识，0:未删除|1:已删除
     */
    private Integer isDeleted;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;


    /**
     *  新老数据Flag  0-老版本数据，1-新版本数据
     */
    private Integer dataFlag;

}