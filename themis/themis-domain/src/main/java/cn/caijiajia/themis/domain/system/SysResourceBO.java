package cn.caijiajia.themis.domain.system;

import lombok.Data;

import java.io.Serializable;

/**
 * SysResourceBO
 *
 * @author shijianpeng
 */
@Data
public class SysResourceBO implements Serializable {
    private static final long serialVersionUID = -8093249948432000631L;
    /**
     * ID
     */
    private Long id;
    /**
     * 图标
     */
    private String icon;
    /**
     * 资源名称
     */
    private String name;
    /**
     * 地址
     */
    private String url;
    /**
     * 父节点
     */
    private Long parent;
    /**
     * 排序
     */
    private Integer resoSort;
    /**
     * 类型
     */
    private String type;
}
