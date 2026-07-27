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
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 请假取消配置
 * @Date 2023/6/6
 */
@Component
public class ScheduleLeaveCancelConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private CommonCheck commonCheck;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date startDate;

    @ApiModelProperty(value = "结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty(value = "分案开关")
    private String partScheduling;

    public String getPartScheduling() {
        return partScheduling;
    }

    public void setPartScheduling(String partScheduling) {
        this.partScheduling = partScheduling;
    }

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

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    @Override
    public boolean checkData() {
        // 空值校验
        if (Objects.isNull(userId) ||
                Objects.isNull(startDate) ||
                Objects.isNull(endDate) ||
                Objects.isNull(partScheduling)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        // 枚举校验
        if (!checkPartScheduling(partScheduling)) {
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
        //班表存在性校验
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size() != daysBetween) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        //原班表进行校验 含有”病假“、”年假“、”事假“、”其他-(非加班)”状态
        commonCheck.checkApplyLeaveCancel(schedulingByUserIdInRange);
        return true;
    }

    @Override
    public List<Long> getUserIds(String itemCode) {
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        return userIds;
    }
}

