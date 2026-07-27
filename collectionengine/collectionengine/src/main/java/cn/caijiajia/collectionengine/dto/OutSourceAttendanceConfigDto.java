package cn.caijiajia.collectionengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutSourceAttendanceConfigDto {

    private String regularName;

    private String regularCode;

    private List<AttendanceConfigTypeDto> attendanceConfigTypeDtoList;

    private Double weekendRate;

    private String isUpdate;

    private String operator;

    private Date startTime;

    private Date endTime;

    private String createTime;

    private String updateTime;

    private Integer pages;

    private Integer pageNo;



}
