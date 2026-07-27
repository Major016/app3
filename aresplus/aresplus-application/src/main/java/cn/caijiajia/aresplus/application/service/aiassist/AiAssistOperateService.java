package cn.caijiajia.aresplus.application.service.aiassist;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.PlcAiAssistStrategyConverter;
import cn.caijiajia.aresplus.application.producer.AiAssistProducer;
import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.domain.bo.aiassist.AiAssistTaskParamBo;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistCaseInfoVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.DeptType;
import cn.caijiajia.aresplus.dto.enums.aiassist.*;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateManualSubmitRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateStrategyRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateStrategySubmitRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateTypeRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistOperateManualResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistOperateStrategyResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectioncore.common.req.AgentsAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.feignclient.AiCallFeignClient;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * The type Ai assist operate service.
 */
@Slf4j
@Service
public class AiAssistOperateService {

    @Autowired
    private PlcAiAssistConfigMapper plcAiAssistConfigMapper;

    @Autowired
    private PlcAiAssistStrategyMapper plcAiAssistStrategyMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AiCallFeignClient aiCallFeignClient;

    @Autowired
    private PlcAiAssistTaskMapper plcAiAssistTaskMapper;

    @Autowired
    private PlcAiAssistConfigStrategyMapper plcAiAssistConfigStrategyMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Autowired
    private PlcHandleMapper plcHandleMapper;

    @Autowired
    private AiAssistProducer aiAssistProducer;

    @Resource(name = "aiAssistTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private PlcAiAssistStrategyConverter plcAiAssistStrategyConverter;

    @Autowired
    private ConstantConfigService constantConfigService;
    @Resource
    private SwitchConfigs switchConfigs;

    /**
     * Get queue by uid map.
     *
     * @param userId   the user id
     * @param deptType the dept type
     * @return the map
     */
    public Map<String,Object> getQueueByUid(Long userId,String deptType){
        Map<String,Object> map = new HashMap<>();
        List<String> ruleCodes = new ArrayList<>();

        if(DeptType.OUTER.getCode().equals(deptType)){
            //如果是委外 则判断plc_handle是否有记录
            String ruleCode = plcHandleMapper.selectRuleCodeByUserId(userId);
            if(StringUtils.isEmpty(ruleCode)){
                ruleCodes.addAll(plcAiAssistConfigMapper.getRuleCodesByUidOuter(userId));
            }else{
                ruleCodes.addAll(plcAiAssistConfigMapper.getRuleCodesByUidTel(userId));
            }
        }else{
            ruleCodes.addAll(plcAiAssistConfigMapper.getRuleCodesByUidTel(userId));
        }
        log.info("getRuleCodeByUid:{},result:{}",userId,ruleCodes);
        if(CollectionUtils.isEmpty(ruleCodes)){
            return map;
        }
        List<String> queueCodes = constantConfigService.getQueueRuleCodeByRules(ruleCodes).stream().map(QueueRuleCodeVo::getQueueCode).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(queueCodes)){
            return map;
        }

        Map<String, Object> queueInfoByQueueCode = plcAiAssistConfigMapper.getQueueInfoByQueueCode(queueCodes);
        if (MapUtil.isNotEmpty(queueInfoByQueueCode)) {
            map.putAll(queueInfoByQueueCode);
        }
        log.info("getQueueByUid:{},result:{}",userId,map);

        return map;
    }


    /**
     * Get opt type list.
     *
     * @param aiAssistOperateTypeRequest the ai assist operate type request
     * @return the list
     */
    public List<String> getOptType(AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        List<String> optList = new ArrayList<>();
        Map<String,Object> map = getQueueByUid(aiAssistOperateTypeRequest.getUserId(),aiAssistOperateTypeRequest.getDeptType());
        if(map.isEmpty()){
            return optList;
        }
        Long configId = (Long) map.get(Constants.AiAssistInfo.id);

        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);
        if(plcAiAssistConfig==null){
            return optList;
        }
        String mode = plcAiAssistConfig.getMode();
        optList.addAll(Arrays.asList(mode.split(",")));

        return optList;

    }


    /**
     * Manual list.
     *
     * @param aiAssistOperateTypeRequest the ai assist operate type request
     * @return the list
     */
    public List<AiAssistOperateManualResponse> manual(AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        Map<String,Object> map = getQueueByUid(aiAssistOperateTypeRequest.getUserId(),aiAssistOperateTypeRequest.getDeptType());

        if(map.isEmpty()){
            //报错
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_TYPE_ERROR_MSG);

        }
        Long configId = (Long) map.get(Constants.AiAssistInfo.id);

        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);

        checkApplyTimeAndOccurs(plcAiAssistConfig,aiAssistOperateTypeRequest.getUserId());



        List<PlcAiAssistStrategy> plcAiAssistStrategies = plcAiAssistStrategyMapper.selectByConfigId(configId);
        if(CollectionUtils.isEmpty(plcAiAssistStrategies)){
           throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_SELECT_STRATEGY_ERROR_MSG);
        }

        List<AiAssistOperateManualResponse> strategyList = new ArrayList<>();

        plcAiAssistStrategies.stream().filter(item->(item.getStatus().equals(AiAssistConfigStatusEnum.ENABLE.toString()) && item.getMode().contains(SelectCaseModeEnum.MANUAL.toString()))).forEach(item -> {
            AiAssistOperateManualResponse response = new AiAssistOperateManualResponse();
            response.setStrategyName(item.getName());
            response.setPhoneType(item.getPhoneType());
            response.setPhoneTypeName(configs.getPhoneTypeMap().get(item.getPhoneType()));
            response.setStrategyId(item.getId());
            response.setRemark(item.getRemark());
            strategyList.add(response);
        });

        if(CollectionUtils.isEmpty(plcAiAssistStrategies)){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_SELECT_STRATEGY_ERROR_MSG);
        }

        return strategyList;
    }

    /**
     * Manual submit string.
     *
     * @param aiAssistOperateManualSubmitRequest the ai assist operate manual submit request
     * @return the string
     */
    public String manualSubmit(AiAssistOperateManualSubmitRequest aiAssistOperateManualSubmitRequest){
        Map<String,Object> map = getQueueByUid(aiAssistOperateManualSubmitRequest.getUserId(),aiAssistOperateManualSubmitRequest.getDeptType());
        if(map.isEmpty()){
            //报错
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_TYPE_ERROR_MSG);

        }
        Long configId = (Long) map.get(Constants.AiAssistInfo.id);
        String queueCode = (String) map.get(Constants.AiAssistInfo.QUEUE_CODE);
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);
        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(aiAssistOperateManualSubmitRequest.getStrategyId());

        checkConfigAndStrategyStatus(plcAiAssistConfig,plcAiAssistStrategy,SelectCaseModeEnum.MANUAL.toString());

        String key = RedisLockKey.AI_ASSIST_SUBMIT+":"+aiAssistOperateManualSubmitRequest.getUserId();
        distributedLock.lock(key);

        try{
            Date now = DateUtil.date().toJdkDate();
            //判断时间和并发数
            checkApplyTimeAndOccurs(plcAiAssistConfig,aiAssistOperateManualSubmitRequest.getUserId());

            //推送任务
            String batchNo = IdUtil.fastSimpleUUID();
            AgentsAiCallTaskPushRequest taskPushRequest = new AgentsAiCallTaskPushRequest();
            taskPushRequest.setBatchNo(batchNo);
            taskPushRequest.setConcurrencyNum(plcAiAssistConfig.getOccurs());
            taskPushRequest.setTemplateCode(plcAiAssistStrategy.getTemplateCode());
            taskPushRequest.setStaffNo(aiAssistOperateManualSubmitRequest.getAgentId());
            List<AgentsAiCallTaskPushRequest.AgentsAiCallTask> agentsAiCallTaskList = new ArrayList<>();
            for(int i=0;i<aiAssistOperateManualSubmitRequest.getNumbers().size();i++){
                AgentsAiCallTaskPushRequest.AgentsAiCallTask agentsAiCallTask= new AgentsAiCallTaskPushRequest.AgentsAiCallTask();
                agentsAiCallTask.setCaseNumber(aiAssistOperateManualSubmitRequest.getNumbers().get(i));
                agentsAiCallTask.setUid(plcCaseInfoMapper.selectByCaseNumber(aiAssistOperateManualSubmitRequest.getNumbers().get(i)).getUid());
                agentsAiCallTaskList.add(agentsAiCallTask);
            }
            taskPushRequest.setAgentsAiCallTaskList(agentsAiCallTaskList);
            ResultDto resultDto = aiCallFeignClient.agentsAiCallTaskSend(taskPushRequest);
            if(resultDto.getCode().intValue()!=200){
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, String.format(ErrorResponseConstant.AI_ASSIST_OPERATE_SUBMIT_ERROR_MSG,resultDto.getMessage()));
            }
            Map<String,Object> param = new HashMap<>();
            param.put("staffNo",aiAssistOperateManualSubmitRequest.getAgentId());
            param.put("templateCode",plcAiAssistStrategy.getTemplateCode());
            param.put("occurs",plcAiAssistConfig.getOccurs());

            //保存任务
            PlcAiAssistTask plcAiAssistTask = new PlcAiAssistTask();
            plcAiAssistTask.setBizSerial(batchNo);
            plcAiAssistTask.setConfigId(configId);
            plcAiAssistTask.setQueueCode(queueCode);
            plcAiAssistTask.setStrategyId(aiAssistOperateManualSubmitRequest.getStrategyId());
            plcAiAssistTask.setMode(plcAiAssistStrategy.getMode());
            plcAiAssistTask.setCallMode(plcAiAssistStrategy.getCallMode());
            plcAiAssistTask.setExecuteNum(aiAssistOperateManualSubmitRequest.getNumbers().size());
            plcAiAssistTask.setExecuteTime(now);
            plcAiAssistTask.setTryNum(0);
            plcAiAssistTask.setExpectedTime(now);
            plcAiAssistTask.setStatus(AiAssistTaskStatusEnum.SUCCESS.toString());
            plcAiAssistTask.setOperatorId(aiAssistOperateManualSubmitRequest.getUserId());
            plcAiAssistTask.setCreatedAt(now);
            plcAiAssistTask.setUpdatedAt(now);
            plcAiAssistTask.setTaskParam(JSON.toJSONString(param));
            plcAiAssistTaskMapper.insertSelective(plcAiAssistTask);
        }finally {
            distributedLock.unlock(key);
        }

        return ErrorResponseConstant.AI_ASSIST_OPERATE_SUCCESS_MSG;
    }

    /**
     * Check config and strategy status.
     *
     * @param plcAiAssistConfig   the plc ai assist config
     * @param plcAiAssistStrategy the plc ai assist strategy
     * @param model               the model
     */
    public void checkConfigAndStrategyStatus(PlcAiAssistConfig plcAiAssistConfig,PlcAiAssistStrategy plcAiAssistStrategy,String model){
        PlcAiAssistConfigStrategyExample example = new PlcAiAssistConfigStrategyExample();
        example.createCriteria().andAiAssistConfigIdEqualTo(plcAiAssistConfig.getId()).andAiAssistStrategyIdEqualTo(plcAiAssistStrategy.getId());
        if(plcAiAssistConfigStrategyMapper.countByExample(example)==0){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_STRATEGY_ERROR_MSG);
        }
        if(AiAssistConfigStatusEnum.DISABLE.toString().equals(plcAiAssistConfig.getStatus())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_CONFIG_ERROR_MSG);
        }

        if(AiAssistConfigStatusEnum.DISABLE.toString().equals(plcAiAssistStrategy.getStatus())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_STRATEGY_ERROR_MSG);
        }
        if(!plcAiAssistConfig.getMode().contains(model)){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_STRATEGY_MODEL_ERROR_MSG);
        }

        if(!plcAiAssistStrategy.getMode().contains(model)){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_CONFIG_MODEL_ERROR_MSG);
        }

    }
    private void checkApplyTimeAndOccurs(PlcAiAssistConfig plcAiAssistConfig,Long userId){
        Date now = DateUtil.date().toJdkDate();
        //判断时间
        if(!checkTimeByNow(plcAiAssistConfig.getApplyStartTime(),plcAiAssistConfig.getApplyEndTime())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, String.format(ErrorResponseConstant.AI_ASSIST_OPERATE_TIME_ERROR_MSG,plcAiAssistConfig.getApplyStartTime(),plcAiAssistConfig.getApplyEndTime()));
        }
        //判断并发数据
        PlcAiAssistTaskExample example = new PlcAiAssistTaskExample();
        example.createCriteria().andConfigIdEqualTo(plcAiAssistConfig.getId()).andOperatorIdEqualTo(userId).
                andCreatedAtGreaterThanOrEqualTo(DateUtil.offsetHour(now,plcAiAssistConfig.getLimitHour()*-1));
        int num = plcAiAssistTaskMapper.countByExample(example);
        if(num>=Integer.parseInt(plcAiAssistConfig.getLimitNum())){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, ErrorResponseConstant.AI_ASSIST_OPERATE_LIMIT_NUM_ERROR_MSG);
        }


    }

    private boolean checkTimeByNow(String applyStartTime, String applyEndTime){
        try{
            String format = "yyyy-MM-dd HH:mm";
            String ymd = DateUtil.formatDate(DateUtil.date().toJdkDate());
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            Date startTime = sdf.parse(ymd+" "+applyStartTime);
            Date endTime = sdf.parse(ymd+" "+applyEndTime);
            return DateUtil.isIn(DateUtil.date().toJdkDate(),startTime,endTime);
        }catch (Exception e){
            log.info(e.getMessage());
        }
        return false;
    }


    private Date getTimeByNow(String callTime){
        try{
            String format = "yyyy-MM-dd HH:mm";
            String ymd = DateUtil.formatDate(DateUtil.date().toJdkDate());
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            return sdf.parse(ymd+" "+callTime);
        }catch (Exception e){
            log.info(e.getMessage());
        }
        return DateUtil.date().toJdkDate();
    }


    /**
     * Strategy list.
     *
     * @param aiAssistOperateTypeRequest the ai assist operate type request
     * @return the list
     */
    public List<AiAssistOperateManualResponse> strategy(AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        Map<String,Object> map = getQueueByUid(aiAssistOperateTypeRequest.getUserId(),aiAssistOperateTypeRequest.getDeptType());
        if(map.isEmpty()){
            //报错
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_TYPE_ERROR_MSG);

        }
        Long configId = (Long) map.get(Constants.AiAssistInfo.id);
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);

        checkApplyTimeAndOccurs(plcAiAssistConfig,aiAssistOperateTypeRequest.getUserId());


        List<PlcAiAssistStrategy> plcAiAssistStrategies = plcAiAssistStrategyMapper.selectByConfigId(configId);
        if(CollectionUtils.isEmpty(plcAiAssistStrategies)){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_SELECT_STRATEGY_ERROR_MSG);
        }

        List<AiAssistOperateManualResponse> strategyList = new ArrayList<>();

        plcAiAssistStrategies.stream().filter(item->(item.getStatus().equals(AiAssistConfigStatusEnum.ENABLE.toString()) && item.getMode().contains(SelectCaseModeEnum.STRATEGY.toString()))).forEach(item -> {
            AiAssistOperateManualResponse response = new AiAssistOperateManualResponse();
            response.setStrategyName(item.getName());
            response.setPhoneType(item.getPhoneType());
            response.setPhoneTypeName(configs.getPhoneTypeMap().get(item.getPhoneType()));
            response.setStrategyId(item.getId());
            response.setRemark(item.getRemark());
            if(AiAssistCallModeEnum.TMG.toString().equals(item.getCallMode())){
                if(checkTimeByNow(Constants.AiAssistInfo.DEFAULT_APPLY_TIME,item.getCallTime())){
                    response.setCallTime(item.getCallTime());
                    strategyList.add(response);
                }
            }else{
                strategyList.add(response);
            }

        });

        if(CollectionUtils.isEmpty(plcAiAssistStrategies)){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_SELECT_STRATEGY_ERROR_MSG);
        }

        return strategyList;
    }


    /**
     * Strategy try list.
     *
     * @param aiAssistOperateStrategyRequest the ai assist operate strategy request
     * @return the list
     */
    public List<AiAssistOperateStrategyResponse> strategyTry(AiAssistOperateStrategyRequest aiAssistOperateStrategyRequest){
        Map<String,Object> map = getQueueByUid(aiAssistOperateStrategyRequest.getUserId(),aiAssistOperateStrategyRequest.getDeptType());
        if(map.isEmpty()){
            //报错
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_TYPE_ERROR_MSG);

        }

        Long configId = (Long) map.get(Constants.AiAssistInfo.id);
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);

        checkApplyTimeAndOccurs(plcAiAssistConfig,aiAssistOperateStrategyRequest.getUserId());
        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(aiAssistOperateStrategyRequest.getStrategyId());
        checkConfigAndStrategyStatus(plcAiAssistConfig,plcAiAssistStrategy,SelectCaseModeEnum.STRATEGY.toString());

        //获取案件信息
        List<AiAssistCaseInfoVo> aiAssistCaseInfoVoList = plcCaseInfoMapper.findAiAssistCaseInfoByUserId(aiAssistOperateStrategyRequest.getUserId());

        AiAssistTaskParamBo aiAssistTaskParamBo = new AiAssistTaskParamBo();
        aiAssistTaskParamBo.setPhoneType(plcAiAssistStrategy.getPhoneType());
        aiAssistTaskParamBo.setHengineCode(plcAiAssistStrategy.getHengineCode());
        return filterAiAssistOperateStrategy(aiAssistCaseInfoVoList,aiAssistTaskParamBo);
    }


    /**
     * Runbizflow boolean.
     *
     * @param uid         the uid
     * @param phoneType   the phone type
     * @param hengineCode the hengine code
     * @return the boolean
     */
    public boolean runbizflow(String uid,String phoneType,String hengineCode){
        try{
            // 请求参数
            QueryLatestForm queryLatestForm = new QueryLatestForm();
            queryLatestForm.setQuerySystem(Constants.AiAssistInfo.SYSTEM_NAME);
            queryLatestForm.setUseScene(Constants.AiAssistInfo.USE_SCENE);
            queryLatestForm.setUids(Collections.singletonList(uid));
            Map<String, List<ConstactResponse>> listMap = customerContactFeignClientProxy.queryLatest(queryLatestForm);
            String mobile=null;
            List<ConstactResponse> phoneList=new ArrayList<>();
            for (Map.Entry<String, List<ConstactResponse>> uids : listMap.entrySet()) {
                if(!CollectionUtils.isEmpty(uids.getValue())){
                    phoneList.addAll(uids.getValue());
                }
            }
            List<ConstactResponse> registerList = phoneList.stream().filter(constactResponse -> phoneType.equals(constactResponse.getPhoneType())).collect(Collectors.toList());
            if(!CollectionUtils.isEmpty(registerList)){
                mobile=registerList.get(0).getPhone();
            }
            if(StringUtils.isEmpty(mobile)){
                log.warn("runbizflow mobile is null,uid:{}",uid);
                return false;
            }
            RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
            runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
            runBizFlowReq.setBizKey(configs.getAiAssistBizKey());
            runBizFlowReq.setUid(uid);
            Map<String, Object> fact = Maps.newHashMap();
            fact.put(Constants.AiAssistInfo.FACT_UID, uid);
            fact.put(Constants.AiAssistInfo.FACT_HENGINE_CODE, hengineCode);
            fact.put(Constants.AiAssistInfo.FACT_PHONE, mobile);
            runBizFlowReq.setFacts(fact);
            runBizFlowReq.setTenant(Constants.AiAssistInfo.DEFAULT_TENANT_CODE);
            RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
            return AiAssistStrategyStatusEnum.Y.name().equals(runBizFlowResp.getFacts().get(Constants.AiAssistInfo.IS_ALLOW_CALL).toString());
        }catch (Exception e){
            log.warn("runbizflow error,uid:{}",uid,e);
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_BIZFLOW_ERROR_MSG);
        }

    }


    /**
     * Strategy submit string.
     *
     * @param aiAssistOperateStrategySubmitRequest the ai assist operate strategy submit request
     * @return the string
     */
    public String strategySubmit(AiAssistOperateStrategySubmitRequest aiAssistOperateStrategySubmitRequest){
        Map<String,Object> map = getQueueByUid(aiAssistOperateStrategySubmitRequest.getUserId(),aiAssistOperateStrategySubmitRequest.getDeptType());
        if(map.isEmpty()){
            //报错
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_TYPE_ERROR_MSG);

        }
        Long configId = (Long) map.get(Constants.AiAssistInfo.id);
        String queueCode = (String) map.get(Constants.AiAssistInfo.QUEUE_CODE);
        PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(configId);
        PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(aiAssistOperateStrategySubmitRequest.getStrategyId());

        if(AiAssistCallModeEnum.TMG.toString().equals(plcAiAssistStrategy.getCallMode())){
            if(!checkTimeByNow(Constants.AiAssistInfo.DEFAULT_APPLY_TIME,plcAiAssistStrategy.getCallTime())){

                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, String.format(ErrorResponseConstant.AI_ASSIST_OPERATE_CALL_TIME_ERROR_MSG,plcAiAssistStrategy.getCallTime()));
            }
        }
        checkConfigAndStrategyStatus(plcAiAssistConfig,plcAiAssistStrategy,SelectCaseModeEnum.STRATEGY.toString());

        String key = RedisLockKey.AI_ASSIST_SUBMIT+":"+aiAssistOperateStrategySubmitRequest.getUserId();

        distributedLock.lock(key);

        try{
            Date now = DateUtil.date().toJdkDate();
            //判断时间和并发数
            checkApplyTimeAndOccurs(plcAiAssistConfig,aiAssistOperateStrategySubmitRequest.getUserId());

            //推送任务
            String batchNo = IdUtil.fastSimpleUUID();

            AiAssistTaskParamBo aiAssistTaskParamBo = new AiAssistTaskParamBo();
            aiAssistTaskParamBo.setStaffNo(aiAssistOperateStrategySubmitRequest.getAgentId());
            aiAssistTaskParamBo.setTemplateCode(plcAiAssistStrategy.getTemplateCode());
            aiAssistTaskParamBo.setHengineCode(plcAiAssistStrategy.getHengineCode());
            aiAssistTaskParamBo.setOccurs(plcAiAssistConfig.getOccurs());
            aiAssistTaskParamBo.setPhoneType(plcAiAssistStrategy.getPhoneType());

            //保存任务
            PlcAiAssistTask plcAiAssistTask = new PlcAiAssistTask();
            plcAiAssistTask.setBizSerial(batchNo);
            plcAiAssistTask.setConfigId(configId);
            plcAiAssistTask.setQueueCode(queueCode);
            plcAiAssistTask.setStrategyId(aiAssistOperateStrategySubmitRequest.getStrategyId());
            plcAiAssistTask.setMode(plcAiAssistStrategy.getMode());
            plcAiAssistTask.setCallMode(plcAiAssistStrategy.getCallMode());
            plcAiAssistTask.setExecuteNum(0);
            plcAiAssistTask.setExecuteTime(now);
            plcAiAssistTask.setTryNum(0);
            plcAiAssistTask.setExpectedTime(now);
            if(AiAssistCallModeEnum.TMG.toString().equals(plcAiAssistStrategy.getCallMode())){
                plcAiAssistTask.setExpectedTime(getTimeByNow(plcAiAssistStrategy.getCallTime()));
            }
            plcAiAssistTask.setStatus(AiAssistTaskStatusEnum.INIT.toString());
            plcAiAssistTask.setOperatorId(aiAssistOperateStrategySubmitRequest.getUserId());
            plcAiAssistTask.setCreatedAt(now);
            plcAiAssistTask.setUpdatedAt(now);
            plcAiAssistTask.setTaskParam(JSON.toJSONString(aiAssistTaskParamBo));
            plcAiAssistTaskMapper.insertSelective(plcAiAssistTask);
        }finally {
            distributedLock.unlock(key);
        }
        if(AiAssistCallModeEnum.TMG.toString().equals(plcAiAssistStrategy.getCallMode())){
            return String.format(ErrorResponseConstant.AI_ASSIST_OPERATE_TMG_SUCCESS_MSG,plcAiAssistStrategy.getCallTime());
        }else{
            return ErrorResponseConstant.AI_ASSIST_OPERATE_SUCCESS_MSG;
        }



    }


    /**
     * Task distribute.
     *
     * @param type the type
     */
    public void taskDistribute(String type){
        int num = configs.getAiAssistExecuteNum();
        PlcAiAssistTaskExample example = new PlcAiAssistTaskExample();
        if(AiAssistCallModeEnum.TMG.toString().equals(type)){
            example.createCriteria().andCallModeEqualTo(type)
                    .andStatusEqualTo(AiAssistTaskStatusEnum.INIT.toString()).andExpectedTimeLessThan(DateUtil.date().toJdkDate()).andUpdatedAtGreaterThan(DateUtil.beginOfDay(DateUtil.date().toJdkDate()));
        }else if(AiAssistTaskStatusEnum.FAIL.toString().equals(type)){
            int failNum = configs.getAiAssistExecuteFailNum();
            example.createCriteria().andTryNumLessThan(failNum).andStatusEqualTo(AiAssistTaskStatusEnum.FAIL.toString()).andUpdatedAtGreaterThan(DateUtil.beginOfDay(DateUtil.date().toJdkDate()));
        }else if(AiAssistCallModeEnum.STAT.toString().equals(type)){
            example.createCriteria().andCallModeEqualTo(type).andStatusEqualTo(AiAssistTaskStatusEnum.INIT.toString()).andUpdatedAtGreaterThan(DateUtil.beginOfDay(DateUtil.date().toJdkDate()));
        }else{
            return;
        }
        example.setOrderByClause(" updated_at asc limit "+num);

        List<PlcAiAssistTask> list=plcAiAssistTaskMapper.selectByExample(example);

        list.parallelStream().forEach(plcAiAssistTask -> {
            //判断配置和策略状态
            PlcAiAssistConfig plcAiAssistConfig = plcAiAssistConfigMapper.selectByPrimaryKey(plcAiAssistTask.getConfigId());
            PlcAiAssistStrategy plcAiAssistStrategy = plcAiAssistStrategyMapper.selectByPrimaryKey(plcAiAssistTask.getStrategyId());
            String status = AiAssistTaskStatusEnum.RUNNING.toString();
            PlcAiAssistTask update = new PlcAiAssistTask();

            if(plcAiAssistConfig==null||plcAiAssistStrategy==null||
                    AiAssistConfigStatusEnum.DISABLE.toString().equals(plcAiAssistConfig.getStatus())||
                    AiAssistConfigStatusEnum.DISABLE.toString().equals(plcAiAssistStrategy.getStatus())){
                status=AiAssistTaskStatusEnum.CANCEL.toString();
                update.setFailReason("策略或者配置无效");
                update.setExecuteTime(DateUtil.date().toJdkDate());
            }

            update.setStatus(status);
            update.setId(plcAiAssistTask.getId());
            plcAiAssistTaskMapper.updateByPrimaryKeySelective(update);

            if(AiAssistTaskStatusEnum.RUNNING.toString().equals(status)){
                Map<String,Object> map = new HashMap<>();
                map.put("id",plcAiAssistTask.getId());
                //发消息
                aiAssistProducer.sendMsg(map);
            }
        });


    }


    /**
     * Task execute.
     *
     * @param id the id
     */
    public void taskExecute(Long id){

        PlcAiAssistTask plcAiAssistTask = plcAiAssistTaskMapper.selectByPrimaryKey(id);
        if(!AiAssistTaskStatusEnum.RUNNING.toString().equals(plcAiAssistTask.getStatus())){
            return ;
        }

        try{
            //获取案件信息
            List<AiAssistCaseInfoVo> aiAssistCaseInfoVoList = plcCaseInfoMapper.findAiAssistCaseInfoByUserId(plcAiAssistTask.getOperatorId());


            AiAssistTaskParamBo aiAssistTaskParamBo = JSONObject.parseObject(plcAiAssistTask.getTaskParam(),AiAssistTaskParamBo.class);
            List<AiAssistOperateStrategyResponse> responseList = filterAiAssistOperateStrategy(aiAssistCaseInfoVoList,aiAssistTaskParamBo);
            //推送任务
            String batchNo = plcAiAssistTask.getBizSerial();
            AgentsAiCallTaskPushRequest taskPushRequest = new AgentsAiCallTaskPushRequest();
            taskPushRequest.setBatchNo(batchNo);
            taskPushRequest.setConcurrencyNum(aiAssistTaskParamBo.getOccurs());
            taskPushRequest.setTemplateCode(aiAssistTaskParamBo.getTemplateCode());
            taskPushRequest.setStaffNo(aiAssistTaskParamBo.getStaffNo());
            List<AgentsAiCallTaskPushRequest.AgentsAiCallTask> agentsAiCallTaskList = new ArrayList<>();
            for(int i=0;i<responseList.size();i++){
                AgentsAiCallTaskPushRequest.AgentsAiCallTask agentsAiCallTask= new AgentsAiCallTaskPushRequest.AgentsAiCallTask();
                agentsAiCallTask.setCaseNumber(responseList.get(i).getCaseNumber());
                agentsAiCallTask.setUid(responseList.get(i).getUid());
                agentsAiCallTaskList.add(agentsAiCallTask);
            }
            taskPushRequest.setAgentsAiCallTaskList(agentsAiCallTaskList);
            ResultDto resultDto = aiCallFeignClient.agentsAiCallTaskSend(taskPushRequest);
            if(resultDto.getCode().intValue()!=200){
                throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE, resultDto.getMessage());
            }

            PlcAiAssistTask updateTask = new PlcAiAssistTask();
            updateTask.setStatus(AiAssistTaskStatusEnum.SUCCESS.toString());
            updateTask.setExecuteTime(DateUtil.date().toJdkDate());
            updateTask.setExecuteNum(responseList.size());
            updateTask.setId(plcAiAssistTask.getId());
            plcAiAssistTaskMapper.updateByPrimaryKeySelective(updateTask);
            if(AiAssistCallModeEnum.TMG.toString().equals(plcAiAssistTask.getCallMode())){
                Map<String,Object> map = new HashMap<>();
                map.put("uid",plcAiAssistTask.getOperatorId());
                map.put("msgType",Constants.AiAssistInfo.AI_ASSIST_CALL_NOTICE);
                map.put("msg","AI辅助任务发起\"成功\",案件量"+responseList.size()+"条!");
                map.put("status","success");
                //发消息
                aiAssistProducer.sendAresNoticeMsg(map);
            }
        }catch (Exception e){
            log.warn("taskExecute error,plcAiAssistTask:{}",plcAiAssistTask,e);

            PlcAiAssistTask updateTask = new PlcAiAssistTask();
            updateTask.setStatus(AiAssistTaskStatusEnum.FAIL.toString());
            updateTask.setExecuteTime(DateUtil.date().toJdkDate());
            updateTask.setId(plcAiAssistTask.getId());
            updateTask.setTryNum(plcAiAssistTask.getTryNum()+1);
            updateTask.setFailReason("推送异常");
            plcAiAssistTaskMapper.updateByPrimaryKeySelective(updateTask);

            Map<String,Object> map = new HashMap<>();
            map.put("uid",plcAiAssistTask.getOperatorId());
            map.put("msgType",Constants.AiAssistInfo.AI_ASSIST_CALL_NOTICE);
            map.put("msg","AI辅助任务发起\"失败\"");
            map.put("status","fail");
            //发消息
            aiAssistProducer.sendAresNoticeMsg(map);
        }
    }

    /**
     * Set ai assist operate strategy status.
     *
     * @param response            the response
     * @param aiAssistTaskParamBo the ai assist task param bo
     * @param latch               the latch
     */
    public void setAiAssistOperateStrategyStatus(AiAssistOperateStrategyResponse response,AiAssistTaskParamBo aiAssistTaskParamBo,CountDownLatch latch){
        try{
            boolean bool = runbizflow(response.getUid(),aiAssistTaskParamBo.getPhoneType(),aiAssistTaskParamBo.getHengineCode());
            String status = bool? AiAssistStrategyStatusEnum.Y.name():AiAssistStrategyStatusEnum.N.name();
            response.setStatus(status);
        }catch (Exception e){
            response.setStatus(AiAssistStrategyStatusEnum.E.name());
        }finally {
            latch.countDown();
        }
    }

    /**
     * Filter ai assist operate strategy list.
     *
     * @param aiAssistCaseInfoVoList the ai assist case info vo list
     * @param aiAssistTaskParamBo    the ai assist task param bo
     * @return the list
     */
    public List<AiAssistOperateStrategyResponse> filterAiAssistOperateStrategy(List<AiAssistCaseInfoVo> aiAssistCaseInfoVoList,AiAssistTaskParamBo aiAssistTaskParamBo){
        List<AiAssistOperateStrategyResponse> responseList =plcAiAssistStrategyConverter.aiAssistCaseInfoVos2Responses(aiAssistCaseInfoVoList);
        CountDownLatch latch = new CountDownLatch(responseList.size());
        responseList.forEach(item->threadPoolTaskExecutor.execute(()->setAiAssistOperateStrategyStatus(item,aiAssistTaskParamBo,latch)));
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_BIZFLOW_ERROR_MSG);
        }
        if(responseList.stream().filter(item->AiAssistStrategyStatusEnum.E.name().equals(item.getStatus())).count()>0){
            throw new CjjClientException(ErrorResponseConstant.AI_ASSIST_OPERATE_ERROR_CODE,ErrorResponseConstant.AI_ASSIST_OPERATE_BIZFLOW_ERROR_MSG);
        }
        return responseList.stream().filter(item->AiAssistStrategyStatusEnum.Y.name().equals(item.getStatus())).collect(Collectors.toList());


    }
}
