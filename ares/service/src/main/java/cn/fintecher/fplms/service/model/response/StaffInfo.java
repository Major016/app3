package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.Date;

@Data
public class StaffInfo {
    private String userId;
    private String username;
    private String commonName;
    private Integer gender;
    private String employeeNo;
    private String email;
    private String place;
    private Integer active;
    private String employeeStatus;
    private String orgId;
    private String deptName;
    private Date entryDate;
    private Date lastWorkDate;
    private Integer isEnterSecondTime;
}
