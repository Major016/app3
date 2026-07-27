package cn.caijiajia.aibotengine.pojo.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.util.Date;

/**
 * Title: 实体核心词
 * Description: 实体核心词
 * Copyright: 数禾科技 Copyright(c) 2025-04-28
 *
 * @author firekylin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CoreWord {
    /**
     * 主键id
     */
    @Id
    private String id;
    /**
     * 核心词
     */
    private String word;
    /**
     * 同义词
     */
    private String synWords;
    /**
     * 实体id
     */
    private String modelId;
    /**
     * 删除标识  0-未删除  1-已删除
     */
    private Integer isDel;
    /**
     * 租户
     */
    private String tenantId;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 创建人
     */
    private String createUser;
    /**
     * 更新人
     */
    private String updateUser;
}
