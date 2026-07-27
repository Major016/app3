package cn.caijiajia.aresplus.domain.bo.personmgm;

import lombok.Data;

import java.util.Date;

@Data
public class PlcUserSchedulingWithUserName {

    private String userName;

    private Long id;

    private Long userId;

    private Date schedulingDate;

    private String partScheduling;

    private String scheduling;

    private String schedulingRest;

    private String annualLeave;

    private String compassionateLeave;

    private String sickLeave;

    private String schedulingOther;

    private String remake;

    private Date createdAt;

    private Date updatedAt;
}
