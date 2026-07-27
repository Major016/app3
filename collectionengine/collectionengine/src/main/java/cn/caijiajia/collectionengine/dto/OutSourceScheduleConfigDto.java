package cn.caijiajia.collectionengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
public class OutSourceScheduleConfigDto {

    private String scheduleName;

    private String scheduleCode;

    private String scheduleMonths;

    private String scheduleYear;

    private String overdueStage;

    private String daysRange;

    private String collectionType;

    private String regularCode;

    private String regularName;

    private String scheduleQueue;

    private String status;

    private String operator;

    private String isUpdate;

    private Date startTime;

    private Date endTime;

    private SchedulePlan schedulePlan;

    private Integer actualPerMonth;

    private String createTime;

    private String updateTime;

    private Integer pages;

    private Integer pageNo;

    /**
     *配置类型 取0或1 0：固定出勤率配置，1：固定人数配置
     */
    private Integer configType;

}
