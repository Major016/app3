package cn.fintecher.fplms.service.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 观远
 *
 * @author shijianpeng
 */
@Data
public class GuanYuanConfigDTO implements Serializable {
    private static final long serialVersionUID = 3699386099690127078L;
    /**
     * url
     */
    private String url;
    /**
     * 密钥
     */
    private String privateKey;
    /**
     * 观远报表PageId：{角色}:{pageId};{角色}:{pageId}
     */
    private String pageIds;
    /**
     * 用户
     */
    private String user;
    /**
     * 密码
     */
    private String password;
    /**
     * 姓名：{角色}:{pageId}:{筛选项id};{角色}:{pageId}:{筛选项id};
     */
    private String realName;
    /**
     * 职场：{角色}:{pageId}:{筛选项id};{角色}:{pageId}:{筛选项id};
     */
    private String jobMarket;
}
