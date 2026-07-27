package cn.caijiajia.aresjob.feign.idaas.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * StaffInfo
 *
 * @author atsjp
 */
@Data
public class StaffInfo implements Serializable {
    private static final long serialVersionUID = 2934876524010448212L;
    /**
     * 用户id
     */
    private String userId;
    /**
     * 用户名
     */
    private String username;
    /**
     * 姓名
     */
    private String commonName;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 工号
     */
    private String employeeNo;
    /**
     * 邮件
     */
    private String email;
    /**
     * 地址
     */
    private String place;
    /**
     * 在离职
     */
    private Integer active;
    /**
     * 机构Id
     */
    private String orgId;
    /**
     * 部门
     */
    private String deptName;
    /**
     * 入职日期
     */
    private Date entryDate;
    /**
     * 离职日期
     */
    private Date lastWorkDate;
    /**
     * 是否进入第二次入职
     */
    private Integer isEnterSecondTime;
}
