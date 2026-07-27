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
public class SingleShiftScheduling implements SchedulingCheck{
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
            // 任务占用情况校验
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
            // 日期格式校验
            Date firstSchedulingDate= DateUtils.convert2Date(firstSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(firstSchedulingDate)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 历史日期校验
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
            // 【日期2】校验
            String secondSchedulingDateStr = personSchedulingExcelModel.getSecondSchedulingDate();
            if(StringUtils.isBlank(secondSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            //日期2 日期格式校验
            Date secondSchedulingDate=DateUtils.convert2Date(secondSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(secondSchedulingDate)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            //日期2 历史日期校验
            if(secondSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            //【日期1】与【日期2】不可相同
            if(firstSchedulingDate.compareTo(secondSchedulingDate)==0){
                errorMsgList.add(sb.append(ExcelErrorMsg.SINGLE_DATE_EQ_ERROR).toString());
                continue;
            }

            //日期2班表存在性校验
            PlcUserScheduling schedulingByUserIdAndDate1 = userSchedulingRepository.findSchedulingByUserIdAndDate(firstUser.getId(), secondSchedulingDate);
            if(Objects.isNull(schedulingByUserIdAndDate1)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.SCHEDULE_NOT_EXISTS_ERROR).toString());
                continue;
            }
            //日期2日期占用情况校验
            if(!commonCheck.checkUserDateOccupied(Lists.newArrayList(schedulingByUserIdAndDate1),firstPerson,userDateSet)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.SCHEDULE_USER_DATE_REPEAT_ERROR).toString());
                continue;
            }
        }
        return errorMsgList;
    }


}
