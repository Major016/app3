package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/5
 */
public interface PersonMgmConfigValue {
    /**
     * 入参校验
     *
     * @return
     */
    default boolean checkData() {
        return true;
    }

    /**
     * 获取变更前值,用于展示
     * @param userId
     * @return
     */
    default Object getPreDataView(Long userId) {return null;}

    /**
     * 获取变更后值，用于展示
     * @param executeValue
     * @return
     */
    default Object getConfigDataView(JSONObject executeValue) {return null;}

    /**
     * 获取user
     * @param itemCode
     * @return List<Long>  UserId列表
     */
    default List<Long> getUserIds(String itemCode) {
        return new ArrayList<>();
    }

    /**
     * 校验半天值
     * @param type
     * @return boolean
     */
    default boolean checkHalfDay(Integer type){
        if(type.equals(1)||type.equals(0)){
            return true;
        }
        return false;
    }
    /**
     * 校验分案开关
     * @param partScheduling
     * @return boolean
     */
    default boolean checkPartScheduling(String partScheduling){
        if("N".equals(partScheduling)||"Y".equals(partScheduling)){
            return true;
        }
        return false;
    }
    /**
     * 请假类型校验
     * @param type
     * @return boolean
     */
    default boolean checkLeaveType(String type){
        LeaveTypeEnum enumByName = LeaveTypeEnum.findEnumByName(type);
        if(Objects.nonNull(enumByName)){
            return true;
        }
        return false;
    }
    /**
     * 天数限制校验
     * @param startDate
     * @param endDate
     * @param endDateType
     * @param startDateType
     * @param min
     * @param max
     * @return boolean
     */
    default boolean checkDateInRange(Date startDate, Date endDate,Integer startDateType,Integer endDateType, String min, String max){
        float daysBetween =(float) DateUtils.daysBetween(startDate, endDate);
        if(startDateType.equals(endDateType)){
            daysBetween+=0.5f;
        }
        if(startDateType.equals(0)&& endDateType.equals(1)){
            daysBetween+=1.0f;
        }
        if(!StringUtils.isBlank(min)){
            float minFloat;
            try {
                minFloat = Float.parseFloat(min);
            }catch (NumberFormatException e){
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
            }
            if(daysBetween<minFloat){
                return false;
            }

        }
        if(!StringUtils.isBlank(max)){
            float maxFloat;
            try {
                maxFloat = Float.parseFloat(max);
            }
            catch (NumberFormatException e){
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
            }
            if(daysBetween>maxFloat){
                return false;
            }
        }
        return true;
    }

    /**
     * oss信息校验
     * @param bucketName
     *  @param folder
     * @param fileName
     * @return boolean
     */
    default boolean checkOssInfo(String bucketName,String folder,String fileName){
        if (StringUtils.isBlank(bucketName) ||
                StringUtils.isBlank(folder) ||
                StringUtils.isBlank(fileName) ) {
            return false;
        }
        return true;
    }

    default boolean checkPersonCaseAdjustEnum(String name){
        PersonCaseAdjustEnum personCaseAdjustEnum = PersonCaseAdjustEnum.findPersonCaseAdjustEnum(name);
        return Objects.nonNull(personCaseAdjustEnum);
    }

    default boolean checkPersonRoleAdjustEnum(String name){
        return Objects.nonNull(PersonRoleAdjustEnum.findPersonRoleAdjustEnum(name));
    }

    default boolean checkPersonRuleCodeAdjustEnum(String name){
        return Objects.nonNull(PersonRuleCodeAdjustEnum.findPersonRuleCodeAdjustEnum(name));
    }

    default boolean checkPersonScheduleOperationTypeEnum(String name){
        return Objects.nonNull(PersonScheduleOperationTypeEnum.findOperationTypeEnum(name));
    }
}
