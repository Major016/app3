package cn.caijiajia.aresplus.application.service.aiassist;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.*;
import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistConfigVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistQueueVo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.aiassist.AiAssistConfigStatusEnum;
import cn.caijiajia.aresplus.dto.enums.aiassist.AiAssistQueueQueryEnum;
import cn.caijiajia.aresplus.dto.enums.aiassist.SelectCaseModeEnum;
import cn.caijiajia.aresplus.dto.req.aiassist.*;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigCopyResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigGetResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigQueryStrategyResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAiAssistConfigMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAiAssistConfigQueueMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAiAssistConfigStrategyMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAiAssistStrategyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Ai assist config service.
 */
@Service
public class AiAssistConfigService {

    @Autowired
    private PlcAiAssistConfigMapper plcAiAssistConfigMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcAiAssistConfigQueueMapper plcAiAssistConfigQueueMapper;

    @Autowired
    private PlcAiAssistConfigStrategyMapper plcAiAssistConfigStrategyMapper;

    @Autowired
    private PlcAiAssistStrategyMapper plcAiAssistStrategyMapper;

    @Autowired
    private Configs configs;


    @Autowired
    private PlcAiAssistConfigConverter plcAiAssistConfigConverter;

    @Autowired
    private ConstantConfigService constantConfigService;


    /**
     * Query page response.
     *
     * @param req the req
     * @return the page response
     */
    public PageResponse<AiAssistConfigVo> query(AiAssistConfigQueryRequest req) {
        Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize());

        AiAssistConfigQuery aiAssistConfigQuery = plcAiAssistConfigConverter.aiAssistConfigQueryRequest2Query(req);

        List<AiAssistConfigVo> list = plcAiAssistConfigMapper.aiAssistConfigQuery(aiAssistConfigQuery);

        return PageResponse.of(list, page.getTotal(), page.getPageSize());
    }


    /**
     * Gets queue.
     *
     * @param req the req
     * @return the queue
     */
    public List<AiAssistQueueVo> getQueue(AiAssistQueueRequest req) {


        AiAssistQueueQuery aiAssistQueueQuery = plcAiAssistConfigConverter.aiAssistQueueQuery2Query(req);


        return getQueueService(aiAssistQueueQuery);
    }

    /**
     * Add.
     *
     * @param aiAssistConfigAddRequest the ai assist config add request
     */
    public void add(AiAssistConfigAddRequest aiAssistConfigAddRequest) {

        distributedLock.lock(RedisLockKey.AI_ASSIST_CONFIG);

        try {
            validAdd(aiAssistConfigAddRequest);

            //保存plc_ai_assist_config
            PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigConverter.aiAssistConfigAddRequest2Config(aiAssistConfigAddRequest);
            plcAiAssistConfig.setCreatedAt(new Date());
            plcAiAssistConfig.setUpdatedAt(new Date());
            plcAiAssistConfigMapper.insertSelective(plcAiAssistConfig);
            //System.out.println(plcAiAssistConfig.getId());
            //存队列
            List<String> queueCodes = Arrays.asList(aiAssistConfigAddRequest.getQueueCodes().split(","));
            for (int i = 0; i < queueCodes.size(); i++) {
                PlcAiAssistConfigQueue record = new PlcAiAssistConfigQueue();
                record.setAiAssistConfigId(plcAiAssistConfig.getId());
                record.setQueueCode(queueCodes.get(i));
                plcAiAssistConfigQueueMapper.insertSelective(record);
            }
            //存策略
            List<Long> strategyIds = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(aiAssistConfigAddRequest.getManuals())) {
                strategyIds.addAll(aiAssistConfigAddRequest.getManuals());
            }
            if (CollectionUtils.isNotEmpty(aiAssistConfigAddRequest.getStrategys())) {
                strategyIds.addAll(aiAssistConfigAddRequest.getStrategys());
            }
            for (int i = 0; i < strategyIds.size(); i++) {
                PlcAiAssistConfigStrategy record = new PlcAiAssistConfigStrategy();
                record.setAiAssistConfigId(plcAiAssistConfig.getId());
                record.setAiAssistStrategyId(strategyIds.get(i));
                plcAiAssistConfigStrategyMapper.insertSelective(record);
            }

        } finally {
            distributedLock.unlock(RedisLockKey.AI_ASSIST_CONFIG);
        }
    }

    /**
     * Check strategy status list.
     *
     * @param ids the ids
     * @return the list
     */
    public List<String> checkStrategyStatus(List<Long> ids){
        PlcAiAssistStrategyExample example = new PlcAiAssistStrategyExample();
        example.createCriteria().andIdIn(ids).andStatusEqualTo("DISABLE");

        List<PlcAiAssistStrategy> list = plcAiAssistStrategyMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return new ArrayList<>();
        }
        return list.stream().map(item -> item.getName()).collect(Collectors.toList());
    }
    private void validAdd(AiAssistConfigAddRequest aiAssistConfigAddRequest) {

        if (aiAssistConfigAddRequest.getMode().contains(SelectCaseModeEnum.MANUAL.toString())) {
            if (CollectionUtils.isEmpty(aiAssistConfigAddRequest.getManuals())) {
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "手动选案策略为空");
            } else {
                boolean hasDuplicate = aiAssistConfigAddRequest.getManuals().stream().collect(Collectors.toSet()).size() != aiAssistConfigAddRequest.getManuals().size();
                if (hasDuplicate) {
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "手动选案策略存在重复");
                }
                //判断策略是否是有效的
                List<String> strategyNameList = checkStrategyStatus(aiAssistConfigAddRequest.getManuals());
                if(CollectionUtils.isNotEmpty(strategyNameList)){
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + JSON.toJSONString(strategyNameList)+"策略停用");

                }
            }
        }

        if (aiAssistConfigAddRequest.getMode().contains(SelectCaseModeEnum.STRATEGY.toString())) {
            if (CollectionUtils.isEmpty(aiAssistConfigAddRequest.getStrategys())) {
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "策略选案策略为空");
            } else {
                boolean hasDuplicate = aiAssistConfigAddRequest.getStrategys().stream().collect(Collectors.toSet()).size() != aiAssistConfigAddRequest.getStrategys().size();
                if (hasDuplicate) {
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "策略选案策略存在重复");
                }

                //判断策略是否是有效的
                List<String> strategyNameList = checkStrategyStatus(aiAssistConfigAddRequest.getStrategys());
                if(CollectionUtils.isNotEmpty(strategyNameList)){
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + JSON.toJSONString(strategyNameList)+"策略停用");

                }
            }
        }

        if(aiAssistConfigAddRequest.getStatus().equals(AiAssistConfigStatusEnum.ENABLE.toString())){
            //判断队列是否重复
            AiAssistQueueQuery aiAssistQueueQuery = new AiAssistQueueQuery();
            aiAssistQueueQuery.setType(AiAssistQueueQueryEnum.ALL.toString());
            List<AiAssistQueueVo> queueList = getQueueService(aiAssistQueueQuery);
            List<String> queueCodeList = queueList.stream().map(AiAssistQueueVo::getQueueCode).collect(Collectors.toList());
            List<String> queueCodeReqList = Arrays.asList(aiAssistConfigAddRequest.getQueueCodes().split(","));
            if (!queueCodeList.containsAll(queueCodeReqList)) {
                List<String> result = queueCodeReqList.stream().filter(item -> queueCodeList.stream().allMatch(each -> !item.equals(each))).collect(Collectors.toList());
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "选中队列" + JSONObject.toJSONString(result) + "已使用");
            }
        }


    }


    /**
     * Update.
     *
     * @param aiAssistConfigUpdateRequest the ai assist config update request
     */
    public void update(AiAssistConfigUpdateRequest aiAssistConfigUpdateRequest) {
        distributedLock.lock(RedisLockKey.AI_ASSIST_CONFIG);

        try {
            validUpdate(aiAssistConfigUpdateRequest);

            //保存plc_ai_assist_config


            PlcAiAssistConfig plcAiAssistConfig =plcAiAssistConfigConverter.aiAssistConfigUpdateRequest2Config(aiAssistConfigUpdateRequest);
            plcAiAssistConfig.setUpdatedAt(new Date());
            plcAiAssistConfigMapper.updateByPrimaryKeySelective(plcAiAssistConfig);
            System.out.println(plcAiAssistConfig.getId());
            //存队列
            List<String> queueCodes = Arrays.asList(aiAssistConfigUpdateRequest.getQueueCodes().split(","));
            //清空原有的队列
            PlcAiAssistConfigQueueExample queueExample = new PlcAiAssistConfigQueueExample();

            queueExample.createCriteria().andAiAssistConfigIdEqualTo(plcAiAssistConfig.getId());
            plcAiAssistConfigQueueMapper.deleteByExample(queueExample);

            for (int i = 0; i < queueCodes.size(); i++) {
                PlcAiAssistConfigQueue record = new PlcAiAssistConfigQueue();
                record.setAiAssistConfigId(plcAiAssistConfig.getId());
                record.setQueueCode(queueCodes.get(i));
                plcAiAssistConfigQueueMapper.insertSelective(record);
            }
            //存策略
            List<Long> strategyIds = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(aiAssistConfigUpdateRequest.getManuals())) {
                strategyIds.addAll(aiAssistConfigUpdateRequest.getManuals());
            }
            if (CollectionUtils.isNotEmpty(aiAssistConfigUpdateRequest.getStrategys())) {
                strategyIds.addAll(aiAssistConfigUpdateRequest.getStrategys());
            }

            //清空策略
            PlcAiAssistConfigStrategyExample strategyExample = new PlcAiAssistConfigStrategyExample();
            strategyExample.createCriteria().andAiAssistConfigIdEqualTo(plcAiAssistConfig.getId());
            plcAiAssistConfigStrategyMapper.deleteByExample(strategyExample);
            for (int i = 0; i < strategyIds.size(); i++) {
                PlcAiAssistConfigStrategy record = new PlcAiAssistConfigStrategy();
                record.setAiAssistConfigId(plcAiAssistConfig.getId());
                record.setAiAssistStrategyId(strategyIds.get(i));
                plcAiAssistConfigStrategyMapper.insertSelective(record);
            }

        } finally {
            distributedLock.unlock(RedisLockKey.AI_ASSIST_CONFIG);
        }
    }


    private void validUpdate(AiAssistConfigUpdateRequest aiAssistConfigUpdateRequest) {

        if (aiAssistConfigUpdateRequest.getMode().contains(SelectCaseModeEnum.MANUAL.toString())) {
            if (CollectionUtils.isEmpty(aiAssistConfigUpdateRequest.getManuals())) {
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "手动选案策略为空");
            } else {
                boolean hasDuplicate = aiAssistConfigUpdateRequest.getManuals().stream().collect(Collectors.toSet()).size() != aiAssistConfigUpdateRequest.getManuals().size();
                if (hasDuplicate) {
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "手动选案策略存在重复");
                }

                //判断策略是否是有效的
                List<String> strategyNameList = checkStrategyStatus(aiAssistConfigUpdateRequest.getManuals());
                if(CollectionUtils.isNotEmpty(strategyNameList)){
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + JSON.toJSONString(strategyNameList)+"策略停用");

                }
            }
        }

        if (aiAssistConfigUpdateRequest.getMode().contains(SelectCaseModeEnum.STRATEGY.toString())) {
            if (CollectionUtils.isEmpty(aiAssistConfigUpdateRequest.getStrategys())) {
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "策略选案策略为空");
            } else {
                boolean hasDuplicate = aiAssistConfigUpdateRequest.getStrategys().stream().collect(Collectors.toSet()).size() != aiAssistConfigUpdateRequest.getStrategys().size();
                if (hasDuplicate) {
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "策略选案策略存在重复");
                }

                //判断策略是否是有效的
                List<String> strategyNameList = checkStrategyStatus(aiAssistConfigUpdateRequest.getStrategys());
                if(CollectionUtils.isNotEmpty(strategyNameList)){
                    throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + JSON.toJSONString(strategyNameList)+"策略停用");

                }

            }
        }
        if(aiAssistConfigUpdateRequest.getStatus().equals(AiAssistConfigStatusEnum.ENABLE.toString())){
            //判断队列是否重复
            AiAssistQueueQuery aiAssistQueueQuery = new AiAssistQueueQuery();
            aiAssistQueueQuery.setType(AiAssistQueueQueryEnum.EXCLUDE.toString());
            aiAssistQueueQuery.setId(aiAssistConfigUpdateRequest.getId());
            List<AiAssistQueueVo> queueList = getQueueService(aiAssistQueueQuery);
            List<String> queueCodeList = queueList.stream().map(AiAssistQueueVo::getQueueCode).collect(Collectors.toList());
            List<String> queueCodeReqList = Arrays.asList(aiAssistConfigUpdateRequest.getQueueCodes().split(","));
            if (!queueCodeList.containsAll(queueCodeReqList)) {
                List<String> result = queueCodeReqList.stream().filter(item -> queueCodeList.stream().allMatch(each -> !item.equals(each))).collect(Collectors.toList());
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_CONFIG_ERROR_MSG + "选中队列" + JSONObject.toJSONString(result) + "已使用");
            }
        }



    }

    /**
     * Get queue service list.
     *
     * @param aiAssistQueueQuery the ai assist queue query
     * @return the list
     */
    public List<AiAssistQueueVo>  getQueueService(AiAssistQueueQuery aiAssistQueueQuery){
        List<String> queueList = plcAiAssistConfigMapper.getQueue(aiAssistQueueQuery);

        Map<String,String> map = constantConfigService.queryALlQueueRuleCode().stream()
                .filter(queues->!queueList.contains(queues.getQueueCode()))
                .collect(Collectors.toMap(QueueRuleCodeVo::getQueueCode,QueueRuleCodeVo::getQueueName,(oldValue,newValue)->newValue));
        List<AiAssistQueueVo> list = new ArrayList<>();

        map.forEach((k,v)->{
            AiAssistQueueVo vo = new AiAssistQueueVo();
            vo.setQueueCode(k);
            vo.setQueueName(v);
            list.add(vo);
        });

        return list;
    }


    /**
     * Gets strategys.
     *
     * @return the strategys
     */
    public List<AiAssistConfigQueryStrategyResponse> getStrategys() {
        PlcAiAssistStrategyExample example = new PlcAiAssistStrategyExample();
        example.createCriteria().andStatusEqualTo(AiAssistConfigStatusEnum.ENABLE.toString());
        example.setOrderByClause(" id desc ");

        List<PlcAiAssistStrategy> list = plcAiAssistStrategyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<AiAssistConfigQueryStrategyResponse> responseList = new ArrayList<>();
        list.stream().forEach(plcAiAssistStrategy -> {
            AiAssistConfigQueryStrategyResponse response = new AiAssistConfigQueryStrategyResponse();
            response.setStrategyId(plcAiAssistStrategy.getId());
            response.setStrategyName(plcAiAssistStrategy.getName());
            response.setMode(plcAiAssistStrategy.getMode());
            response.setPhoneType(plcAiAssistStrategy.getPhoneType());
            responseList.add(response);
        });
        return responseList;
    }


    /**
     * Get phone type list.
     *
     * @return the list
     */
    public List<Map<String,String>> getPhoneType(){
        Map<String,String> phontTypeMap = configs.getPhoneTypeMap();
        List<Map<String,String>> list = new ArrayList<>();

        List<String> keyList = new ArrayList<>(phontTypeMap.keySet());
        for(int i=0;i<keyList.size();i++){
            Map<String,String> phoneType= new HashMap<>();
            phoneType.put("code",keyList.get(i));
            phoneType.put("name",phontTypeMap.get(keyList.get(i)));
            list.add(phoneType);
        }
        return list;
    }


    /**
     * Get ai assist config get response.
     *
     * @param id the id
     * @return the ai assist config get response
     */
    public AiAssistConfigGetResponse get(Long id){
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(id);

        AiAssistConfigGetResponse assistConfigGetResponse = plcAiAssistConfigConverter.plcAiAssistConfig2Get(plcAiAssistConfig);

        PlcAiAssistConfigQueueExample queueExample = new PlcAiAssistConfigQueueExample();
        queueExample.createCriteria().andAiAssistConfigIdEqualTo(id);
        List<PlcAiAssistConfigQueue> configQueueList = plcAiAssistConfigQueueMapper.selectByExample(queueExample);

        List<String> queueList = configQueueList.stream().map(PlcAiAssistConfigQueue::getQueueCode).collect(Collectors.toList());
        assistConfigGetResponse.setQueueCodes(String.join(",",queueList));

        List<PlcAiAssistStrategy> strategyList = plcAiAssistStrategyMapper.selectByConfigId(id);


        List<Map<String,Object>> manuals = new ArrayList<>();
        List<Map<String,Object>> strategys = new ArrayList<>();
        strategyList.stream().forEach(plcAiAssistStrategy -> {
            Map<String,Object> map =  bulidStrategyInfo(plcAiAssistStrategy);
            if(plcAiAssistStrategy.getMode().equals(SelectCaseModeEnum.MANUAL.toString())){
                manuals.add(map);
            }else{
                strategys.add(map);
            }
        });

        assistConfigGetResponse.setManuals(manuals);
        assistConfigGetResponse.setStrategys(strategys);

        return assistConfigGetResponse;
    }


    /**
     * Copy ai assist config copy response.
     *
     * @param id the id
     * @return the ai assist config copy response
     */
    public AiAssistConfigCopyResponse copy(Long id){
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(id);

        AiAssistConfigCopyResponse aiAssistConfigCopyResponse = plcAiAssistConfigConverter.plcAiAssistConfig2Copy(plcAiAssistConfig);

        PlcAiAssistConfigQueueExample queueExample = new PlcAiAssistConfigQueueExample();
        queueExample.createCriteria().andAiAssistConfigIdEqualTo(id);
        List<PlcAiAssistConfigQueue> configQueueList = plcAiAssistConfigQueueMapper.selectByExample(queueExample);

        List<String> queueList = configQueueList.stream().map(PlcAiAssistConfigQueue::getQueueCode).collect(Collectors.toList());
        aiAssistConfigCopyResponse.setQueueCodes(String.join(",",queueList));

        List<PlcAiAssistStrategy> strategyList = plcAiAssistStrategyMapper.selectByConfigId(id);


        List<Map<String,Object>> manuals = new ArrayList<>();
        List<Map<String,Object>> strategys = new ArrayList<>();
        strategyList.stream().forEach(plcAiAssistStrategy -> {
            Map<String,Object> map = bulidStrategyInfo(plcAiAssistStrategy);
            if(plcAiAssistStrategy.getMode().equals(SelectCaseModeEnum.MANUAL.toString())){
                manuals.add(map);
            }else{
                strategys.add(map);
            }
        });

        aiAssistConfigCopyResponse.setManuals(manuals);
        aiAssistConfigCopyResponse.setStrategys(strategys);

        return aiAssistConfigCopyResponse;
    }

    /**
     * Bulid strategy info map.
     *
     * @param plcAiAssistStrategy the plc ai assist strategy
     * @return the map
     */
    public Map<String,Object> bulidStrategyInfo(PlcAiAssistStrategy plcAiAssistStrategy){
        Map<String,Object> map = new HashMap<>();
        map.put("strategyId",plcAiAssistStrategy.getId());
        map.put("strategyName",plcAiAssistStrategy.getName());
        map.put("phoneType",plcAiAssistStrategy.getPhoneType());
        return map;
    }
}
