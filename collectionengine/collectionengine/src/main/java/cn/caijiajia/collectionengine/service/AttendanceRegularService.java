package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.collectionengine.*;
import cn.caijiajia.collectionengine.dto.AttendanceConfigTypeDto;
import cn.caijiajia.collectionengine.dto.OutSourceAttendanceConfigDto;
import cn.caijiajia.collectionengine.mapper.collectionengine.OutSourceAttendanceConfigMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.OutSourceScheduleConfigMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttendanceRegularService {

    private final Logger logger = LoggerFactory.getLogger(AttendanceRegularService.class);
    @Resource
    public OutSourceAttendanceConfigMapper outSourceAttendanceConfigMapper;
    @Resource
    public OutSourceScheduleConfigMapper outSourceScheduleConfigMapper;

    public static final String dateType= "yyyy-MM-dd";

    public int createAttendanceRegular(OutSourceAttendanceConfigDto configDto){
        List<OutSourceAttendanceConfig> sourceAttendanceConfigList = new ArrayList<>();
        for (AttendanceConfigTypeDto attendanceConfigTypeDto:configDto.getAttendanceConfigTypeDtoList()) {
            OutSourceAttendanceConfig sourceAttendanceConfig = OutSourceAttendanceConfig.builder().regularName(configDto.getRegularName()).regularCode(configDto.getRegularCode())
                    .regularType(attendanceConfigTypeDto.getRegularType()).regularDate(attendanceConfigTypeDto.getRegularDate())
                    .regularRate(attendanceConfigTypeDto.getRegularRate()).createdBy(ParameterThreadLocal.getName())
                    .deletedFlag(0).createdAt(new Date()).updatedAt(new Date()).updatedBy(ParameterThreadLocal.getName()).build();
            sourceAttendanceConfigList.add(sourceAttendanceConfig);
        }
        OutSourceAttendanceConfig weekendConfig = OutSourceAttendanceConfig.builder().regularName(configDto.getRegularName()).regularCode(configDto.getRegularCode())
                .regularType("WEEKEND").regularRate(configDto.getWeekendRate()).createdBy(ParameterThreadLocal.getName())
                .deletedFlag(0).createdAt(new Date()).updatedAt(new Date()).updatedBy(ParameterThreadLocal.getName()).build();
        sourceAttendanceConfigList.add(weekendConfig);
        return outSourceAttendanceConfigMapper.insertBatch(sourceAttendanceConfigList);
    }

    public int updateAttendanceRegular(OutSourceAttendanceConfigDto configDto){

        if("0".equals(configDto.getIsUpdate())){
            OutSourceAttendanceConfigExample example = new OutSourceAttendanceConfigExample();
            example.createCriteria().andRegularCodeEqualTo(configDto.getRegularCode());
            OutSourceAttendanceConfig outSourceAttendanceConfig = new OutSourceAttendanceConfig();
            outSourceAttendanceConfig.setRegularCode(configDto.getRegularCode());
            outSourceAttendanceConfig.setDeletedFlag(1);
            return outSourceAttendanceConfigMapper.updateByExampleSelective(outSourceAttendanceConfig,example);

        }
        //删除已有
        OutSourceAttendanceConfigExample outSourceAttendanceConfigExample = new OutSourceAttendanceConfigExample();
        outSourceAttendanceConfigExample.createCriteria().andDeletedFlagEqualTo(0)
                .andRegularCodeEqualTo(configDto.getRegularCode());
        outSourceAttendanceConfigMapper.deleteByExample(outSourceAttendanceConfigExample);
        return createAttendanceRegular(configDto);
    }

    public List<OutSourceAttendanceConfigDto> queryAttendanceRegular(OutSourceAttendanceConfigDto configDto){
        List<OutSourceAttendanceConfigDto>  resultList= new ArrayList<OutSourceAttendanceConfigDto>();
        Map<String,Object> params = new HashMap<>();
        params.put("startTime",configDto.getStartTime());
        params.put("endTime",configDto.getEndTime());
        params.put("regularType","WEEKEND");
        params.put("regularName",configDto.getRegularName());
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        List<OutSourceAttendanceConfig> outSourceAttendanceConfigs = outSourceAttendanceConfigMapper.selectByMap(params);
        for (OutSourceAttendanceConfig outSourceAttendanceConfig : outSourceAttendanceConfigs) {
            OutSourceAttendanceConfigDto  outSourceAttendanceConfigDto = OutSourceAttendanceConfigDto.builder().regularName(outSourceAttendanceConfig.getRegularName())
                    .regularCode(outSourceAttendanceConfig.getRegularCode()).weekendRate(outSourceAttendanceConfig.getRegularRate())
                    .operator(outSourceAttendanceConfig.getCreatedBy()).createTime(sdf.format(outSourceAttendanceConfig.getCreatedAt()))
                    .updateTime(sdf.format(outSourceAttendanceConfig.getUpdatedAt())).build();
            OutSourceAttendanceConfigExample detailAttendanceConfigExample = new OutSourceAttendanceConfigExample();
            detailAttendanceConfigExample.createCriteria().andDeletedFlagEqualTo(0).andRegularCodeEqualTo(outSourceAttendanceConfig.getRegularCode());
            List<String> regularTypes = Arrays.asList("OTHER", "BEGIN", "SALARY");
            List<AttendanceConfigTypeDto> typeDtoList = outSourceAttendanceConfigMapper.selectDtoByRegularCodeAndType(outSourceAttendanceConfig.getRegularCode(),regularTypes);
            outSourceAttendanceConfigDto.setAttendanceConfigTypeDtoList(typeDtoList);
            resultList.add(outSourceAttendanceConfigDto);
        }
        return resultList;
    }

    public JSONObject queryAttendanceRegularPages(OutSourceAttendanceConfigDto configDto){
        long start = System.currentTimeMillis();
        JSONObject result = new JSONObject();
        result.put("pages",configDto.getPages());
        result.put("pageNo",configDto.getPageNo());
        List<OutSourceAttendanceConfigDto>  resultList= new ArrayList<OutSourceAttendanceConfigDto>();
        Map<String,Object> params = new HashMap<>();
        params.put("startTime",configDto.getStartTime());
        params.put("endTime",configDto.getEndTime());
        params.put("regularType","WEEKEND");
        params.put("regularName",configDto.getRegularName());
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        Page<Object> page = PageHelper.startPage(configDto.getPageNo(), configDto.getPages());
        List<OutSourceAttendanceConfig> outSourceAttendanceConfigs = outSourceAttendanceConfigMapper.selectByMap(params);
        for (OutSourceAttendanceConfig outSourceAttendanceConfig : outSourceAttendanceConfigs) {
            OutSourceAttendanceConfigDto  outSourceAttendanceConfigDto = OutSourceAttendanceConfigDto.builder().regularName(outSourceAttendanceConfig.getRegularName())
                    .regularCode(outSourceAttendanceConfig.getRegularCode()).weekendRate(outSourceAttendanceConfig.getRegularRate())
                    .operator(outSourceAttendanceConfig.getCreatedBy()).createTime(sdf.format(outSourceAttendanceConfig.getCreatedAt()))
                    .updateTime(sdf.format(outSourceAttendanceConfig.getUpdatedAt())).build();
            OutSourceAttendanceConfigExample detailAttendanceConfigExample = new OutSourceAttendanceConfigExample();
            detailAttendanceConfigExample.createCriteria().andDeletedFlagEqualTo(0).andRegularCodeEqualTo(outSourceAttendanceConfig.getRegularCode());
            List<String> regularTypes = Arrays.asList("OTHER", "BEGIN", "SALARY");
            List<AttendanceConfigTypeDto> typeDtoList = outSourceAttendanceConfigMapper.selectDtoByRegularCodeAndType(outSourceAttendanceConfig.getRegularCode(),regularTypes);
            outSourceAttendanceConfigDto.setAttendanceConfigTypeDtoList(typeDtoList);
            resultList.add(outSourceAttendanceConfigDto);
        }
        PageInfo<OutSourceAttendanceConfig> pageInfo = new PageInfo<>(outSourceAttendanceConfigs);
        result.put("totalPageSizes",outSourceAttendanceConfigs != null ? pageInfo.getTotal() : 0);
        result.put("AttendanceList", resultList);
        long end = System.currentTimeMillis();
        logger.info("出勤率查询耗时{}",end-start);
        return result;
    }


    public JSONArray checkAttendanceUse(OutSourceAttendanceConfigDto configDto) {
        OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
        outSourceScheduleConfigExample.createCriteria().andRegularCodeEqualTo(configDto.getRegularCode()).andDeletedFlagEqualTo(0);
        List<OutSourceScheduleConfig> outSourceScheduleConfigs = outSourceScheduleConfigMapper.selectByExample(outSourceScheduleConfigExample);
        if(outSourceScheduleConfigs != null && !outSourceScheduleConfigs.isEmpty()){
            List<String> collect = outSourceScheduleConfigs.stream().map(a -> a.getScheduleName()).collect(Collectors.toList());
            return  JSONArray.parseArray(JSON.toJSONString(collect));
        }
        return new JSONArray();

    }
}
