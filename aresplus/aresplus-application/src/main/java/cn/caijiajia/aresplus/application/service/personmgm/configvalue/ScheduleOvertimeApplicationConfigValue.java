package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.service.personmgm.SchedulingCheckService;
import cn.caijiajia.aresplus.application.service.personmgm.fileCheck.CommonCheck;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 加班申请配置
 * @Date 2023/6/6
 */
@Component
public class ScheduleOvertimeApplicationConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private CommonCheck commonCheck;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date startDate;

    @ApiModelProperty(value = "开始时间上下半天")
    private Integer startDateType;

    @ApiModelProperty(value = "结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty(value = "结束时间上下半天")
    private Integer endDateType;

    @ApiModelProperty(value = "分案开关")
    private String partScheduling;

    @ApiModelProperty(value = "天数限制min")
    private String min;

    @ApiModelProperty(value = "天数限制max")
    private String max;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Integer getStartDateType() {
        return startDateType;
    }

    public void setStartDateType(Integer startDateType) {
        this.startDateType = startDateType;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Integer getEndDateType() {
        return endDateType;
    }

    public void setEndDateType(Integer endDateType) {
        this.endDateType = endDateType;
    }

    public String getPartScheduling() {
        return partScheduling;
    }

    public void setPartScheduling(String partScheduling) {
        this.partScheduling = partScheduling;
    }

    public String getMin() {
        return min;
    }

    public void setMin(String min) {
        this.min = min;
    }

    public String getMax() {
        return max;
    }

    public void setMax(String max) {
        this.max = max;
    }

    @Override
    public boolean checkData() {
        // 空值校验
        if (Objects.isNull(userId) ||
                Objects.isNull(startDate) ||
                Objects.isNull(startDateType) ||
                Objects.isNull(endDate) ||
                Objects.isNull(endDateType) ||
                Objects.isNull(partScheduling)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        // 枚举校验
        if (!checkHalfDay(startDateType) || !checkHalfDay(endDateType) || !checkPartScheduling(partScheduling)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
        }
        // 历史日期校验
        Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
        if (startDate.before(timeAtStartOfDay) || endDate.before(timeAtStartOfDay)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_MSG);
        }
        // 开始日期<=结束日期
        if (startDate.compareTo(endDate) > 0) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATE_COMPARE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_DATE_COMPARE_ERROR_MSG);
        }
        //日期相同时，不能startDateType=1 && endDateType=0
        if (startDate.compareTo(endDate) == 0 && startDateType == 1 && endDateType == 0) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATE_COMPARE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_DATE_COMPARE_ERROR_MSG);
        }
        //班表存在性校验
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size() != daysBetween) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        //限制天数校验
        if (!checkDateInRange(startDate, endDate, startDateType, endDateType, min, max)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_DAYS_OUTBOUND_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_DAYS_OUTBOUND_ERROR_MSG);
        }
        //原班表进行校验 有休且无假期
        commonCheck.checkApplyOvertime(schedulingByUserIdInRange);
        return true;
    }

    @Override
    public List<Long> getUserIds(String itemCode) {
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        return userIds;
    }
}
