package cn.caijiajia.aresplus.application.service.aiassist;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.PlcAiAssistStrategyConverter;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistStrategyVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.aiassist.AiAssistCallModeEnum;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyAddRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyQueryRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistStrategyCopyResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAiAssistStrategyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAiAssistStrategy;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAiAssistStrategyExample;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.cycle.TemplateInfoResp;
import cn.caijiajia.collectioncore.feignclient.AiCallTemplateFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class AiAssistStrategyService {

    @Autowired
    private PlcAiAssistStrategyMapper plcAiAssistStrategyMapper;

    @Resource
    private DistributedLock distributedLock;


    @Autowired
    private AiCallTemplateFeignClient aiCallTemplateFeignClient;

    @Resource
    private Configs configs;

    @Autowired
    private SystemParamRepository systemParamRepository;

    @Autowired
    private PlcAiAssistStrategyConverter plcAiAssistStrategyConverter;
    public PageResponse<AiAssistStrategyVo> query(AiAssistStrategyQueryRequest req){

        Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize());

        PlcAiAssistStrategyExample plcAiAssistStrategyExample = new PlcAiAssistStrategyExample();
        PlcAiAssistStrategyExample.Criteria  criteria = plcAiAssistStrategyExample.createCriteria();

        if(StringUtils.isNotBlank(req.getName())){
            criteria.andNameLike("%" + req.getName() + "%");
        }
        if(StringUtils.isNotBlank(req.getTemplateCode())){
            criteria.andTemplateCodeEqualTo(req.getTemplateCode());
        }
        if(StringUtils.isNotBlank(req.getTemplateName())){
            criteria.andTemplateNameLike("%" + req.getTemplateName() + "%");
        }
        if(StringUtils.isNotBlank(req.getPhoneType())){
            criteria.andPhoneTypeEqualTo(req.getPhoneType());
        }
        if(StringUtils.isNotBlank(req.getMode())){
            criteria.andModeEqualTo(req.getMode());
        }
        if (StringUtils.isNotBlank(req.getHengineCode())){
            criteria.andHengineCodeEqualTo(req.getHengineCode());
        }
        if(StringUtils.isNotBlank(req.getCallMode())){
            criteria.andCallModeEqualTo(req.getCallMode());
        }
        if(StringUtils.isNotBlank(req.getCallTime())){
            criteria.andCallTimeEqualTo(req.getCallTime());
        }
        if(StringUtils.isNotBlank(req.getStatus())){
            criteria.andStatusEqualTo(req.getStatus());
        }
        plcAiAssistStrategyExample.setOrderByClause(" updated_at desc ");
        List<PlcAiAssistStrategy> list =  plcAiAssistStrategyMapper.selectByExample(plcAiAssistStrategyExample);

        List<AiAssistStrategyVo> res =plcAiAssistStrategyConverter.aiAssistQueueQuery2vos(list);
        return PageResponse.of(res, page.getTotal(), page.getPageSize());
    }

    public void add(AiAssistStrategyAddRequest aiAssistStrategyAddRequest){

        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyConverter.aiAssistStrategyAddRequest2Plc(aiAssistStrategyAddRequest);

        //加锁
        distributedLock.lock(RedisLockKey.AI_ASSIST_STRATEGY);
        try{
            validAdd(aiAssistStrategyAddRequest);
            plcAiAssistStrategyMapper.insertSelective(plcAiAssistStrategy);
        }finally {
            distributedLock.unlock(RedisLockKey.AI_ASSIST_STRATEGY);
        }
    }

    private void validAdd(AiAssistStrategyAddRequest aiAssistStrategyAddRequest){

        if(AiAssistCallModeEnum.TMG.toString().equals(aiAssistStrategyAddRequest.getCallMode())&& StringUtils.isBlank(aiAssistStrategyAddRequest.getCallTime())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_MSG+"定时拨打时间为空");
        }
        //判断名字重复
        PlcAiAssistStrategyExample plcAiAssistStrategyExample = new PlcAiAssistStrategyExample();
        plcAiAssistStrategyExample.createCriteria().andNameEqualTo(aiAssistStrategyAddRequest.getName());
        int num = plcAiAssistStrategyMapper.countByExample(plcAiAssistStrategyExample);
        if(num>0){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_MSG+"名字重复");
        }

        //calltime
        if(AiAssistCallModeEnum.TMG.toString().equals(aiAssistStrategyAddRequest.getCallMode())){
            String paramValue = systemParamRepository.findParamValueByParamCode(Constants.AiAssistInfo.AI_ASSIST_CALL_TIME_LIMIT);
            String[] params = paramValue.split("-");
            if(!checkTimeByCallTime(params[0],params[1],aiAssistStrategyAddRequest.getCallTime())){
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, String.format(ErrorResponseConstant.AI_ASSIST_STRATEGY_CALL_TIME_ERROR_MSG,paramValue));
            }
        }

    }

    private boolean checkTimeByCallTime(String startTime, String endTime,String callTime){
        try{
            String format = "yyyy-MM-dd HH:mm";
            String ymd = DateUtil.formatDate(DateUtil.date().toJdkDate());
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            Date sTime = sdf.parse(ymd+" "+startTime);
            Date eTime = sdf.parse(ymd+" "+endTime);
            Date cTime = sdf.parse(ymd+" "+callTime);

            return DateUtil.isIn(cTime,sTime,eTime);
        }catch (Exception e){
            log.info(e.getMessage());
        }
        return false;
    }




    public List<Map<String,String>> getAiTemplate(){
        ResultDto<List<TemplateInfoResp>> resultDto = aiCallTemplateFeignClient.getTemplateList("LIST_SEND", configs.getAiAssistSuplier(),null);

        List<TemplateInfoResp> templateInfoResps = resultDto.getData();

        List<Map<String,String>> list = new ArrayList<>();
        for (int i=0;i<templateInfoResps.size();i++){
            TemplateInfoResp templateInfoResp = templateInfoResps.get(i);
            Map<String,String> map = new HashMap<>();
            map.put("phoneType",templateInfoResp.getOutbondTargetCode());
            map.put("templateCode",templateInfoResp.getTemplateCode());
            map.put("templateName",templateInfoResp.getTemplateName());
            list.add(map);
        }
        return list;
    }

    public AiAssistStrategyVo get(Long id){

        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(id);
        if(plcAiAssistStrategy==null){
            return null;
        }

        return plcAiAssistStrategyConverter.plcAiAssistStrategy2Vo(plcAiAssistStrategy);

    }

    public void update(AiAssistStrategyUpdateRequest aiAssistStrategyUpdateRequest) {

        //加锁
        distributedLock.lock(RedisLockKey.AI_ASSIST_STRATEGY);
        try {
            validUpdate(aiAssistStrategyUpdateRequest);

            PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyConverter.aiAssistStrategyUpdateRequest2Plc(aiAssistStrategyUpdateRequest);
            plcAiAssistStrategy.setUpdatedAt(new Date());
            plcAiAssistStrategyMapper.updateByPrimaryKeySelective(plcAiAssistStrategy);
        } finally {
            distributedLock.unlock(RedisLockKey.AI_ASSIST_STRATEGY);
        }
    }


    private void validUpdate(AiAssistStrategyUpdateRequest aiAssistStrategyAddRequest){


        if(AiAssistCallModeEnum.TMG.toString().equals(aiAssistStrategyAddRequest.getCallMode())&& StringUtils.isBlank(aiAssistStrategyAddRequest.getCallTime())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_MSG+"定时拨打时间为空");
        }
        //判断名字重复
        PlcAiAssistStrategyExample plcAiAssistStrategyExample = new PlcAiAssistStrategyExample();
        plcAiAssistStrategyExample.createCriteria().andNameEqualTo(aiAssistStrategyAddRequest.getName()).andIdNotEqualTo(aiAssistStrategyAddRequest.getId());
        int num = plcAiAssistStrategyMapper.countByExample(plcAiAssistStrategyExample);
        if(num>0){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_MSG+"名字重复");
        }
        //calltime
        if(AiAssistCallModeEnum.TMG.toString().equals(aiAssistStrategyAddRequest.getCallMode())){
            String paramValue = systemParamRepository.findParamValueByParamCode(Constants.AiAssistInfo.AI_ASSIST_CALL_TIME_LIMIT);
            String[] params = paramValue.split("-");
            if(!checkTimeByCallTime(params[0],params[1],aiAssistStrategyAddRequest.getCallTime())){
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_STRATEGY_ERROR_CODE, String.format(ErrorResponseConstant.AI_ASSIST_STRATEGY_CALL_TIME_ERROR_MSG,paramValue));
            }
        }
    }



    public AiAssistStrategyCopyResponse copy(Long id){
        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(id);
        if(plcAiAssistStrategy == null){
            return null;
        }
        return plcAiAssistStrategyConverter.plcAiAssistStrategy2Copy(plcAiAssistStrategy);
    }
}
