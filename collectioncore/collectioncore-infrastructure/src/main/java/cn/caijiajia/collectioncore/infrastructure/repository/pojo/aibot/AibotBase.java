package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 机器人基础表
 * Description: 机器人基础表
 * Copyright: 数禾科技 Copyright(c) 2025-04-17
 *
 * @author firekylin
 */
@Table(name = "aibot_base")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AibotBase {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 机器人id
     */
    private String aibotId;
    /**
     * 机器人执行引擎
     */
    private String engine;
    /**
     * 类型，TEXT：文本，VOICE：语音
     */
    private String type;
    /**
     * 机器人租户
     */
    private String tenant;
    /**
     * 流程id
     */
    private String flowId;
    /**
     * 删除标识，0:未删除|1:已删除
     */
    private Integer deletedFlag;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 删除时间
     */
    private Date deletedAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 删除者
     */
    private String deletedBy;
}
