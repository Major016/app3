package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserSchedulingMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 单人换班配置
 * @Date 2023/6/5
 */
@Component
public class ScheduleSingleShiftConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @ApiModelProperty(value = "用户")
    private Long userId;

    @ApiModelProperty(value = "日期1")
    @JSONField(format = "yyyy-MM-dd")
    private Date schedulingDate1;

    @ApiModelProperty(value = "日期2")
    @JSONField(format = "yyyy-MM-dd")
    private Date schedulingDate2;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Date getSchedulingDate1() {
        return schedulingDate1;
    }

    public void setSchedulingDate1(Date schedulingDate1) {
        this.schedulingDate1 = schedulingDate1;
    }

    public Date getSchedulingDate2() {
        return schedulingDate2;
    }

    public void setSchedulingDate2(Date schedulingDate2) {
        this.schedulingDate2 = schedulingDate2;
    }

    @Override
    public boolean checkData() {
        if(Objects.isNull(userId) || Objects.isNull(schedulingDate1) || Objects.isNull(schedulingDate2)){
           throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
        if(schedulingDate1.before(timeAtStartOfDay) || schedulingDate2.before(timeAtStartOfDay)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_MSG);
        }
        if(schedulingDate1.compareTo(schedulingDate2)==0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCHANGE_DATE_EQ_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_EXCHANGE_DATE_EQ_ERROR_MSG);
        }

        PlcUserScheduling schedulingByUserIdAndDate = userSchedulingRepository.findSchedulingByUserIdAndDate(userId, schedulingDate1);
        PlcUserScheduling schedulingByUserIdAndDate1 = userSchedulingRepository.findSchedulingByUserIdAndDate(userId, schedulingDate2);
        if(Objects.isNull(schedulingByUserIdAndDate)|| Objects.isNull(schedulingByUserIdAndDate1)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }

        return true;
    }

    @Override
    public List<Long> getUserIds(String itemCode) {
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        return userIds;
    }
}
