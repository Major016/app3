package cn.caijiajia.aresplus.application.service.personmgm.fileCheck;


import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Component
public class MutiShiftScheduling implements SchedulingCheck{
    @Resource
    private CommonCheck commonCheck;
    @Resource
    private UserSchedulingRepository userSchedulingRepository;


    @Override
    public List<String> checkModel(List<PersonSchedulingExcelModel> personSchedulingExcelModels, Map<String, PlcUser> userMap, List<Long> limitUserIdByDataAuth, Long configId) {
        List<String> errorMsgList = new ArrayList<>();
        Set<String> userDateSet = new HashSet<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : personSchedulingExcelModels) {
            Integer rowNum = personSchedulingExcelModel.getRowNum();
            StringBuilder sb = new StringBuilder();
            sb.append("第").append(rowNum).append("行: ");
            // 【人员1】 校验
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstPersonError = commonCheck.checkPerson(firstPerson, userMap, limitUserIdByDataAuth);
            if(Objects.nonNull(firstPersonError)){
                errorMsgList.add(sb.append("【人员1】").append(firstPersonError).toString());
                continue;
            }
            PlcUser firstUser = userMap.get(firstPerson);
            // 人员2任务占用情况校验
            String taskOccupiedError = commonCheck.checkScheduleTaskOccupied(firstUser.getId());
            if(Objects.nonNull(taskOccupiedError)){
                errorMsgList.add(sb.append("【人员1】").append(taskOccupiedError).toString());
                continue;
            }
            // 【日期1】校验
            String firstSchedulingDateStr = personSchedulingExcelModel.getFirstSchedulingDate();
            if(StringUtils.isBlank(firstSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期1日期格式校验
            Date firstSchedulingDate= DateUtils.convert2Date(firstSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(firstSchedulingDate)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 日期1历史日期校验
            Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
            if(firstSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            //日期1班表存在性校验
            PlcUserScheduling schedulingByUserIdAndDate = userSchedulingRepository.findSchedulingByUserIdAndDate(firstUser.getId(), firstSchedulingDate);
            if(Objects.isNull(schedulingByUserIdAndDate)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.SCHEDULE_NOT_EXISTS_ERROR).toString());
                continue;
            }
            //日期1日期占用情况校验
            if(!commonCheck.checkUserDateOccupied(Lists.newArrayList(schedulingByUserIdAndDate),firstPerson,userDateSet)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.SCHEDULE_USER_DATE_REPEAT_ERROR).toString());
                continue;
            }

            // 【人员2】 校验
            String secondPerson = personSchedulingExcelModel.getSecondPerson();
            String secondPersonError = commonCheck.checkPerson(secondPerson, userMap, limitUserIdByDataAuth);
            if(Objects.nonNull(secondPersonError)){
                errorMsgList.add(sb.append("【人员2】").append(secondPersonError).toString());
                continue;
            }
            PlcUser secondUser = userMap.get(secondPerson);
            // 人员2任务占用情况校验
            String taskOccupiedError2 = commonCheck.checkScheduleTaskOccupied(secondUser.getId());
            if(Objects.nonNull(taskOccupiedError2)){
                errorMsgList.add(sb.append("【人员2】").append(taskOccupiedError2).toString());
                continue;
            }

            // 【日期2】校验
            String secondSchedulingDateStr = personSchedulingExcelModel.getSecondSchedulingDate();
            if(StringUtils.isBlank(secondSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期2日期格式校验
            Date secondSchedulingDate=DateUtils.convert2Date(secondSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(secondSchedulingDate)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 日期2历史日期校验
            if(secondSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            //日期2班表存在性校验
            PlcUserScheduling schedulingByUserIdAndDate1 = userSchedulingRepository.findSchedulingByUserIdAndDate(secondUser.getId(), secondSchedulingDate);
            if(Objects.isNull(schedulingByUserIdAndDate1)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.SCHEDULE_NOT_EXISTS_ERROR).toString());
                continue;
            }
            //日期2日期占用情况校验
            if(!commonCheck.checkUserDateOccupied(Lists.newArrayList(schedulingByUserIdAndDate1),secondPerson,userDateSet)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.SCHEDULE_USER_DATE_REPEAT_ERROR).toString());
                continue;
            }
        }
        return errorMsgList;
    }

}
