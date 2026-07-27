package cn.caijiajia.aibotengine.pojo.po;

import lombok.*;

import javax.persistence.Id;
import java.util.Date;

/**
 * Title: 文本机器人策略版本表
 * Description: 文本机器人策略版本表(管理每个ACD策略的多个版本)
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TextRobotStrategyVersion {
    /**
     * 主键ID(版本ID)
     */
    @Id
    private Long id;

    /**
     * 业务主键:版本编码(全局唯一,格式:VERSION_yyyyMMddHHmmss_随机6位)
     */
    private String versionCode;

    /**
     * 策略业务主键(关联text_robot_acd_strategy表的strategy_code)
     */
    private String strategyCode;

    /**
     * 版本号(从1开始递增)
     */
    private Integer versionNo;

    /**
     * 状态:ONLINE-已上线,OFFLINE-已下线
     */
    private String status;

    /**
     * 话术列表(JSON数组格式)
     */
    private String scripts;

    /**
     * 创建人工号
     */
    private String createdBy;

    /**
     * 创建人姓名
     */
    private String createdByName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新人工号
     */
    private String updatedBy;

    /**
     * 更新人姓名
     */
    private String updatedByName;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 删除标记:0-未删除,1-已删除
     */
    private Integer deleted;
}
