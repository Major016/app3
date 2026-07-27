package cn.caijiajia.aresjob.feign.idaas.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * DeptInfo
 *
 * @author shijianpeng
 */
@Data
public class DeptInfo implements Serializable {
    private static final long serialVersionUID = -2330760020330345571L;
    /**
     * 机构Id
     */
    private String orgId;
    /**
     * 机构名称
     */
    private String orgName;
    /**
     * 层级
     */
    private String pathId;
}
