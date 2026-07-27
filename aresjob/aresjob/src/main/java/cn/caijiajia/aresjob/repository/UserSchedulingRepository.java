package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.ares.domain.PlcUserScheduling;
import cn.caijiajia.aresjob.ares.mapper.PlcUserSchedulingMapper;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Repository
public class UserSchedulingRepository {

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;

    @Resource
    private ModelMapper modelMapper;

    public void updateUserSchedule(Long userId){
        Date now = DateUtil.currentDay();
        Date nextMonthDay = null;
        try {
            nextMonthDay = sdf.parse(DateUtil.getMaxMonthDate());
        } catch (ParseException e) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_DATE_PARAS_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_DATE_PARAS_ERROR_MSG);
        }

        Condition<PlcUserScheduling> queryCondition = new Condition<>(PlcUserScheduling.class);
        queryCondition.and().andEqual(PlcUserScheduling::getUserId, userId);
        queryCondition.and().andGreaterThanEqual(PlcUserScheduling::getSchedulingDate, now);
        queryCondition.and().andLessThanEqual(PlcUserScheduling::getSchedulingDate, nextMonthDay);

        List<PlcUserScheduling> plcUserSchedulingList = plcUserSchedulingMapper.findAllByCondition(queryCondition);

        if(!CollectionUtils.isEmpty(plcUserSchedulingList)){
            plcUserSchedulingMapper.delete(queryCondition);
        }

        List<PlcUserScheduling> plcUserSchedulingArrayList = new ArrayList<>();
        int daysBetween = DateUtil.daysBetween(now, nextMonthDay);
        for (int i = 0; i <= daysBetween; i++) {
            Date date = DateUtil.addDays(now, i);
            PlcUserScheduling plcUserScheduling = new PlcUserScheduling();
            plcUserScheduling.setPartScheduling("N");
            plcUserScheduling.setSchedulingOther("Y");
            plcUserScheduling.setRemake("离职");
            plcUserScheduling.setSchedulingDate(date);
            plcUserScheduling.setUserId(userId);

            plcUserSchedulingArrayList.add(plcUserScheduling);
        }

        plcUserSchedulingMapper.saveAll(plcUserSchedulingArrayList);
    }

    /**
     * 批量更新班表
     * @param userSchedulingExcelModels
     * @param userId
     */
    public Integer updateUserScheduleBatch(List<UserSchedulingExcelModel> userSchedulingExcelModels, Long userId){
        List<PlcUserScheduling> insertUserSchedulingList = new ArrayList<>();
        List<PlcUserScheduling> updateUserSchedulingList = new ArrayList<>();

        userSchedulingExcelModels.forEach(item->{
            Type type = new TypeToken<PlcUserScheduling>() {
            }.getType();
            PlcUserScheduling scheduling = modelMapper.map(item, type);
            String schedulingDate = item.getSchedulingDate();
            Date parseDate = null;
            try {
                parseDate = sdf.parse(schedulingDate);
            }catch (ParseException e) {
                throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_DATE_PARAS_ERROR_CODE,
                        ErrorResponseConstant.PERSON_EXEC_DATE_PARAS_ERROR_MSG);
            }
            scheduling.setUserId(userId);
            scheduling.setSchedulingDate(parseDate);
            scheduling.setUpdatedAt(new Date());

            PlcUserScheduling userSchedulingDB = plcUserSchedulingMapper.findBySchedulingDateAndUserId(parseDate, userId);
            if(Objects.nonNull(userSchedulingDB)){
                scheduling.setId(userSchedulingDB.getId());
                scheduling.setCreatedAt(userSchedulingDB.getCreatedAt());
                updateUserSchedulingList.add(scheduling);
            }else {
                scheduling.setCreatedAt(new Date());
                insertUserSchedulingList.add(scheduling);
            }
        });
        int count = 0;
        if (!CollectionUtils.isEmpty(insertUserSchedulingList)) {
            count += batchInsert(insertUserSchedulingList);
        }
        if (!CollectionUtils.isEmpty(updateUserSchedulingList)) {
            count += batchUpdate(updateUserSchedulingList);
        }

        return count;
    }


    public int batchUpdate(List<PlcUserScheduling> updateUserSchedulingList){
        updateUserSchedulingList.forEach(v -> {
            v.setUpdatedAt(new Date());
            plcUserSchedulingMapper.updateByPrimaryKey(v);
        });
        return updateUserSchedulingList.size();
    }
    public int batchInsert(List<PlcUserScheduling> insertUserSchedulingList){
        insertUserSchedulingList.forEach(plcUserSchedulingMapper::save);
        return insertUserSchedulingList.size();
    }
}
