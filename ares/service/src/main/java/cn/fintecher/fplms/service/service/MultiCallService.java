package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.callcenterssg.common.dto.ResultDto;
import cn.caijiajia.callcenterssg.common.req.SsgCallRequestReq;
import cn.caijiajia.callcenterssg.common.req.SsgCustomerInfo;
import cn.caijiajia.callcenterssg.common.resp.SsgCallCreateResp;
import cn.caijiajia.callcenterssg.feignclient.SsgFeignClient;
import cn.caijiajia.collectionbase.bo.ContactDisplayBo;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.collectionbase.enums.NumberStrategyResultStatus;
import cn.caijiajia.collectionbase.resp.MultiCallPersonalResp;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.common.bo.MultiCallPersonalBo;
import cn.fintecher.fplms.common.bo.MultiCallPhoneInfoBo;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.PersonalContactResponse;
import cn.fintecher.fplms.service.model.response.PlcMultiCallInfoResponse;
import cn.fintecher.fplms.service.model.response.PlcMultiCallStatusResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.MultiCallStatusEnum;
import cn.fintecher.fplms.service.service.enums.MultiCallTaskStatusEnum;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.fintecher.fplms.service.utils.ThreadLocalUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.enums.OutboundSceneEnum.MULTI_CALL;

/**
 * The type Multi call service.
 */
@Service
@Slf4j
public class MultiCallService {

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private RoleRepository repository;

    @Autowired
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Value(value = "${ares.yixun.creatMultCallUrl}")
    private String creatMultCallUrl;

    @Value(value = "${ares.yixun.deleteMultCallUrl}")
    private String deleteMultCallUrl;

    @Value(value = "${ares.yixun.startMultCallUrl}")
    private String startMultCallUrl;

    @Value(value = "${ares.yixun.stopMultCallUrl}")
    private String stopMultCallUrl;

//    @Value(value = "${ares.yixun.updateMultCallUrl}")
//    private String updateMultCallUrl;

    @Value(value = "${ares.yixun.baseUrl}")
    private String baseUrl;

    @Autowired
    private CallAssistService callAssistService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private PhoneEventService phoneEventService;

    @Autowired
    private PhoneCircuitService phoneCircuitService;

    @Resource(name = "phoneCircuitCountTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Autowired
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Configs configs;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PlcMultiCallTaskRepository plcMultiCallTaskRepository;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Resource(name = "callAssisTaskExecutor")
    private ThreadPoolTaskExecutor callAssisTaskExecutor;
    @Resource(name = "numberStrategyExecutor")
    private ThreadPoolTaskExecutor numberStrategyExecutor;
    @Resource(name = "newCallAssisTaskExecutor")
    private ThreadPoolTaskExecutor newCallAssisTaskExecutor;
    @Autowired
    private PlcCallRecordServer plcCallRecordServer;
    @Resource
    private ConstantConfigService constantConfigService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private PlcNumberStrategyResultRepository plcNumberStrategyResultRepository;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private SsgFeignClient ssgFeignClient;

    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;

    /**
     * Find personal phone plc multi call info response.
     *
     * @param personalPhoneRequest the personal phone request
     * @param userModel            the user model
     * @return the plc multi call info response
     */
    public PlcMultiCallInfoResponse findPersonalPhone(PersonalPhoneRequest personalPhoneRequest, UserModel userModel) {
        String lockKey = DistributedLockConstant.MULTICALL_FIND_PERSONAL_PHONE+userModel.getUserId();
        boolean isAppend = false;
        log.info("findPersonalPhone:personalPhoneRequest,agentType:{}", userModel.getAgentType());
        try{
            //获取锁
            boolean isLock = distributedLock.tryLock(lockKey);
            //后台生成campaignName
            String campaignName = IdUtil.fastSimpleUUID();
            personalPhoneRequest.setCampaignName(campaignName);
            if (!isLock) {
                //获取锁失败
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一键外呼获取锁失败，请重新发起！");
            }
            //获取坐席最近一条外呼任务
            PlcMultiCallTask plcMultiCallTaskInfo = plcMultiCallTaskRepository.findByOperatorId(userModel.getUserId());
            if(plcMultiCallTaskInfo!=null ){
                log.info("findPersonalPhone:plcMultiCallTaskInfo.bussinessNo:{}", plcMultiCallTaskInfo.getBusinessNo());
                if (Arrays.asList(MultiCallTaskStatusEnum.PAUSED.name(),MultiCallTaskStatusEnum.RUNNING.name()).contains(plcMultiCallTaskInfo.getStatus())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前任务未完成，请稍后发起！");
                }
                if(MultiCallTaskStatusEnum.INIT.name().equals(plcMultiCallTaskInfo.getStatus())){
                    if (!plcMultiCallTaskInfo.getTelService().equals(userModel.getAgentType())) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "话务商不同，追加失败，请结束任务重新发起");
                    }
                    isAppend=true;
                    //如果是追加则把原来的编号进行复制
                    personalPhoneRequest.setCampaignName(plcMultiCallTaskInfo.getBusinessNo());
                }
            }
            //不是追加则添加信息
            if(!isAppend){
                PlcMultiCallTask plcMultiCallTask = new PlcMultiCallTask();
                plcMultiCallTask.setBusinessNo(personalPhoneRequest.getCampaignName());
                plcMultiCallTask.setTelService(personalPhoneRequest.getTelService());
                plcMultiCallTask.setOperatorId(userModel.getUserId());
                plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.INIT.name());
                plcMultiCallTask.setCircuitType(personalPhoneRequest.getCircuitType());
                // 3.查询并发设置
                String multiCallConcNo = getMultiCallConcNo(userModel);
                try{
                    // 调用策略引擎获取坐席并发数，传入完整请求参数（含案件和经办人信息）
                    String concNo = this.getMultiConcurrencyNum(userModel, personalPhoneRequest);
                    if(StringUtils.isNotBlank(concNo)&&!"null".equals(concNo)){
                        multiCallConcNo=Integer.parseInt(concNo)+"";
                    }
                }catch (Exception e){
                    log.warn("一键外呼查询坐席并发数失败，使用默认并发数，异常信息",e);
                }
                if("0".equals(multiCallConcNo)){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "并发数为0，请重新提交");
                }
                plcMultiCallTask.setConcurrent(Integer.parseInt(multiCallConcNo));
                plcMultiCallTaskRepository.save(plcMultiCallTask);
            }else{
                //任务的并发数大于1 ，且新追加名单的线路类型为”云电话“时，后端校验不通过本次名单追加
                if(plcMultiCallTaskInfo.getConcurrent()!=1&&CircuitTypeEnum.SIM.getCode().equals(personalPhoneRequest.getCircuitType())){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务并发数大于1时，不能追加云电话线路的名单！");
                }
            }
            PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByBusinessNo(personalPhoneRequest.getCampaignName());
            List<String> caseNumbers = personalPhoneRequest.getCaseNumbers();
            List<String> contactTypes = personalPhoneRequest.getContactTypes();
            // 1.根据请求来的客户号和号码类型查询需要外呼的号码
            List<MultiCallPhoneInfoBo> personalContacts = newListMultiCallPhoneInfo(caseNumbers, contactTypes, userModel);
            log.info("一键外呼根据请求来的客户号和号码类型查询需要外呼的号码数量：{}", personalContacts.size());
            // 2.外呼频次控制
            personalContacts = callOutFrequencyControl(personalContacts, userModel.getUserName(),personalPhoneRequest.getCircuitType(), plcMultiCallTask.getTelService());
            log.info("一键外呼外呼频次控制后号码数量：{}", personalContacts.size());
            if(CollectionUtils.isEmpty(personalContacts)&&!isAppend){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一键外呼查询联系人为空");
            }
            List<PlcMultiCallStatus> sourceList = new ArrayList<>();
            if(isAppend){
                sourceList.addAll(plcMultiCallStatusRepository.findByBatchNoList(plcMultiCallTask.getBusinessNo()));
                if(sourceList.size()>=configs.getMultiCallLimitNum()){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一键外呼追加名单已达上限,无法追加");
                }
            }
            //获取已存在的号码
            Map<String,String> contactMap = new HashMap<>();
            sourceList.forEach(plcMultiCallStatus -> contactMap.put(plcMultiCallStatus.getContValue()+plcMultiCallStatus.getCircuitType(),"1"));

            //保存联系人
            List<PlcMultiCallStatus> plcMultiCallStatusList = new ArrayList<>();
            PlcMultiCallStatus plcMultiCallStatus = null;
            for (MultiCallPhoneInfoBo contact : personalContacts) {
                //过滤重复的联系人和线路
                log.info("过滤重复的联系人和线路：{}",contact.getContValue());
                if(StringUtils.isBlank(contactMap.get(contact.getContValue()+personalPhoneRequest.getCircuitType()))){
                    plcMultiCallStatus = new PlcMultiCallStatus();
                    plcMultiCallStatus.setCreatedId(userModel.getUserId());
                    plcMultiCallStatus.setCreatedAt(new Date());
                    plcMultiCallStatus.setUpdatedAt(new Date());
                    plcMultiCallStatus.setCaseNumber(contact.getCaseNumber());
                    plcMultiCallStatus.setContValue(contact.getContValue());
                    plcMultiCallStatus.setCodeStatus("-1");
                    plcMultiCallStatus.setBatchNum(plcMultiCallTask.getBusinessNo());
                    plcMultiCallStatus.setContId(contact.getId());
                    plcMultiCallStatus.setCallId(contact.getCallId());
                    plcMultiCallStatus.setCallStatus(MultiCallStatusEnum.PENDING.getCode());
                    plcMultiCallStatus.setCircuitScene(contact.getBusinessCode());
                    plcMultiCallStatus.setCircuitType(personalPhoneRequest.getCircuitType());
                    plcMultiCallStatus.setCircuitPrefix(contact.getPhoneCircuitPrefix());
                    plcMultiCallStatus.setCallingNumber(contact.getCallingNumber());
                    plcMultiCallStatusList.add(plcMultiCallStatus);
                }
            }
            //保存一键外呼任务明细
            if(!CollectionUtils.isEmpty(plcMultiCallStatusList)){
                plcMultiCallStatusRepository.saveAll(plcMultiCallStatusList);
                log.info("一键外呼保存联系人个数：{}", plcMultiCallStatusList.size());
            }
            //立即执行
            if(personalPhoneRequest.getDialImmediately()){
                isAppend=true;
                JSONObject jsonObject = modifyMulti(plcMultiCallTask.getBusinessNo(), "4",userModel);
                if(jsonObject==null||jsonObject.getInteger("result")==null||jsonObject.getInteger("result")!=0){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一键外呼创建任务失败");
                }
            }
            return findTaskPhoneStatus(userModel);
        }catch (Exception e){
            //创建任务失败
            if(!isAppend){
                plcMultiCallTaskRepository.updatePlcMultiCallTaskStatus(MultiCallTaskStatusEnum.FAIL.name(),personalPhoneRequest.getCampaignName());
            }
            throw e;
        }finally {
            //释放锁
            distributedLock.unlock(lockKey);
        }

    }


    /**
     * 获取多并发数量
     * 该方法用于根据用户模型、电话服务、联系类型列表和电路类型来确定多并发数量
     * 主要用于在特定的电路类型下，根据用户的配置和需求，计算出可以同时处理的请求数量
     *
     * @param userModel 用户模型，包含用户的相关信息和配置
     * @param personalPhoneRequest req
     * @return 返回一个字符串，表示计算出的多并发数量
     */
    public String getMultiConcurrencyNum(UserModel userModel, PersonalPhoneRequest personalPhoneRequest) {
        // 从请求参数中提取电话服务类型、联系人类型列表和电路类型
        String telService = personalPhoneRequest.getTelService();
        List<String> contactTypes = personalPhoneRequest.getContactTypes();
        String circuitType = personalPhoneRequest.getCircuitType();
        // 组装
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
        runBizFlowReq.setBizKey(configs.getAresMultiConcurrencyNumKey());
        runBizFlowReq.setUid(userModel.getUid()==null?UUID.randomUUID().toString():userModel.getUid());
        Map<String, Object> fact = Maps.newHashMap();
        // 案件
        List<String> caseNumbers = personalPhoneRequest.getCaseNumbers();
        String caseNumber = caseNumbers.get(0);
        String uid = caseInfoRepository.findUidByCaseNumber(caseNumber);
        fact.put("caseNumber", caseNumber);
        fact.put("uid", uid);
        // 经办
        fact.put("operatorId", userModel.getUserId());
        // 透传催收操作员用户名
        fact.put(Constants.CUISHOU_OPERATOR, userModel.getUserName());
        String callScenes = "-1";
        if(CallServiceType.GENESYS.getCode().equals(telService)){
            callScenes = "0";
        }else if(CallServiceType.AOCHUANG.getCode().equals(telService)){
            callScenes="1";
        }else if(CallServiceType.HECC.getCode().equals(telService)) {
            callScenes="2";
        }
        fact.put(Constants.MULTI_CALL_SCENES, callScenes);
        fact.put(Constants.PHONE_TYPE_LIST, JSON.toJSONString(contactTypes));
        User user = userRepository.findByUserNameAndIsDel(userModel.getUserName(), 1);
        fact.put(Constants.WORK_PLACE, user==null?null:user.getJobMarket());
        fact.put("multiCall_line",circuitType);
        runBizFlowReq.setFacts(fact);
        // 调用策略引擎获取并发数配置
        runBizFlowReq.setTenant(userModel.getSelectTenantCode());
        RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        // 从返回结果中提取多并发数量
        Map<String, Object> factsMap = runBizFlowResp.getFacts();
        return String.valueOf(factsMap.get(Constants.MULTI_CALL_CONCT));

    }

    /**
     * Update multi call status.
     *
     * @param multiCallUpdateRequest the multi call update request
     */
    public void updateMultiCallStatus(MultiCallUpdateRequest multiCallUpdateRequest) {
        String phonePrefix=multiCallUpdateRequest.getCallNumber().substring(0, 4);
        String callNumber = StringUtils.substringAfter(multiCallUpdateRequest.getCallNumber(),phonePrefix);
        log.info("电话号码转换为:{}", callNumber);
        PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCampaignIdAndCallId(multiCallUpdateRequest.getBatchRequestId(), multiCallUpdateRequest.getCallId());
        if (plcMultiCallStatus == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务不存在，请检查！");
        }
        plcMultiCallStatus.setUpdatedAt(new Date());
        plcMultiCallStatus.setCodeStatus(multiCallUpdateRequest.getCodeStatus());
        if(Arrays.asList("0","1","2").contains(multiCallUpdateRequest.getCodeStatus())){
            plcMultiCallStatus.setCallStatus("1");
        }else if("3".equals(multiCallUpdateRequest.getCodeStatus())){
            plcMultiCallStatus.setCallStatus("2");
        }
        plcMultiCallStatusRepository.save(plcMultiCallStatus);

        PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusRepository.findByCampaignIdPending(multiCallUpdateRequest.getBatchRequestId());
        if(plcMultiCallStatusPending==null){
            PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByCampaignId(multiCallUpdateRequest.getBatchRequestId());
            if(plcMultiCallTask!=null&& !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())){
                plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                plcMultiCallTaskRepository.save(plcMultiCallTask);
            }
        }

        // 保存电话次数
        PhoneEventReq phoneEventReq = PhoneEventReq.builder()
                .phone(callNumber)
                .caseNumber(plcMultiCallStatus.getCaseNumber())
                .bizSerial(multiCallUpdateRequest.getBatchRequestId() + "_" + plcMultiCallStatus.getCaseNumber() + "_" + callNumber)
                .build();
        if (StringUtils.equalsAny(multiCallUpdateRequest.getCodeStatus(), "0", "2")) {
            phoneEventReq.setEventType("0".equals(multiCallUpdateRequest.getCodeStatus()) ? "EVENT_DIALING" : "EVENT_ESTABLISHED");
            phoneEventService.save(phoneEventReq);
        }

        log.info("亿讯回调同步拨打中电话状态接口:{}", multiCallUpdateRequest);
        if (StringUtils.isEmpty(multiCallUpdateRequest.getCallId())) {
            log.info("亿讯回调同步拨打中电话状态接口-callId为空:{}", multiCallUpdateRequest);
        } else {
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(multiCallUpdateRequest.getCallId());

            if (null == plcCallRecord) {
                if(multiCallUpdateRequest.getCodeStatus().equals("0")){
                    PersonalContact contact;
                    if(multiCallUpdateRequest.getContId()!=null){
                        Optional<PersonalContact> optional= personalContactRepository.findById(multiCallUpdateRequest.getContId());
                        if(optional.isPresent()){
                            contact=optional.get();
                        }else{
                            log.info("亿讯回调同步拨打中电话状态接口-case_number:{},contId:{},没找到对应的联系人", plcMultiCallStatus.getCaseNumber(),multiCallUpdateRequest.getContId());
                            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没找到对应的联系人！");
                        }
                    }else{
                        List<PersonalContact> byCaseNumberAndContValue = personalContactRepository.findByCaseNumberAndContValue(plcMultiCallStatus.getCaseNumber(), plcMultiCallStatus.getContValue());
                        if(CollectionUtils.isEmpty(byCaseNumberAndContValue)){
                            log.info("亿讯回调同步拨打中电话状态接口-case_number:{},ContValue:{},没找到对应的联系人", plcMultiCallStatus.getCaseNumber(),plcMultiCallStatus.getContValue());
                            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没找到对应的联系人！");
                        }
                        contact = byCaseNumberAndContValue.get(0);
                    }



                    // 新增电话流水 --亿讯回调时需要callId
                    plcCallRecord = new PlcCallRecord();
                    plcCallRecord.setTelService(CallServiceType.GENESYS.getCode());
                    plcCallRecord.setCallId(multiCallUpdateRequest.getCallId());
                    //客户号
                    plcCallRecord.setCaseNumber(multiCallUpdateRequest.getCaseNumber());

                    //查询坐席分机
                    BooleanBuilder builder=new BooleanBuilder();
                    QPlcUserAgentRecord qPlcUserAgentRecord=QPlcUserAgentRecord.plcUserAgentRecord;
                    builder.and(qPlcUserAgentRecord.userId.eq(plcMultiCallStatus.getCreatedId()));
                    builder.and(qPlcUserAgentRecord.deleteStatus.eq("0"));
                    Optional<PlcUserAgentRecord> one = plcUserAgentRecordRepository.findOne(builder);
                    if (one.isPresent()) {
                        PlcUserAgentRecord plcUserAgentRecord = one.get();
                        //坐席工号
                        plcCallRecord.setAgentId(plcUserAgentRecord.getAgentId());
                        //坐席分机
                        plcCallRecord.setAgentExt(plcUserAgentRecord.getAgentExt());
                    }
                    //查询操作人用户信息
                    QUser qUser = QUser.user;
                    Optional<User> userOptional = userRepository.findOne(qUser.id.eq(plcMultiCallStatus.getCreatedId()));
                    if(!userOptional.isPresent()){
                        log.info("亿讯回调同步拨打中电话状态接口-id:{},用户id不存在", plcMultiCallStatus.getCreatedId());
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户id不存在！");
                    }
                    User user = userOptional.get();
                    //操作人id
                    plcCallRecord.setOperatorId(plcMultiCallStatus.getCreatedId());
                    //机构id
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                    //呼叫类型
                    plcCallRecord.setCallType("8");
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setCreatedAt(new Date());
                    plcCallRecord.setUpdatedAt(new Date());
                    //人工ai
                    plcCallRecord.setCallMode("0");
                    // 联系人信息设置
                    plcCallRecord.setContId(contact.getId());
                    plcCallRecord.setContName(contact.getContName());
                    plcCallRecord.setPhoneType(contact.getContactRelation());
                    plcCallRecord.setSocialRelations(contact.getSocialRelation());
                    plcCallRecord.setDnis(contact.getContValue());
                    plcCallRecord.setPhoneCircuitPrefix(phonePrefix);
                    plcCallRecord.setPhone(contact.getContValue());
                    plcCallRecord.setConnId(multiCallUpdateRequest.getConnId());
                    plcCallRecordReposittory.save(plcCallRecord);
                    //初始化未总结
                    caseFollowupRecordService.wzjFollowup(plcCallRecord);
                }
                log.info("亿讯回调同步拨打中电话状态接口-查询不到拨打记录:{}", plcCallRecord);
            }
        }


    }

    /**
     * Update multi call status.
     *
     * @param ssgMultiCallUpdateRequest the multi call update request
     */
//    @Transactional(rollbackFor = Exception.class)
    public void updateHeccMultiCallStatus(SsgMultiCallUpdateRequest ssgMultiCallUpdateRequest) {
        String callNumber = ssgMultiCallUpdateRequest.getCustomerNumber();
        PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCampaignIdAndCallId(ssgMultiCallUpdateRequest.getBatchRequestId(), ssgMultiCallUpdateRequest.getBusinessCallId());
        if (plcMultiCallStatus == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务不存在，请检查！");
        }

        PlcMultiCallStatus updateMultiCallStatus = new PlcMultiCallStatus();
        updateMultiCallStatus.setId(plcMultiCallStatus.getId());
        updateMultiCallStatus.setCallId(plcMultiCallStatus.getCallId());
        //状态映射转换
        convertHeccMultiCallStatus(ssgMultiCallUpdateRequest);
        if(ssgMultiCallUpdateRequest.getStatus().equals(plcMultiCallStatus.getCodeStatus())) {
            log.info("呼叫中心回调同步拨打中电话状态接口-任务已存在:{}", JSON.toJSONString(ssgMultiCallUpdateRequest));
            return;
        }
//        plcMultiCallStatus.setUpdatedAt(new Date());
//        plcMultiCallStatus.setCodeStatus(ssgMultiCallUpdateRequest.getStatus());
        updateMultiCallStatus.setCodeStatus(ssgMultiCallUpdateRequest.getStatus());
        if(Arrays.asList("0","1","2").contains(ssgMultiCallUpdateRequest.getStatus())){
            updateMultiCallStatus.setCallStatus("1");
        }else if("3".equals(ssgMultiCallUpdateRequest.getStatus())){
            updateMultiCallStatus.setCallStatus("2");
        }
        plcMultiCallStatusRepository.updateStatusById(updateMultiCallStatus.getId(), updateMultiCallStatus.getCallStatus());
        plcMultiCallStatusRepository.updateCodeStatusById(updateMultiCallStatus.getId(), updateMultiCallStatus.getCodeStatus());
        log.info("更新任务的callStatus和codeStatus，{}", JSON.toJSONString(updateMultiCallStatus));
        PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusRepository.findByCampaignIdPending(ssgMultiCallUpdateRequest.getBatchRequestId());
        if(plcMultiCallStatusPending==null){
            PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByCampaignId(ssgMultiCallUpdateRequest.getBatchRequestId());
            if(plcMultiCallTask!=null&& !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())){
                plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                plcMultiCallTaskRepository.save(plcMultiCallTask);
                // 停止任务 触发结束逻辑
                if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
                    ResultDto<String> resultDto = ssgFeignClient.ssgDelete(plcMultiCallTask.getCampaignId());
                    log.info("调用呼叫中心结束任务返回：{}", JSON.toJSONString(resultDto));
                }
            }
        }

        // 保存电话次数
        PhoneEventReq phoneEventReq = PhoneEventReq.builder()
                .phone(callNumber)
                .caseNumber(plcMultiCallStatus.getCaseNumber())
                .bizSerial(ssgMultiCallUpdateRequest.getBatchRequestId() + "_" + plcMultiCallStatus.getCaseNumber() + "_" + callNumber)
                .build();
        if (StringUtils.equalsAny(ssgMultiCallUpdateRequest.getStatus(), "0", "2")) {
            phoneEventReq.setEventType("0".equals(ssgMultiCallUpdateRequest.getStatus()) ? "EVENT_DIALING" : "EVENT_ESTABLISHED");
            phoneEventService.save(phoneEventReq);
        }
        if (StringUtils.isEmpty(ssgMultiCallUpdateRequest.getBusinessCallId())) {
            log.warn("呼叫中心回调同步拨打中电话状态接口-callId为空:{}", JSON.toJSONString(ssgMultiCallUpdateRequest));
        } else {
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(ssgMultiCallUpdateRequest.getBusinessCallId());
            if (null == plcCallRecord) {
                if(ssgMultiCallUpdateRequest.getStatus().equals("0")){
                    PersonalContact contact;
                    if(plcMultiCallStatus.getContId()!=null){
                        Optional<PersonalContact> optional= personalContactRepository.findById(plcMultiCallStatus.getContId());
                        if(optional.isPresent()){
                            contact=optional.get();
                        }else{
                            log.warn("呼叫中心回调同步拨打中电话状态接口-case_number:{},contId:{},没找到对应的联系人", plcMultiCallStatus.getCaseNumber(),plcMultiCallStatus.getContId());
                            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没找到对应的联系人！");
                        }
                    }else{
                        List<PersonalContact> byCaseNumberAndContValue = personalContactRepository.findByCaseNumberAndContValue(plcMultiCallStatus.getCaseNumber(), plcMultiCallStatus.getContValue());
                        if(CollectionUtils.isEmpty(byCaseNumberAndContValue)){
                            log.warn("呼叫中心回调同步拨打中电话状态接口-case_number:{},ContValue:{},没找到对应的联系人", plcMultiCallStatus.getCaseNumber(),plcMultiCallStatus.getContValue());
                            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没找到对应的联系人！");
                        }
                        contact = byCaseNumberAndContValue.get(0);
                    }
                    // 新增电话流水
                    plcCallRecord = new PlcCallRecord();
                    plcCallRecord.setTelService(CallServiceType.HECC.getCode());
                    plcCallRecord.setCallId(ssgMultiCallUpdateRequest.getBusinessCallId());
                    //客户号
                    plcCallRecord.setCaseNumber(plcMultiCallStatus.getCaseNumber());

                    //查询坐席分机
                    BooleanBuilder booleanBuilder = new BooleanBuilder();
                    booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.userId.eq(plcMultiCallStatus.getCreatedId()));
                    booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.deleteStatus.eq(CommonFlag.NO.getCodeStringValue()));
                    Optional<PlcHeccAccountLog> one = plcHeccAccountLogRepository.findOne(booleanBuilder);
                    if (one.isPresent()) {
                        PlcHeccAccountLog plcHeccAccountLog = one.get();
                        //坐席工号
                        plcCallRecord.setAgentId(plcHeccAccountLog.getAgentId());
                        //坐席分机
                        plcCallRecord.setAgentExt(plcHeccAccountLog.getAgentExt());
                    }
                    //查询操作人用户信息
                    QUser qUser = QUser.user;
                    Optional<User> userOptional = userRepository.findOne(qUser.id.eq(plcMultiCallStatus.getCreatedId()));
                    if(!userOptional.isPresent()){
                        log.warn("呼叫中心回调同步拨打中电话状态接口-id:{},用户id不存在", plcMultiCallStatus.getCreatedId());
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户id不存在！");
                    }
                    User user = userOptional.get();
                    //操作人id
                    plcCallRecord.setOperatorId(plcMultiCallStatus.getCreatedId());
                    //机构id
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                    //呼叫类型
                    plcCallRecord.setCallType("8");
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                    plcCallRecord.setCreatedAt(new Date());
                    plcCallRecord.setUpdatedAt(new Date());
                    //人工ai
                    plcCallRecord.setCallMode("0");
                    // 联系人信息设置
                    plcCallRecord.setContId(contact.getId());
                    plcCallRecord.setContName(contact.getContName());
                    plcCallRecord.setPhoneType(contact.getContactRelation());
                    plcCallRecord.setSocialRelations(contact.getSocialRelation());
                    plcCallRecord.setDnis(contact.getContValue());
                    plcCallRecord.setPhoneCircuitPrefix(plcMultiCallStatus.getCircuitPrefix());
                    plcCallRecord.setPhone(contact.getContValue());
                    plcCallRecord.setConnId(ssgMultiCallUpdateRequest.getCallUuid());
                    plcCallRecordReposittory.save(plcCallRecord);
                    //初始化未总结
                    caseFollowupRecordService.wzjFollowup(plcCallRecord);
                }
                log.warn("呼叫中心回调同步拨打中电话状态接口-未查到拨打记录,callId:{},createdId={}", ssgMultiCallUpdateRequest.getBusinessCallId(), plcMultiCallStatus.getCreatedId());
            }
        }
        log.info("呼叫中心回调同步拨打中电话状态接口处理成功:BatchRequestId={}", ssgMultiCallUpdateRequest.getBatchRequestId());
    }


    private void convertHeccMultiCallStatus(SsgMultiCallUpdateRequest ssgMultiCallUpdateRequest) {
        // 状态处理 呼叫中心状态 ： 0:初始化|1:发起呼叫|2:拨号中|3:振铃中|4:队列中|5:通话中|6:呼叫完成|7:异常|8:客户未接 |9:队列超时 |999:策略禁止外呼 |998:坐席暂停外呼|777:转接中
        String status;
        if("0".equals(ssgMultiCallUpdateRequest.getStatus())){
            status = "-1";
        }else if(Arrays.asList("1","2").contains(ssgMultiCallUpdateRequest.getStatus())){
            status = "0";
        }else if(Arrays.asList("3","4").contains(ssgMultiCallUpdateRequest.getStatus())){
            status = "1";
        }else if("5".equals(ssgMultiCallUpdateRequest.getStatus())){
            status = "2";
        }else {
            status = "3";
        }
        ssgMultiCallUpdateRequest.setStatus(status);
    }


    /**
     * Find task phone status plc multi call info response.
     *
     * @param userModel the user model
     * @return the plc multi call info response
     */
    public PlcMultiCallInfoResponse findTaskPhoneStatus(UserModel userModel) {

        PlcMultiCallInfoResponse plcMultiCallInfoResponse = new PlcMultiCallInfoResponse();
        // 查询任务
        PlcMultiCallTask plcMultiCallTask =  plcMultiCallTaskRepository.findByOperatorIdNoFail(userModel.getUserId());
        if(plcMultiCallTask==null){
            // 未找到任务
            return null;
        }

        List<PlcMultiCallStatus> multiCallStatusList = new ArrayList<>();
        // 查询状态
        if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
            List<PlcMultiCallStatus> statusList = plcMultiCallStatusRepository.findByCampaignIdList(plcMultiCallTask.getCampaignId());
            if(CollectionUtils.isNotEmpty(statusList)){
                multiCallStatusList.addAll(statusList);
            }
        }else{
            List<PlcMultiCallStatus> statusList = plcMultiCallStatusRepository.findByBatchNoList(plcMultiCallTask.getBusinessNo());
            if(CollectionUtils.isNotEmpty(statusList)){
                multiCallStatusList.addAll(statusList);
            }
        }
        // 未找到状态
        if(CollectionUtils.isEmpty(multiCallStatusList)){
            return null;
        }

        // 验证下是否任务已全部完成(查找出待拨打的数据)
        List<PlcMultiCallStatus> noCallList = multiCallStatusList.stream().filter(e -> "-1".equals(e.getCodeStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(noCallList)) {
            if(Arrays.asList(MultiCallTaskStatusEnum.PAUSED.name(),MultiCallTaskStatusEnum.RUNNING.name()).contains(plcMultiCallTask.getStatus())){
                plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                plcMultiCallTaskRepository.save(plcMultiCallTask);
                if (CallServiceType.HECC.getCode().equals(plcMultiCallTask.getTelService())) {
                    // 调用呼叫中心 ，停止任务， 触发结束逻辑
                    if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
                        ResultDto<String> resultDto = ssgFeignClient.ssgDelete(plcMultiCallTask.getCampaignId());
                        log.info("调用呼叫中心结束任务返回：{}", JSON.toJSONString(resultDto));
                    }
                }
            }
        }
        // 查询联系人信息
        List<Long> contIds = multiCallStatusList.stream().map(PlcMultiCallStatus::getContId).collect(Collectors.toList());
        Map<String, MultiCallPersonalBo> personalMap = getPersonalMap(plcMultiCallTask.getBusinessNo(),contIds);
        List<PlcMultiCallStatusResponse> plcMultiCallStatusResponses = new ArrayList<>();

        // 获取配置
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        // 获取联系人信息
        PlcMultiCallStatusResponse plcMultiCallStatusResponse = null;
        for (PlcMultiCallStatus plcMultiCallStatus : multiCallStatusList) {
            plcMultiCallStatusResponse = new PlcMultiCallStatusResponse();
            BeanUtils.copyProperties(plcMultiCallStatus, plcMultiCallStatusResponse);
            plcMultiCallStatusResponse.setContName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(personalMap.get(plcMultiCallStatusResponse.getContId().toString()).getContName(), aresPersonContactSpecialSymbols));
            plcMultiCallStatusResponse.setContactRelation(personalMap.get(plcMultiCallStatusResponse.getContId().toString()).getContactRelation());
            plcMultiCallStatusResponse.setContValue(PrivacyUtil.encryptMobile(plcMultiCallStatus.getContValue()));
            plcMultiCallStatusResponse.setCircuitScene(plcMultiCallStatus.getCircuitScene());
            if(plcMultiCallStatus.getTalkTime()==null){
                plcMultiCallStatusResponse.setTalkTime(0L);
            }
            plcMultiCallStatusResponses.add(plcMultiCallStatusResponse);
        }
        // 构建返回参数
        log.info("plcMultiCallTask:plcMultiCallInfoResponse，{}",plcMultiCallTask.getBusinessNo());
        BeanUtils.copyProperties(plcMultiCallTask, plcMultiCallInfoResponse);
        if(plcMultiCallInfoResponse.getCreatedAt()==null){
            plcMultiCallInfoResponse.setCreatedAt(new Date());
        }
        plcMultiCallInfoResponse.setIsCrossDay(isCrossDay(plcMultiCallInfoResponse.getCreatedAt()));
        plcMultiCallInfoResponse.setPlcMultiCallStatusList(plcMultiCallStatusResponses);
        return plcMultiCallInfoResponse;
    }

    /**
     * Is cross day boolean.
     *
     * @param createdAt the created at
     * @return the boolean
     */
    public  boolean isCrossDay(Date createdAt){
        Instant instant = createdAt.toInstant();

        LocalDateTime localCreatedAt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        LocalDate createDate = localCreatedAt.toLocalDate();
        LocalDate currentDate = now.toLocalDate();
        // 比较两个日期是否相等
        return !createDate.equals(currentDate);

    }


    /**
     * Get personal map map.
     *
     * @param businessNo the business no
     * @param contIds    the cont ids
     * @return the map
     */
    public Map<String,MultiCallPersonalBo> getPersonalMap(String businessNo,List<Long> contIds){
        //缓存中查询
        String personalInfoKey = getPersonalInfoKey(businessNo);
        String personalStr = String.valueOf(jacksonObjectRedisTemplate.opsForValue().get(personalInfoKey));
        if (StringUtils.isBlank(personalStr)||"null".equals(personalStr)) {
            //查询
            List<PersonalContact> list = personalContactRepository.findPersonalByIds(contIds);
            Map<String,MultiCallPersonalBo> map = new HashMap<>();

            list.forEach(e -> {
                MultiCallPersonalBo bo = new MultiCallPersonalBo();
                bo.setContName(e.getContName());
                bo.setContactRelation(e.getContactRelation());
                map.put(e.getId().toString(),bo);
            });
            saveMutltiPersonal(businessNo,map);
            return map;
        }else{

            JSONObject jsonObject = JSONObject.parseObject(personalStr);
            if(jsonObject.size()==contIds.size()){
                Map<String, MultiCallPersonalBo> resultMap = new HashMap<>();
                for (String key : jsonObject.keySet()) {
                    String value = jsonObject.getString(key);
                    MultiCallPersonalBo personalBo = JSON.parseObject(value,MultiCallPersonalBo.class);
                    resultMap.put(key, personalBo);
                }
                return resultMap;
            }else{
                //重新设置缓存
                List<PersonalContact> list = personalContactRepository.findPersonalByIds(contIds);
                Map<String,MultiCallPersonalBo> map = new HashMap<>();
                list.forEach(e -> {
                    MultiCallPersonalBo bo = new MultiCallPersonalBo();
                    bo.setContName(e.getContName());
                    bo.setContactRelation(e.getContactRelation());
                    map.put(e.getId().toString(),bo);
                });
                saveMutltiPersonal(businessNo,map);
                return map;
            }
        }
    }


    /**
     * Modify multi json object.
     *
     * @param businessNo    the business no
     * @param operationType the operation type
     * @param userModel     the user model
     * @return the json object
     */
    public JSONObject modifyMulti(String businessNo, String operationType,UserModel userModel) {
        // 查询拨打号码状态
        log.info("modifyMulti：businessNo：{}", businessNo);
        PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByBusinessNo(businessNo);
        if (plcMultiCallTask == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务不存在！");
        }
        // 按照号码状态过滤，如果没有等待状态的电话，提示任务已结束
        if (MultiCallTaskStatusEnum.FINISHED.name().equals(plcMultiCallTask.getStatus())) {
            JSONObject obj = new JSONObject();
            obj.put("description","success");
            obj.put("result",0);
            return obj;
        }
        if (CallServiceType.HECC.getCode().equals(plcMultiCallTask.getTelService())) {
            return heccMultiCall(businessNo, operationType,userModel, plcMultiCallTask);
        } else {
            return yixunMultiCall(businessNo, operationType,userModel, plcMultiCallTask);
        }
    }




    /**
     * 执行亿讯多任务呼叫相关操作，根据操作类型调用不同的亿讯接口。
     *
     * @param businessNo 业务编号，用于标识当前业务流程
     * @param operationType 操作类型，"1"表示暂停任务，"2"表示开始任务，"3"表示结束任务，"4"表示创建任务
     * @param userModel 用户模型，包含当前操作用户的信息
     * @param plcMultiCallTask 多任务呼叫任务模型，包含任务相关配置和状态信息
     * @return 返回亿讯接口调用结果的JSON对象，包含操作结果和描述信息
     */
    private JSONObject yixunMultiCall(String businessNo, String operationType,UserModel userModel, PlcMultiCallTask plcMultiCallTask) {
        if("4".equals(operationType)){
            if (!plcMultiCallTask.getTelService().equals(userModel.getAgentType())) {
                log.info("开始失败，话务商不同");
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "话务商不同，开始失败，请结束任务重新发起");
            }
            return  creatMultTask(plcMultiCallTask,userModel);
        }
        String url = "";
        String response = "";
        // 匹配不同的操作类型，调用亿讯不同接口
        switch (operationType) {
            // 暂停任务
            case "1":
                url = baseUrl + stopMultCallUrl + "/" + plcMultiCallTask.getCampaignId();
                response = HttpUtil.doGet(url);
                log.info("调用亿讯暂停任务返回：{}", response);
                optMultiCallStask(businessNo,response,operationType);
                break;
            // 开始任务
            case "2":
                url = baseUrl + startMultCallUrl + "/" + plcMultiCallTask.getCampaignId();
                response = HttpUtil.doGet(url);
                log.info("调用亿讯开始任务返回：{}", response);
                optMultiCallStask(businessNo,response,operationType);
                break;
            // 结束任务
            case "3":
                if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
                    url = baseUrl + deleteMultCallUrl + "/" + plcMultiCallTask.getCampaignId();
                    response = HttpUtil.doGet(url);
                }else{
                    JSONObject obj = new JSONObject();
                    obj.put("description","success");
                    obj.put("result",0);
                    response=JSONObject.toJSONString(obj);
                }
                log.info("调用亿讯结束任务返回：{}", response);
                optMultiCallStask(businessNo,response,operationType);
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持的操作类型！");
        }
        if (StringUtils.isBlank(response)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调用亿迅错误：对方服务器挂了!");
        }
        // 如果是结束任务，并且调用亿讯成功,则需要将当前所有等待拨打的任务置为结束
        JSONObject obj = JSONObject.parseObject(response);
        obj.put("description","success");
        return obj;
    }

    /**
     * 处理HECC多任务调用的核心方法，根据操作类型执行不同的任务操作（如开始、暂停、结束）。
     *
     * @param businessNo       业务编号，用于标识当前业务流程
     * @param operationType    操作类型："1"表示暂停，"2"表示开始，"3"表示结束，"4"表示创建任务
     * @param userModel        当前用户模型，包含用户相关信息如话务商类型
     * @param plcMultiCallTask 多任务实体对象，包含任务相关信息如活动ID、话务商等
     * @return JSONObject      返回操作结果的JSON对象，包含描述信息和结果码
     */
    private JSONObject heccMultiCall(String businessNo, String operationType,UserModel userModel, PlcMultiCallTask plcMultiCallTask) {
        if("4".equals(operationType)){
            if (!plcMultiCallTask.getTelService().equals(userModel.getAgentType())) {
                log.info("开始失败，话务商不同");
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "话务商不同，开始失败，请结束任务重新发起");
            }
            return heccCreateMultTask(plcMultiCallTask,userModel);
        }
        if("1".equals(operationType)){
            // 调用暂停，确认是否已完成，如果已完成就走结束
            if(multTaskStatusFinish(plcMultiCallTask)) {
                operationType = "3";
            }
        }

        ResultDto resultDto;
        // 匹配不同的操作类型，调用亿讯不同接口
        switch (operationType) {
            // 暂停任务
            case "1":
                log.info("调用呼叫中心暂停任务");
                resultDto = ssgFeignClient.ssgStop(plcMultiCallTask.getCampaignId());
                log.info("调用呼叫中心暂停任务返回：{}", JSON.toJSONString(resultDto));
                optHeccMultiCallStask(businessNo,resultDto,operationType);
                break;
            // 开始任务
            case "2":
                log.info("调用呼叫中心开始任务");
                resultDto = ssgFeignClient.ssgStart(plcMultiCallTask.getCampaignId());
                log.info("调用呼叫中心开始任务返回：{}", JSON.toJSONString(resultDto));
                optHeccMultiCallStask(businessNo,resultDto,operationType);
                break;
            // 结束任务
            case "3":
                if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
                    log.info("调用呼叫中心结束任务");
                    resultDto = ssgFeignClient.ssgDelete(plcMultiCallTask.getCampaignId());
                }else{
                    log.info("任务ID为空，结束任务成功");
                    resultDto=ResultDto.success();
                }
                log.info("调用呼叫中心结束任务返回：{}", JSON.toJSONString(resultDto));
                optHeccMultiCallStask(businessNo,resultDto,operationType);
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持的操作类型！");
        }
        if (Objects.isNull(resultDto)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调用呼叫中心错误!");
        }
        // 如果是结束任务，并且调用亿讯成功,则需要将当前所有等待拨打的任务置为结束
        JSONObject obj = new JSONObject();
        obj.put("description","success");
        obj.put("result",0);
        return obj;
    }

    /**
     * 删除一键多呼任务
     * @param campaignId 个人活动Id
     */
    public void ssgDeleteMultTask(String campaignId) {
        ResultDto<String> resultDto =ssgFeignClient.ssgDelete(campaignId);
        log.info("删除一键多呼任务返回：{}", JSON.toJSONString(resultDto));
    }

    /**
     * 检查多任务状态是否已完成
     *
     * @param plcMultiCallTask 多任务调用任务对象，包含任务相关信息
     * @return true表示所有任务已完成，false表示还有未完成的任务
     */
    private boolean multTaskStatusFinish(PlcMultiCallTask plcMultiCallTask) {
        // 如果任务都打完了就不能暂停，直接结束
        List<PlcMultiCallStatus> multiCallStatusList = new ArrayList<>();
        // 查询状态
        if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
            List<PlcMultiCallStatus> statusList = plcMultiCallStatusRepository.findByCampaignIdList(plcMultiCallTask.getCampaignId());
            if(CollectionUtils.isNotEmpty(statusList)){
                multiCallStatusList.addAll(statusList);
            }
        }else{
            List<PlcMultiCallStatus> statusList = plcMultiCallStatusRepository.findByBatchNoList(plcMultiCallTask.getBusinessNo());
            if(CollectionUtils.isNotEmpty(statusList)){
                multiCallStatusList.addAll(statusList);
            }
        }
        // 未找到状态
        if(CollectionUtils.isEmpty(multiCallStatusList)){
            return false;
        }

        // 验证下是否任务已全部完成
        List<PlcMultiCallStatus> noCallList = multiCallStatusList.stream().filter(e -> "-1".equals(e.getCodeStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(noCallList)) {
           return true;
        }
        return false;
    }

    /**
     * Opt multi call stask.
     *
     * @param businessNo    the business no
     * @param response      the response
     * @param operationType the operation type
     */
    public void optMultiCallStask(String businessNo, String response, String operationType) {
        JSONObject obj = JSONObject.parseObject(response);
        if(Objects.isNull(obj) || Objects.isNull(obj.getInteger("result"))){
            return;
        }
        PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByBusinessNo(businessNo);
        if(plcMultiCallTask==null){
            return;
        }
        if(MultiCallTaskStatusEnum.FINISHED.name().equals(plcMultiCallTask.getStatus())){
            return;
        }
        if("1".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.PAUSED.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
        }else if ("2".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.RUNNING.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
        }else if ("3".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
            List<PlcMultiCallStatus> plcMultiCallStatusList = plcMultiCallStatusRepository.findByBatchNoList(businessNo);
            List<PlcMultiCallStatus> plcMultiCallStatuses = plcMultiCallStatusList.stream().
                    filter(e ->  Arrays.asList("-1","0","1","2").contains(e.getCodeStatus())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(plcMultiCallStatuses)){
                return;
            }
            List<PlcMultiCallStatus> plcMultiCallStatusUpdates = plcMultiCallStatuses.stream().map(e -> {
                e.setTalkTime(0L);
                if( Arrays.asList("0","1","2").contains(e.getCodeStatus())){
                    e.setCallStatus("2");
                }else if("-1".equals(e.getCodeStatus())){
                    e.setCallStatus("3");
                }
                e.setCodeStatus("4");
                e.setUpdatedAt(new Date());
                return e;
            }).collect(Collectors.toList());
            plcMultiCallStatusRepository.saveAll(plcMultiCallStatusUpdates);
        }

    }



    /**
     * Opt multi call stask.
     *
     * @param businessNo    the business no
     * @param resultDto      the response
     * @param operationType the operation type
     */
    public void optHeccMultiCallStask(String businessNo, ResultDto<String> resultDto, String operationType) {
        if(Objects.isNull(resultDto) || !"000".equals(resultDto.getCode())){
            return;
        }
        PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByBusinessNo(businessNo);
        if(plcMultiCallTask==null){
            return;
        }
        if(MultiCallTaskStatusEnum.FINISHED.name().equals(plcMultiCallTask.getStatus())){
            return;
        }
        if("1".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.PAUSED.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
        }else if ("2".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.RUNNING.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
        }else if ("3".equals(operationType)){
            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
            plcMultiCallTaskRepository.save(plcMultiCallTask);
            List<PlcMultiCallStatus> plcMultiCallStatusList = plcMultiCallStatusRepository.findByBatchNoList(businessNo);
            List<PlcMultiCallStatus> plcMultiCallStatuses = plcMultiCallStatusList.stream().
                    filter(e ->  Arrays.asList("-1","0","1","2").contains(e.getCodeStatus())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(plcMultiCallStatuses)){
                return;
            }
            List<PlcMultiCallStatus> plcMultiCallStatusUpdates = plcMultiCallStatuses.stream().map(e -> {
                e.setTalkTime(0L);
                if( Arrays.asList("0","1","2").contains(e.getCodeStatus())){
                    e.setCallStatus("2");
                }else if("-1".equals(e.getCodeStatus())){
                    e.setCallStatus("3");
                }
                e.setCodeStatus("4");
                e.setUpdatedAt(new Date());
                return e;
            }).collect(Collectors.toList());
            plcMultiCallStatusRepository.saveAll(plcMultiCallStatusUpdates);
        }

    }

    /**
     * 查询任务电话状态，aresplus版
     * @param caseNumbers caseNumbers
     * @param roleIds roleIds
     * @return List<MultiCallPhoneInfoBo>
     */
    private List<MultiCallPhoneInfoBo> listMultiCallPhoneInfo(List<String> caseNumbers, Set<Long> roleIds) {
        //从aresplus获取统一列表
        List<MultiCallPersonalResp> personalContactObj = caseInfoFeignClient.getPersonalList(caseNumbers, roleIds, true);
        if (CollectionUtils.isEmpty(personalContactObj)) {
            //如果为空，则抛出异常
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "按照客户号未找到任何联系人！");
        }
        //过滤掉暂停拨打的号码
//        List<MultiCallPersonalResp> newPersonalContactObj =  personalContactObj.stream().filter(data ->{
//            String pausePhone = data.getPausePhone();
//            if(StringUtils.isEmpty(pausePhone) || CommonFlag.NO.name().equals(pausePhone)){
//                return true;
//            }
//            return false;
//        }).collect(Collectors.toList());
        //构建返回参数
        List<MultiCallPhoneInfoBo> personalContacts = new ArrayList<>();
        MultiCallPhoneInfoBo personalContact = null;
        for (MultiCallPersonalResp resp : personalContactObj) {
            personalContact = new MultiCallPhoneInfoBo();
            personalContact.setId(resp.getId());
            personalContact.setCaseNumber(resp.getCaseNumber());
            personalContact.setContValue(resp.getContValue());
            personalContact.setContName(resp.getContName());
            personalContact.setSocialRelation(resp.getSocialRelation());
            personalContact.setContactRelation(resp.getContactRelation());
            personalContact.setShowStrategyFlag(resp.getShowStrategyFlag());
            personalContact.setCreatedAt(resp.getCreatedAt());
            personalContacts.add(personalContact);
        }

        // 去重后的数据集合
        List<MultiCallPhoneInfoBo> personalContactsNew = new ArrayList<>();
        Map<String,String> map = new HashMap();
        //去重逻辑
        personalContacts.stream().forEach(person->{
            if(StringUtils.isEmpty(map.get(person.getContValue()))){
                map.put(person.getContValue(),"1");
                personalContactsNew.add(person);
            }
        });
        return personalContactsNew;
    }

    /**
     * 新的查询任务电话状态，判断走策略还是原逻辑
     *
     * @param caseNumbers  caseNumbers
     * @param contactTypes contactTypes
     * @param userModel userModel
     * @return List<MultiCallPhoneInfoBo>
     */
    private List<MultiCallPhoneInfoBo> newListMultiCallPhoneInfo(List<String> caseNumbers, List<String> contactTypes, UserModel userModel) {
        // 走aresplus的获取联系人列表
        List<MultiCallPhoneInfoBo> multiCallPhoneInfoBos = listMultiCallPhoneInfo(caseNumbers, userModel.getRoleIds());
        // 过滤用户没有选择的号码类型
        List<MultiCallPhoneInfoBo> oldMultiCallPhoneInfoBos;
        oldMultiCallPhoneInfoBos = multiCallPhoneInfoBos.stream().filter(e -> contactTypes.contains(e.getContactRelation())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(oldMultiCallPhoneInfoBos)) {
            // 如果为空，则抛出异常
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "按照号码类型筛选未找到可拨打电话的联系人！");
        }
        //判断是否走策略
        Integer showNumberStrategySwitch = switchConfigs.getShowNumberStrategySwitch();
        if(showNumberStrategySwitch == 0){
            return oldMultiCallPhoneInfoBos;
        }
        //判断操作人是否再配置中，
        List<Long> showNumberStrategyGrayscale = configs.getShowNumberStrategyGrayscale();
        Long userId = userModel.getUserId();
        if(CollectionUtils.isEmpty(showNumberStrategyGrayscale)){
            return oldMultiCallPhoneInfoBos;
        }
        //如果里面的第一个为0，就说明全面放开
        if(showNumberStrategyGrayscale.get(0) != 0 && !showNumberStrategyGrayscale.contains(userId)){
            return oldMultiCallPhoneInfoBos;
        }

        //判断用户是否是调解用户
        Optional<User> byId = userRepository.findById(userModel.getUserId());
        if(byId.isPresent()){
            User user = byId.get();
            if(BusinessType.MEDIATION.name().equals(user.getBusinessType())){
                return oldMultiCallPhoneInfoBos;
            }
        }

        //第一次过滤的联系人信息，获取表中show_strategy_flag为1的数据
        Map<String, List<MultiCallPhoneInfoBo>> showStrategyMap = multiCallPhoneInfoBos.stream().filter(e -> {
            if(Objects.nonNull(e.getShowStrategyFlag())){
                return e.getShowStrategyFlag() == 1;
            }
            return false;
        }).collect(Collectors.groupingBy(MultiCallPhoneInfoBo::getCaseNumber));
        //判断是否为空
        if(MapUtils.isEmpty(showStrategyMap)){
            //说明没有能展示的数据
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "按照号码类型筛选未找到可拨打电话的联系人！");
        }
        //因为策略需要空跑，所以
        if(showNumberStrategySwitch == 1){
            log.info("strategy before caseNumber count。userId：{}，caseNumbers：{}", userId, caseNumbers.size());
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            //策略逻辑
            ArrayList<MultiCallPhoneInfoBo> strategyBos = getMultiCallPhoneInfoBos(caseNumbers, userModel, showStrategyMap);
            stopWatch.stop();
            log.info("getMultiCallPhoneInfoBos times:{}", stopWatch.getTotalTimeSeconds());
            if(CollectionUtils.isEmpty(strategyBos)){
                log.info("策略输出空列表。userId：{}，caseNumbers：{}", userId, caseNumbers);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "按照号码类型筛选未找到可拨打电话的联系人！");
            }
            log.info("strategyBos count。userId：{}，strategyBos：{}", userId, strategyBos.size());
            //新增：过策略要后再过滤号码关系
            List<MultiCallPhoneInfoBo> newStrategyBos = strategyBos.stream().filter(e -> contactTypes.contains(e.getContactRelation())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(newStrategyBos)){
                log.info("策略输出列表被号码类型过滤。userId：{}，caseNumbers：{}", userId, caseNumbers);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "按照号码类型筛选未找到可拨打电话的联系人！");
            }
            return newStrategyBos;
        } else {
            //策略空跑
            log.info("策略空跑。userId：{}，caseNumbers：{}", userId, caseNumbers);
            CompletableFuture.runAsync(() -> getMultiCallPhoneInfoBos(caseNumbers, userModel, showStrategyMap));
            return oldMultiCallPhoneInfoBos;
        }
    }

    /**
     * 新的查询任务电话状态，判断走策略还是原逻辑
     *
     * @param caseNumbers  caseNumbers
     * @param userModel userModel
     * @param showStrategyMap showStrategyMap
     * @return List<MultiCallPhoneInfoBo>
     */
    private ArrayList<MultiCallPhoneInfoBo> getMultiCallPhoneInfoBos(List<String> caseNumbers, UserModel userModel, Map<String, List<MultiCallPhoneInfoBo>> showStrategyMap) {
        CopyOnWriteArrayList<MultiCallPhoneInfoBo> newBos = new CopyOnWriteArrayList<>();
        //预测量会很大，所以后面再加一个3位随机数，保证唯一性
        String bizSerialPrefix =  UUID.randomUUID().toString();

        //先获取所有caseNumber的uid，index：0是uid， 1是caseNumber
        List<Object[]> uids = caseInfoRepository.findUidsAndCaseNumbersByCaseNumbers(caseNumbers);
        showStrategyMap.forEach((caseNumber, bos) -> {
            // lock
            // 把此caseno放到 multiOperatorTaskExecutor 案件级别的线程池
            // 案件级别线程池执行task方法
            // 在task方法中把此caseno下的value的联系人放到 callAssisTaskExecutor 红警名单策略池
            // 在task方法中把此caseno下的value的联系人放到 numberStrategyExecutor 联系人案件池
            try {
                //循环构建数据
                List<RunBizFlowReq> reqList = new ArrayList<>();

                //获取案件上的uid
                List<Object[]> collect = uids.stream().filter(e -> e[1].equals(caseNumber)).collect(Collectors.toList());
                if(CollectionUtils.isEmpty(collect)){
                    //保护性代码，几乎不可能为空的情况
                    //走保底的逻辑
                    newBos.addAll(bos);
                    return;
                }
                String uidByCaseNumber = (String) collect.get(0)[0];
                for (int i = 0; i < bos.size(); i++){
                    //拼接策略参数
                    MultiCallPhoneInfoBo bo = bos.get(i);
                    String bizSerial = bizSerialPrefix + Constants.MIDLINE + caseNumber + Constants.MIDLINE + i;
                    //添加到list中
                    reqList.add(getRunBizFlowReq(userModel, bizSerial, uidByCaseNumber, bo));
                }
                //用线程池调用查询是否是红警名单
                CountDownLatch latch = new CountDownLatch(reqList.size());
                reqList.forEach(e -> {
                    try{
                        newCallAssisTaskExecutor.execute(() -> setStrategyExtendInfo(e, latch));
                    } catch (Exception e2) {
                        log.warn("setStrategyExtendInfo-设置呼叫辅助对象字段error", e2.getCause());
                        latch.countDown();
                    }
                });
                try {
                    latch.await();
                } catch (InterruptedException e) {
                    log.error("newListMultiCallPhoneInfo：设置呼叫辅助对象字段error", e);
                }
                String userName = userModel.getUserName();
                //用线程池调用策略
                List<Future<PlcNumberStrategyResult>> futureList = new ArrayList<>();
                reqList.forEach(e -> {
                    Callable<PlcNumberStrategyResult> task = () -> handleNumberStrategy(e, bizSerialPrefix, userName, uidByCaseNumber, caseNumber);
                    try{
                        futureList.add(numberStrategyExecutor.submit(task));
                    } catch (Exception ex) {
                        log.warn("newListMultiCallPhoneInfo：拒绝策略error", ex);
                        // 尝试解析错误信息
                        String message = ExceptionUtil.getMessageFromException(ex);
                        if (StringUtils.isBlank(message)) {
                            // 默认错误原因
                            message = ErrorResponseConstant.NUMBER_STRATEGY_ERROR;
                        }
                        PlcNumberStrategyResult numberStrategyResult = buildPlcNumberStrategyResult(e, null, NumberStrategyResultStatus.REJECT.getCode(), bizSerialPrefix, message, userName, uidByCaseNumber, caseNumber);
                        plcNumberStrategyResultRepository.save(numberStrategyResult);
                    }
                });
                List<PlcNumberStrategyResult> resultList = new ArrayList<>();
                futureList.forEach(e -> {
                    try {
                        PlcNumberStrategyResult strategyResult = e.get();
                        if(Objects.nonNull(strategyResult)){
                            resultList.add(strategyResult);
                        }
                    } catch (Exception ex) {
                        log.warn("handleNumberStrategy：futureError", ex);
                    }
                });
                //新改动：不在一条一条插入，而是批量插入
                plcNumberStrategyResultRepository.saveAll(resultList);
                String logKey = bizSerialPrefix + Constants.MIDLINE + caseNumber;
                log.info("newListMultiCallPhoneInfo：策略执行完毕。data：{}， result.size:{}", logKey, resultList.size());
                //如果不存在说明都失败，返回兜底数据
                //获取err_msg为"兜底成功"的数据
                long count = resultList.stream().filter(e -> {
                    if(NumberStrategyResultStatus.FAIL.getCode().equals(e.getStatus()) || Objects.equals(e.getErrorMsg(), Constants.SUCCESS_NOTARY)){
                        return true;
                    }
                    return false;
                }).count();
                if(CollectionUtils.isEmpty(resultList) || count == resultList.size()){
                    newBos.addAll(bos);
                    return;
                }
                //先过滤resultList中失败的数据
                List<PlcNumberStrategyResult> sucList = resultList.stream().filter(e -> {
                    if(NumberStrategyResultStatus.FAIL.getCode().equals(e.getStatus())){
                        return false;
                    }
                    return true;
                }).collect(Collectors.toList());
                //如果返回不展示，就返回null
                sucList = sucList.stream().filter(e -> e.getCusDisplayFlg() == 1).collect(Collectors.toList());
                if(CollectionUtils.isEmpty(sucList)){
                    log.warn("newListMultiCallPhoneInfo：策略全部返回不展示。logKey：{}",  logKey);
                    return;
                }
                //如果不为空，排序和保留的规则
                //排序
                sucList.sort(Comparator.comparingInt(PlcNumberStrategyResult::getIsSelf)
                        .thenComparing(PlcNumberStrategyResult::getDisplayOrderScore)
                        .thenComparingLong(PlcNumberStrategyResult::getContactId).reversed());
                //保留规则是本人的全保留，第三方联系人取topX

                // 取topx时，取数据id最大的一个
                AtomicInteger topX = new AtomicInteger(0);
                sucList.stream().min(Comparator.comparing(PlcNumberStrategyResult::getTopDisplayNum)).ifPresent(e -> topX.set(e.getTopDisplayNum() == null ? 0 : e.getTopDisplayNum() ));
                Map<Integer, List<PlcNumberStrategyResult>> listMap = sucList.stream().collect(Collectors.groupingBy(PlcNumberStrategyResult::getIsSelf, Collectors.toList()));
                List<PlcNumberStrategyResult> selfList = listMap.get(1);
                List<PlcNumberStrategyResult> zeroList =  listMap.get(0);
                List<PlcNumberStrategyResult> noSelfList = listMap.get(-1);

                //特殊情况successList的长度小于topX
                if(!CollectionUtils.isEmpty(zeroList) && zeroList.size() > topX.get()){
                    zeroList = zeroList.subList(0, topX.get());
                }
                List<PlcNumberStrategyResult> newResultList = new ArrayList<>();
                if(!CollectionUtils.isEmpty(selfList)){
                    newResultList.addAll(selfList);
                }
                if(!CollectionUtils.isEmpty(zeroList)){
                    newResultList.addAll(zeroList);
                }
                if(!CollectionUtils.isEmpty(noSelfList)){
                    newResultList.addAll(noSelfList);
                }
                //用于排序
                Map<Long, MultiCallPhoneInfoBo> multiCallPhoneInfoBoMap = bos.stream().collect(Collectors.toMap(MultiCallPhoneInfoBo::getId, e -> e));
                List<MultiCallPhoneInfoBo> numberStrategyList = new ArrayList<>(sucList.size());
                newResultList.forEach(e -> {
                    MultiCallPhoneInfoBo bo = multiCallPhoneInfoBoMap.get(e.getContactId());
                    bo.setContactRelation(e.getContactRelation());
                    numberStrategyList.add(bo);
                });
                newBos.addAll(numberStrategyList);
            } catch (Exception e) {
                log.error("newListMultiCallPhoneInfo：获取策略结果异常", e.getCause());
            }
        });
        //结果返回时，把list改为ArrayList
        return new ArrayList<>(newBos);
    }

    /**
     * 构建策略入参
     * @param userModel userModel
     * @param bizSerial bizSerial
     * @param uidByCaseNumber uidByCaseNumber
     * @param bo bo
     * @return RunBizFlowReq
     */
    private RunBizFlowReq getRunBizFlowReq(UserModel userModel, String bizSerial, String uidByCaseNumber, MultiCallPhoneInfoBo bo) {
        //统一参数
        String userName = userModel.getUserName();
        String departmentType = userModel.getDepartmentType().name();

        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        runBizFlowReq.setBizSerial(bizSerial);
        runBizFlowReq.setBizKey(configs.getAresShowNumberStrategyKey());
        runBizFlowReq.setTenant(userModel.getSelectTenantCode());
        Map<String, Object> fact = Maps.newHashMap();
        //策略特殊参数

        fact.put(cn.caijiajia.collectionbase.common.Constants.UID, uidByCaseNumber);
        fact.put(cn.caijiajia.collectionbase.common.Constants.CUS_NO, bo.getCaseNumber());
        fact.put(cn.caijiajia.collectionbase.common.Constants.USER_TYPE, departmentType);
        fact.put(cn.caijiajia.collectionbase.common.Constants.USER_NAME, userName);
        fact.put(cn.caijiajia.collectionbase.common.Constants.CALL_SCENE, CallSceneEnum.MULTI_CALL_SCENE.getCode());
        fact.put(cn.caijiajia.collectionbase.common.Constants.CONTACT_ID, bo.getId());
        fact.put(cn.caijiajia.collectionbase.common.Constants.PHONE, bo.getContValue());
        fact.put(cn.caijiajia.collectionbase.common.Constants.CONTACT_NAME, bo.getContName());
        fact.put(cn.caijiajia.collectionbase.common.Constants.CONTACT_RELATION, bo.getContactRelation());
        fact.put(cn.caijiajia.collectionbase.common.Constants.SOCIAL_RELATION, bo.getSocialRelation());
        fact.put(cn.caijiajia.collectionbase.common.Constants.CREATED_AT, bo.getCreatedAt());
        runBizFlowReq.setFacts(fact);
        return runBizFlowReq;
    }

    /**
     * 构建策略入参
     * @param req req
     * @param bizSerialPrefix bizSerialPrefix
     * @param userName userName
     * @param uid uid
     * @param caseNumber caseNumber
     * @return PlcNumberStrategyResult
     */
    private PlcNumberStrategyResult handleNumberStrategy(RunBizFlowReq req, String bizSerialPrefix, String userName, String uid, String caseNumber) {
        //策略执行
        //策略的执行时间不能大于1s
        Integer timeout = configs.getAresNumberStrategyTimeout();
        RunBizFlowResp runBizFlowResp = null;
        PlcNumberStrategyResult result = null;
        try {
            runBizFlowResp = ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> collectionengineFeignClient.runBizFlow(req), req.getUid(), timeout);
            //有返回值构建 PlcNumberStrategyResult
            result = buildPlcNumberStrategyResultWithSuc(req, runBizFlowResp, NumberStrategyResultStatus.SUCCESS.getCode(), bizSerialPrefix, userName, uid, caseNumber);
            //策略执行成功，如果返回展示联系人信息，要把推荐分更新到联系人表
            BigDecimal displayOrderScore = result.getDisplayOrderScore();
            personalContactRepository.updateRelationScore(result.getContactId(), displayOrderScore);
        } catch (Exception e) {
            log.warn("策略执行异常，reqData：{}",  JSONObject.toJSONString(req), e);
            // 尝试解析错误信息
            String message = ExceptionUtil.getMessageFromException(e);
            if (StringUtils.isBlank(message)) {
                // 默认错误原因
                message = ErrorResponseConstant.NUMBER_STRATEGY_ERROR;
            }
            result = buildPlcNumberStrategyResult(req, runBizFlowResp, NumberStrategyResultStatus.FAIL.getCode(), bizSerialPrefix, message, userName, uid, caseNumber);
        }
        return result;
    }

    /**
     * 构建成功策略结果
     * @param runBizFlowReq runBizFlowReq
     * @param runBizFlowResp runBizFlowResp
     * @param status numberStrategyResultStatus
     * @param bizSerialPrefix bizSerialPrefix
     * @return PlcNumberStrategyResult
     */
    private PlcNumberStrategyResult buildPlcNumberStrategyResultWithSuc(RunBizFlowReq runBizFlowReq, RunBizFlowResp runBizFlowResp, String status, String bizSerialPrefix, String userName, String uid, String caseNumber) {
        return buildPlcNumberStrategyResult(runBizFlowReq, runBizFlowResp, status, bizSerialPrefix, null, userName, uid, caseNumber);
    }

    /**
     * 构建策略结果
     * @param runBizFlowReq runBizFlowReq
     * @param runBizFlowResp runBizFlowResp
     * @param status numberStrategyResultStatus
     * @param bizSerialPrefix bizSerialPrefix
     * @param msg msg
     * @param userName userName
     * @param uid uid
     * @param caseNumber caseNumber
     * @return PlcNumberStrategyResult
     */
    private PlcNumberStrategyResult buildPlcNumberStrategyResult(RunBizFlowReq runBizFlowReq, RunBizFlowResp runBizFlowResp, String status, String bizSerialPrefix, String msg, String userName, String uid, String caseNumber) {
        Map<String, Object> reqFacts = runBizFlowReq.getFacts();
        String socialRelation = null;
        String contactRelation = null;
        Long contId = null;
        try {
            socialRelation = Objects.nonNull(reqFacts.get(cn.caijiajia.collectionbase.common.Constants.SOCIAL_RELATION)) ? String.valueOf(reqFacts.get(cn.caijiajia.collectionbase.common.Constants.SOCIAL_RELATION)) : null;
            contactRelation = Objects.nonNull(reqFacts.get(cn.caijiajia.collectionbase.common.Constants.CONTACT_RELATION)) ? String.valueOf(reqFacts.get(cn.caijiajia.collectionbase.common.Constants.CONTACT_RELATION)) : null;
            contId = Objects.nonNull(reqFacts.get(cn.caijiajia.collectionbase.common.Constants.CONTACT_ID)) ? (Long) reqFacts.get(cn.caijiajia.collectionbase.common.Constants.CONTACT_ID) : null;
        } catch (Exception e) {
            log.warn("字段转换异常userName：{}, caseNumber：{}", userName, caseNumber, e);
        }

        PlcNumberStrategyResult numberStrategyResult = new PlcNumberStrategyResult();
        numberStrategyResult.setBizSerial(runBizFlowReq.getBizSerial());
        numberStrategyResult.setCallScene(CallSceneEnum.MULTI_CALL_SCENE.getCode());
        numberStrategyResult.setStatus(status);
        numberStrategyResult.setUid(uid);
        numberStrategyResult.setCaseNumber(caseNumber);
        numberStrategyResult.setBizSerialPrefix(bizSerialPrefix);
        numberStrategyResult.setOperatorUserName(userName);
        numberStrategyResult.setCreatedAt(new Date());
        numberStrategyResult.setCreatedBy(userName);
        numberStrategyResult.setSocialRelation(socialRelation);
        numberStrategyResult.setContactRelation(contactRelation);
        numberStrategyResult.setContactId(contId);
        if(NumberStrategyResultStatus.SUCCESS.getCode().equals(status)){
            Map<String, Object> facts = runBizFlowResp.getFacts();
            Object output = facts.get(cn.caijiajia.aresplus.dto.common.Constants.OUTPUT);
            ContactDisplayBo displayBo =JSONObject.parseObject(JSONObject.toJSONString(output), ContactDisplayBo.class);
            Integer isSelf = displayBo.getIs_self();
            BigDecimal displayOrderScore = displayBo.getDisplay_order_score();
            numberStrategyResult.setContactId(displayBo.getContact_id());
            numberStrategyResult.setContactRelation(displayBo.getContact_relation());
            numberStrategyResult.setSocialRelation(displayBo.getSocial_relation());
            numberStrategyResult.setCusDisplayFlg(displayBo.getCus_display_flg());
            numberStrategyResult.setIsAllowCall(displayBo.getIs_allow_call());
            numberStrategyResult.setRelationTagFlag(displayBo.getRelation_tag_flag());
            numberStrategyResult.setIsSelf(isSelf);
            numberStrategyResult.setCaseNumber(displayBo.getCus_no());
            numberStrategyResult.setTopDisplayNum(displayBo.getCus_display_num());
            if(1 == isSelf){
                BigDecimal multiply = displayOrderScore.multiply(BigDecimal.valueOf(100));
                numberStrategyResult.setDisplayOrderScore(multiply);
            } else {
                numberStrategyResult.setDisplayOrderScore(displayOrderScore);
            }
        } else {
            //策略执行失败
            numberStrategyResult.setErrorMsg(msg);
        }
        //有一种特殊情况就是本人的数据返回的失败，需要特殊处理 本人(注册号码)
        if ("本人(注册号码)".equals(contactRelation) && NumberStrategyResultStatus.FAIL.getCode().equals(status) && contId != null) {
            numberStrategyResult.setStatus(NumberStrategyResultStatus.SUCCESS.getCode());
            numberStrategyResult.setErrorMsg("兜底成功");
            numberStrategyResult.setTopDisplayNum(999);
            numberStrategyResult.setCusDisplayFlg(1);
            numberStrategyResult.setDisplayOrderScore(BigDecimal.valueOf(1000000.000000));
            numberStrategyResult.setRelationTagFlag(0);
            numberStrategyResult.setIsSelf(1);
        }
        return numberStrategyResult;
    }

    /**
     * 多线程设置策略扩展信息
     * @param req req
     * @param latch latch
     */
    private void setStrategyExtendInfo(RunBizFlowReq req, CountDownLatch latch) {
        String bizSerial = req.getBizSerial();
        try{
            Map<String, Object> reqFacts = req.getFacts();
            callAssistService.setStrategyExtendInfo(reqFacts);
        }catch (Exception e) {
            log.warn("setStrategyExtendInfo error! bizSerial:{}", bizSerial, e);
        }finally {
            latch.countDown();
        }
    }

    /**
     * Gets multi call conc no.
     *
     * @param userModel the user model
     * @return the multi call conc no
     */
    public String getMultiCallConcNo(UserModel userModel) {
        String multiCallConcNo = constantConfigRepository.findByParamCode("multiCallConcNo");
        if (StringUtils.isBlank(multiCallConcNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置一键多呼并发数，请联系管理员！");
        }
        // 查询二级配置
        List<ConstantConfig> configs = constantConfigRepository.findByParentParamCode("multiCallConcNo");
        if (!CollectionUtils.isEmpty(configs)) {
            Set<Long> roleIds = userModel.getRoleIds();
            List<Role> roleList = repository.findAllById(roleIds);
            List<String> roleNames = roleList.stream().filter(e -> e.getRoleStatus().equals(CommonState.ENABLED)).map(Role::getRoleName).collect(Collectors.toList());
            configs = configs.stream().filter(e -> roleNames.contains(e.getParamName())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(configs)) {
                multiCallConcNo = configs.get(0).getParamValue();
            }
        }
        return multiCallConcNo;
    }


    /**
     * Get personal info key string.
     *
     * @param businessNo the business no
     * @return the string
     */
    public String getPersonalInfoKey(String businessNo){
        return DistributedLockConstant.MULTICALL_PERSONAL_INFO+businessNo;
    }

    /**
     * Save mutlti personal.
     *
     * @param businessNo  the business no
     * @param personalMap the personal map
     */
    public void saveMutltiPersonal(String businessNo,Map<String,MultiCallPersonalBo> personalMap){
        //缓存联系人信息
        String personalInfoKey = getPersonalInfoKey(businessNo);
        jacksonObjectRedisTemplate.opsForValue().set(personalInfoKey,JSON.toJSONString(personalMap),60L, TimeUnit.MINUTES);

    }


    private List<MultiCallPhoneInfoBo> callOutFrequencyControl(List<MultiCallPhoneInfoBo> multiCallPhoneInfoBos, String operator,String circuitType, String telService) {
        multiCallPhoneInfoBos.forEach(e -> e.setCallId(ShortUUID.generateCallId()));
        List<CallAssistBo> callAssistBos = buildCallAssistBos(multiCallPhoneInfoBos, operator,circuitType);
        // 调用呼叫辅助的外呼控制功能
        List<CallAssistBo> results = null;
        try{
            results = callAssistService.callOutFrequencyControl(callAssistBos,telService);
        }catch (CjjServerException cjjServerException){
            if(CircuitTypeEnum.ADJUST.getCode().equals(circuitType)||CircuitTypeEnum.SIM.getCode().equals(circuitType)){
                throw cjjServerException;
            }
            //熔断+开关  走兜底逻辑
            if(switchConfigs.getAresCcallassistBound().intValue()==0){
                log.info("一键外呼走老逻辑前:{}", multiCallPhoneInfoBos.size());
                results = callOutFrequencyControlV1(multiCallPhoneInfoBos);
            }else{
                throw cjjServerException;
            }

        }
        Map<String, CallAssistBo> resultMap = results.stream().collect(Collectors.toMap(CallAssistBo::getBizSerial, e -> e, (oldValue, newValue) -> oldValue));
        // 根据呼叫辅助服务返回的结果过滤出可外呼的呼叫辅助对象
        return multiCallPhoneInfoBos.stream()
                .filter(e -> {
                    CallAssistBo callAssistBo = resultMap.get(e.getCallId());
                    Boolean isAllowCall = callAssistBo != null && callAssistBo.getIsAllowCall() != null && callAssistBo.getIsAllowCall()&&StringUtils.isNotBlank(callAssistBo.getPhoneCircuitPrefix());
                    if (isAllowCall) {
                        //当云电话外呼，且没有外显号码，则过滤掉
                        if(circuitType.equals(CircuitTypeEnum.SIM.getCode())&&StringUtils.isBlank(callAssistBo.getCallingNumber())){
                            return false;
                        }
                        e.setPhoneCircuitPrefix(callAssistBo.getPhoneCircuitPrefix());
                        e.setCallingNumber(callAssistBo.getCallingNumber());
                        e.setBusinessCode(callAssistBo.getBusinessCode());
                        return true;
                    } else {
                        return false;
                    }
                }).collect(Collectors.toList());
    }



    private List<CallAssistBo> buildCallAssistBos(List<MultiCallPhoneInfoBo> multiCallPhoneInfoBos, String operator,String circuitType) {
        return multiCallPhoneInfoBos.stream().map(e -> CallAssistBo.builder()
                .bizSerial(e.getCallId())
                .phone(e.getContValue())
                .outBoundScenes(MULTI_CALL.name())
                .operator(operator)
                .caseNumber(e.getCaseNumber())
                .contId(e.getId())
                .circuitType(circuitType)
                .build()).collect(Collectors.toList());
    }



    private List<CallAssistBo> callOutFrequencyControlV1(List<MultiCallPhoneInfoBo> multiCallPhoneInfoBos) {
        List<CallAssistBo> results = new ArrayList<>();
        CallAssistBo callAssistBo = null;
        for (MultiCallPhoneInfoBo mu : multiCallPhoneInfoBos){
            callAssistBo = new CallAssistBo();
            callAssistBo.setBizSerial(mu.getCallId());
            callAssistBo.setCaseNumber(mu.getCaseNumber());
            callAssistBo.setPhone(mu.getContValue());
            callAssistBo.setContId(mu.getId());
            results.add(callAssistBo);
        }
        CountDownLatch latch = new CountDownLatch(results.size());
        results.forEach(e -> {
            try{
                callAssisTaskExecutor.execute(() -> setCallAssistBo(e, latch));
            } catch (Exception e2) {
                log.warn("setCallAssistBo：设置呼叫辅助对象字段异常", e2);
                latch.countDown();
            }
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("设置呼叫辅助对象字段error", e);
        }
        return results;
    }

    /**
     * Set call assist bo.
     *
     * @param callAssistBo the call assist bo
     * @param latch        the latch
     */
    public void setCallAssistBo(CallAssistBo callAssistBo,CountDownLatch latch){
        try{
            plcCallRecordServer.callOutFrequencyControlV1(callAssistBo);
        }finally {
            latch.countDown();
        }
    }

    /**
     * Query contact by uid and phone list.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the list
     */
    public List<PersonalContactResponse> queryContactByUidAndPhone(String uid, String phone) {
        CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
        if(caseInfo != null ){
            List<PersonalContact> byCaseNumberAndContValue = personalContactRepository.findByCaseNumberAndContValue(caseInfo.getCaseNumber(), phone);
            if(!CollectionUtils.isEmpty(byCaseNumberAndContValue)){
                List<PersonalContactResponse> result = new ArrayList<>(byCaseNumberAndContValue.size());
                for (PersonalContact personalContact:byCaseNumberAndContValue) {
                    PersonalContactResponse personalContactResponse =new PersonalContactResponse();
                    personalContactResponse.setContName(personalContact.getContName());
                    result.add(personalContactResponse);
                }
                return result;
            }
        }
        return null;

    }

    /**
     * Creat mult task json object.
     *
     * @param plcMultiCallTask the plc multi call task
     * @param userModel        the user model
     * @return the json object
     */
    public JSONObject creatMultTask(PlcMultiCallTask plcMultiCallTask,UserModel userModel){
        JSONObject result = new JSONObject();
        if (!MultiCallTaskStatusEnum.INIT.name().equals(plcMultiCallTask.getStatus())){
            result.put("result",1);
            result.put("description","一键外呼任务状态不对");
            return result;
        }
        List<PlcMultiCallStatus> list = plcMultiCallStatusRepository.findByBatchNoList(plcMultiCallTask.getBusinessNo());

        List<String> caseNumbers = list.stream().map(e -> e.getCaseNumber()).distinct().collect(Collectors.toList());
        List<CaseInfo> caseInfos = caseInfoRepository.findByCaseNumberIn(caseNumbers);
        Map<String,CaseInfo> caseMap = caseInfos.stream().collect(Collectors.toMap(CaseInfo::getCaseNumber, e -> e));
        JSONArray jsonArray = new JSONArray();
        JSONObject jsonObject = null;
        for(PlcMultiCallStatus plcMultiCallStatus:list){
            if(!"-1".equals(plcMultiCallStatus.getCodeStatus())){
                continue;
            }
            CaseInfo tempCaseInfo = caseMap.get(plcMultiCallStatus.getCaseNumber());
            jsonObject = new JSONObject();
            jsonObject.put("contId", plcMultiCallStatus.getContId());
//            if(tempCaseInfo!=null){
//                jsonObject.put("customerName", tempCaseInfo.getCustomerName());
//            }

            String phone = plcMultiCallStatus.getCircuitPrefix() + plcMultiCallStatus.getContValue();
            jsonObject.put("customerNumber", phone);
            jsonObject.put("customerNumIsEncode", "0");
            jsonObject.put("customerTarget", "SSG");
            if(StringUtils.isNotBlank(plcMultiCallStatus.getCallingNumber())){
                jsonObject.put("cpnNum", plcMultiCallStatus.getCallingNumber());
            }
            // 自定义传递数据
            Map<String, String> customerDataMap = new HashMap<>();
            customerDataMap.put("callType", "8");
            customerDataMap.put("callId", plcMultiCallStatus.getCallId());
            customerDataMap.put("callNumber", phone);
            customerDataMap.put("caseNumber", plcMultiCallStatus.getCaseNumber());
            customerDataMap.put("contId", plcMultiCallStatus.getContId().toString());
            if(tempCaseInfo!=null){
                customerDataMap.put("uid", tempCaseInfo.getUid());
            }
            customerDataMap.put("inboundBusinessCode",plcMultiCallStatus.getCircuitScene());
            // 获取闪信模板号
            String flashLetterTemplateNo = constantConfigService.tyrGetFlashLetterTemplateNo(plcMultiCallStatus.getCircuitPrefix());
            // 是否需要发送闪信：YES-是，NO-否
            String isNeedSendFlashLetter = StringUtils.isBlank(flashLetterTemplateNo) ? CommonFlag.NO.name() : CommonFlag.YES.name();
            // 组装闪信字段
            customerDataMap.put("isNeedSendFlashLetter", isNeedSendFlashLetter);
            jsonObject.put("userData", customerDataMap);
            // 新增电话流水 --亿讯回调时需要callId
            jsonArray.add(jsonObject);


            CallRecordBo callRecordBo = new CallRecordBo();
            callRecordBo.setCallId(plcMultiCallStatus.getCallId());
            callRecordBo.setCallType("8");
            callRecordBo.setDnis(phone);
            threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
        }
        MultiCallRequest request = new MultiCallRequest();
        request.setAgentId(userModel.getAgentId());
        request.setCustomers(jsonArray);
        request.setCampaignName(plcMultiCallTask.getBusinessNo());
        request.setConcurrent(plcMultiCallTask.getConcurrent());

        String url = baseUrl + creatMultCallUrl;
        log.info("调用亿讯创建任务请求url是:{},请求参数是：{}", url, JSON.toJSONString(request));
        String response = HttpUtil.doPostJson(url, JSON.toJSONString(request));
        log.info("调用亿讯创建任务返回：{}", response);
        JSONObject obj = JSONObject.parseObject(response);
        if(Objects.isNull(obj) || Objects.isNull(obj.getInteger("result"))||obj.getInteger("result")!=0){
            result.put("result",1);
            result.put("description","调用亿迅创建一键外呼任务失败");
//            plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FAIL.name());
//            plcMultiCallTaskRepository.save(plcMultiCallTask);
//            plcMultiCallStatusRepository.updateStatusByBatchNum(plcMultiCallTask.getBusinessNo());
            return result;
        }
        String batchRequestId = obj.getJSONObject("data").getString("batchRequestId");
        plcMultiCallTask.setCampaignId(batchRequestId);
        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.RUNNING.name());
        plcMultiCallTaskRepository.save(plcMultiCallTask);
        plcMultiCallStatusRepository.updateCampaignId(batchRequestId,plcMultiCallTask.getBusinessNo());

        result.put("result",0);
        result.put("description","成功");
        return result;
    }


    public JSONObject heccCreateMultTask(PlcMultiCallTask plcMultiCallTask,UserModel userModel){
        JSONObject result = new JSONObject();
        if (!MultiCallTaskStatusEnum.INIT.name().equals(plcMultiCallTask.getStatus())){
            result.put("result",1);
            result.put("description","一键外呼任务状态不对");
            return result;
        }
        List<PlcMultiCallStatus> list = plcMultiCallStatusRepository.findByBatchNoList(plcMultiCallTask.getBusinessNo());

        List<String> caseNumbers = list.stream().map(e -> e.getCaseNumber()).distinct().collect(Collectors.toList());
        List<CaseInfo> caseInfos = caseInfoRepository.findByCaseNumberIn(caseNumbers);
        Map<String,CaseInfo> caseMap = caseInfos.stream().collect(Collectors.toMap(CaseInfo::getCaseNumber, e -> e));
        List<SsgCustomerInfo> ssgCustomerInfos = new ArrayList<>();
        SsgCustomerInfo ssgCustomerInfo = null;
        int orderNum = 1;
        for(PlcMultiCallStatus plcMultiCallStatus:list){
            if(!"-1".equals(plcMultiCallStatus.getCodeStatus())){
                continue;
            }
            CaseInfo tempCaseInfo = caseMap.get(plcMultiCallStatus.getCaseNumber());
            ssgCustomerInfo = new SsgCustomerInfo();
            String phone = plcMultiCallStatus.getContValue();
            ssgCustomerInfo.setCustomerNumber(phone);
            ssgCustomerInfo.setDialPrefix(plcMultiCallStatus.getCircuitPrefix());
            ssgCustomerInfo.setCustomerNumIsEncode(0);
            ssgCustomerInfo.setCustomerName(tempCaseInfo.getCustomerName());
            if(StringUtils.isNotBlank(plcMultiCallStatus.getCallingNumber())){
               ssgCustomerInfo.setDisplayedNum(plcMultiCallStatus.getCallingNumber());
            }
            // 自定义传递数据
            JSONObject customerDataMap = new JSONObject();
            customerDataMap.put("callType", "8");
            customerDataMap.put("callId", plcMultiCallStatus.getCallId());
            customerDataMap.put("callNumber", phone);
            customerDataMap.put("caseNumber", plcMultiCallStatus.getCaseNumber());
            customerDataMap.put("contId", plcMultiCallStatus.getContId().toString());
            customerDataMap.put("uid", tempCaseInfo.getUid());
            customerDataMap.put("inboundBusinessCode",plcMultiCallStatus.getCircuitScene());
            customerDataMap.put("businessCode",plcMultiCallStatus.getCircuitScene());
            // 获取闪信模板号
            String flashLetterTemplateNo = constantConfigService.tyrGetFlashLetterTemplateNo(plcMultiCallStatus.getCircuitPrefix());
            // 是否需要发送闪信：YES-是，NO-否
            String isNeedSendFlashLetter = StringUtils.isBlank(flashLetterTemplateNo) ? CommonFlag.NO.name() : CommonFlag.YES.name();
            // 组装闪信字段
            customerDataMap.put("isNeedSendFlashLetter", isNeedSendFlashLetter);
            ssgCustomerInfo.setUserData(customerDataMap);
            ssgCustomerInfo.setOrderNum(orderNum);
            ssgCustomerInfo.setBusinessCallId(plcMultiCallStatus.getCallId());
            ssgCustomerInfos.add(ssgCustomerInfo);


            CallRecordBo callRecordBo = new CallRecordBo();
            callRecordBo.setCallId(plcMultiCallStatus.getCallId());
            callRecordBo.setCallType("8");
            callRecordBo.setDnis(phone);
            threadPoolTaskExecutor.execute(() -> phoneCircuitService.count(callRecordBo));
            orderNum++;
        }
        SsgCallRequestReq request = new SsgCallRequestReq();
        request.setAgentId(userModel.getAgentId() + Constants.CALL_CENTER_AGENT_PREFIX);
        request.setCustomers(ssgCustomerInfos);
        request.setCampaignName(plcMultiCallTask.getBusinessNo());
        request.setConcurrent(plcMultiCallTask.getConcurrent());
        request.setTenant(Constants.CALL_CENTER_TENANT);
        request.setAgentDn(userModel.getAgentExt());
        request.setNotificationUrl(configs.getHeccSsgCallbackUrl());
        log.info("调用呼叫中心创建任务请求 请求参数是：{}",JSON.toJSONString(request));
        ResultDto<SsgCallCreateResp> response = ssgFeignClient.ssgCreate(request);
        log.info("调用呼叫中心创建任务返回：{}", JSON.toJSONString(response));
        if(Objects.isNull(response) || !"000".equals(response.getCode())){
            result.put("result",1);
            result.put("description","调用呼叫中心创建一键外呼任务失败：" + response.getMessage());
            return result;
        }
        String batchRequestId = response.getData().getBatchRequestId();
        plcMultiCallTask.setCampaignId(batchRequestId);
        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.RUNNING.name());
        plcMultiCallTaskRepository.save(plcMultiCallTask);
        plcMultiCallStatusRepository.updateCampaignId(batchRequestId,plcMultiCallTask.getBusinessNo());
        result.put("result",0);
        result.put("description","成功");
        return result;
    }


    /**
     * 一键多呼调用发送闪信
     *
     * @param req req
     * @return CommonResult<?>
     */
    public CommonResult<?> sendFlashLetterWhenMultiCall(MultiCallSendFlashLetterRequest req) {
        // callId
        String callId = req.getCallId();
        // 查询一键多呼
        PlcMultiCallStatus plcMultiCallStatus = plcMultiCallStatusRepository.findByCallId(callId);
        if (plcMultiCallStatus == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        // 获取闪信模板号
        String flashLetterTemplateNo = constantConfigService.tyrGetFlashLetterTemplateNo(plcMultiCallStatus.getCircuitPrefix());
        // 是否需要发送闪信：YES-是，NO-否
        if (StringUtils.isBlank(flashLetterTemplateNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此任务不需要发送闪信，请检查后重试！");
        }
        // 联系人Id
        Long contId = plcMultiCallStatus.getContId();
        // 操作人Id
        Long operatorId = plcMultiCallStatus.getCreatedId();
        // 发送闪信
        SendFlashLetterRequest sendFlashLetterRequest = new SendFlashLetterRequest();
        // callId
        sendFlashLetterRequest.setCallId(callId);
        // 联系人Id
        sendFlashLetterRequest.setContId(contId);
        // 闪信短信模板
        sendFlashLetterRequest.setFlashLetterTemplateNo(flashLetterTemplateNo);
        // 操作人Id
        sendFlashLetterRequest.setOperatorId(operatorId);
        // 发送闪信
        return aresPlusFeignClient.sendFlashLetter(sendFlashLetterRequest);
    }

}
