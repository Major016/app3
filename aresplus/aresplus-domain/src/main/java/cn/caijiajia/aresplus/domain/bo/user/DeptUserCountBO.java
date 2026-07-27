package cn.caijiajia.aresplus.domain.bo.user;

import lombok.Data;

import java.io.Serializable;

/**
 * 机构下人数统计
 *
 * @author shijianpeng
 */
@Data
public class DeptUserCountBO implements Serializable {
    private static final long serialVersionUID = -739150193353370925L;
    /**
     * 机构Id
     */
    private Long deptId;
    /**
     * 人数
     */
    private Integer num;
}
