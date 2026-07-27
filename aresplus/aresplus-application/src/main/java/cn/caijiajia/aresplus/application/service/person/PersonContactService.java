package cn.caijiajia.aresplus.application.service.person;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.PersonalContactConverter;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.service.CallAssistService;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.service.notary.FeatureStoreService;
import cn.caijiajia.aresplus.application.service.sms.PlcRedAlertService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.preson.PersonApprovalDataBo;
import cn.caijiajia.aresplus.domain.bo.preson.PersonApprovalSensitiveDataBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.NumStrategySaveRedisDTO;
import cn.caijiajia.aresplus.dto.common.NumberStrategyResultSortDto;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.enums.ContactSourceEnum;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.person.GetPersonalContactsReq;
import cn.caijiajia.aresplus.dto.req.person.PersonalContactRequest;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.person.AddPersonUploadResp;
import cn.caijiajia.aresplus.dto.vo.CustomerContactInfoVO;
import cn.caijiajia.aresplus.dto.vo.PhoneTypeRoleVo;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.bo.ContactDisplayBo;
import cn.caijiajia.collectionbase.common.Constants;
import cn.caijiajia.collectionbase.common.DistributedLockConstant;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.collectionbase.enums.PhoneType;
import cn.caijiajia.collectionbase.resp.MultiCallPersonalResp;
import cn.caijiajia.collectionbase.resp.PersonalContactsResponse;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.contactinfrastructure.common.resp.ResultDto;
import cn.caijiajia.contactinfrastructure.common.resp.WechatFriendRelationship;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerContactCollectionFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.infoconverter.common.resp.PhoneHomeResp;
import cn.caijiajia.infoconverter.feignclient.FakeMobileFeignClient;
import cn.caijiajia.infoconverter.feignclient.PhoneHomeFeignClient;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.magicquery.constant.FeatureIdTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.TypeReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PersonContactService {
    private static final String LOST_CONTACT_TAG = "失联辅助";
    private static final String LOST_CONTACT_DEFAULT_FLAG = "NO";


    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private PersonalContactMapper personalContactMapper;

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcCreditContactCheckLogMapper plcCreditContactCheckLogMapper;

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;

    @Autowired
    private PlcCaseDaycallMapper plcCaseDaycallMapper;

    @Autowired
    private PhoneHomeFeignClient phoneHomeFeignClient;

    @Autowired
    private ListhubApiFeignClient listhubApiFeignClient;

    @Autowired
    private Configs configs;
    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private FeatureStoreService featureStoreService;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Autowired
    private PlcRoleConstantRelationMapper plcRoleConstantRelationMapper;
    @Autowired
    private PortraitFeatureConfMapper portraitFeatureConfMapper;
    @Autowired
    private PlcCallRecordMapper plcCallRecordMapper;
    @Autowired
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Autowired
    private PlcContactAddApplyMapper plcContactAddApplyMapper;
    @Autowired
    private PlcUserMapper plcUserMapper;
    @Autowired
    private CallAssistService callAssistService;
    @Resource
    private OssService ossService;
    @Resource
    private Approval approval;
    @Resource
    private FakeMobileFeignClient fakeMobileFeignClient;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;

    @Resource(name = "personalContactTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Resource
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    @Resource(name = "numberStrategyTaskExecutor")
    private ThreadPoolTaskExecutor numberStrategyTaskExecutor;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private PlcNumberStrategyResultMapper plcNumberStrategyResultMapper;
    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;
    @Resource
    private PlcRedAlertService plcRedAlertService;
    @Resource
    private CustomerContactCollectionFeignClient customerContactCollectionFeignClient;
    @Resource
    private PersonalContactConverter personalContactConverter;

    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Autowired
    private PlcCloudMobileAccountMapper plcCloudMobileAccountMapper;
    @Autowired
    private PlcLostContactDetailMapper plcLostContactDetailMapper;
    @Autowired
    private PlcLostContactVirtualIdMapper plcLostContactVirtualIdMapper;

    /**
     * 获取个人联系人
     *
     * @param caseNumber caseNumber
     * @param needSort needSort
     * @param userModel userModel
     * @return return
     */
    public List<PersonalContactsResponse> getPersonalContacts(String caseNumber, Boolean needSort, UserModel userModel) {
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            return Lists.newArrayList();
        }
        List<PersonalContact> person = getPersonalList(Lists.newArrayList(caseNumber), userModel.getRoleIds(), false, false);

        return buildPersonalContactsResponses(caseNumber, needSort, userModel, person, caseInfo);
    }

    /**
     * 获取个人联系人通过策略
     *
     * @param req req
     * @return return
     */
    public List<PersonalContactsResponse> getPersonalContactsByNumberStrategy(GetPersonalContactsReq req) {
        String caseNumber = req.getCaseNumber();
        Boolean needSort = req.getNeedSort();
        UserModel userModel = new UserModel();
        userModel.setUserId(req.getUserId());
        userModel.setRoleIds(req.getRoleIds());
        userModel.setSelectTenantCode(req.getSelectTenantCode());
        userModel.setUserName(req.getUserName());
        if (StringUtils.isNotBlank(req.getDepartmentType())) {
            userModel.setDepartmentType(DepartmentType.valueOf(req.getDepartmentType()));
        }
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            return Lists.newArrayList();
        }
        //判断是否走策略
        Integer showNumberStrategySwitch = switchConfigs.getShowNumberStrategySwitch();
        boolean strategy = showNumberStrategySwitch == 1;
        List<PersonalContact> personList = getPersonalList(Lists.newArrayList(caseNumber), req.getRoleIds(), strategy, false);
        if (CollectionUtils.isEmpty(personList)) {
            return appendLostContactContacts(caseNumber, caseInfo.getUid(), Lists.newArrayList(), userModel);
        }
        if(showNumberStrategySwitch == 0){
            return buildPersonalContactsResponses(caseNumber, needSort, userModel, personList, caseInfo);
        }
        //判断操作人是否再配置中，如果里面的第一个为0，就说明全面放开
        List<Long> showNumberStrategyGrayscale = configs.getShowNumberStrategyGrayscale();
        Long userId = userModel.getUserId();
        if(CollectionUtils.isEmpty(showNumberStrategyGrayscale)){
            return buildPersonalContactsResponses(caseNumber, needSort, userModel, personList, caseInfo);
        }
        if(showNumberStrategyGrayscale.get(0) != 0 && !showNumberStrategyGrayscale.contains(userId)){
            return buildPersonalContactsResponses(caseNumber, needSort, userModel, personList, caseInfo);
        }
        //开始走策略
        List<PersonalContact> newPersonList = personList.stream().filter(personalContact -> {
            if(Objects.nonNull(personalContact.getShowStrategyFlag())){
                return personalContact.getShowStrategyFlag() == 1;
            }
            return false;
        }).collect(Collectors.toList());
        //过滤后，没有需要展示的数据之间返回
        if(CollectionUtils.isEmpty(newPersonList)){
            return appendLostContactContacts(caseNumber, caseInfo.getUid(), Lists.newArrayList(), userModel);
        }
        //因为策略需要空跑，所以
        if(showNumberStrategySwitch == 1){
            return getPersonalContactsResponses(needSort, userModel, caseInfo, newPersonList);
        } else {
            log.debug("策略空跑。userId：{}，caseNumber：{}", userId, caseNumber);
            CompletableFuture.runAsync(() -> getPersonalContactsResponses(needSort, userModel, caseInfo, newPersonList));
            return buildPersonalContactsResponses(caseNumber, needSort, userModel, personList, caseInfo);
        }

    }

    /**
     *getPersonalContactsResponses
     * @param needSort needSort
     * @param userModel userModel
     * @param caseInfo caseInfo
     * @param newPersonList newPersonList
     * @return List<PersonalContactsResponse>
     */
    private List<PersonalContactsResponse> getPersonalContactsResponses(Boolean needSort, UserModel userModel, CaseInfo caseInfo, List<PersonalContact> newPersonList) {
        Long userId = userModel.getUserId();
        String caseNumber = caseInfo.getCaseNumber();
        //判断redis前缀+caseNumber是否存在redis中
        String redisKey = RedisCacheKey.NUMBER_STRATEGY_SAVE_TIME.getCode() + caseNumber + "_" + userId;
        String redisRes = stringRedisTemplate.opsForValue().get(redisKey);
        log.info("getPersonalContactsResponses redisKey:{},redisRes:{}", redisKey, redisRes);
        //如果为空说明，是当天第一次调用，或者是之前的5min保护时间消失
        if(StringUtils.isEmpty(redisRes)){
            //先新增一个redis
            NumStrategySaveRedisDTO redisDTO = new NumStrategySaveRedisDTO();
            redisDTO.setNowResult(NumberStrategyRunStatus.RUNNING.name());
            Integer aresNumberStrategyRedisTime = configs.getAresNumberStrategyRedisTime();
            Integer aresplusNumberStrategyPartFailRedisTime = configs.getAresplusNumberStrategyPartFailRedisTime();
            stringRedisTemplate.opsForValue().set(redisKey, JSON.toJSONString(redisDTO), aresNumberStrategyRedisTime, RedisCacheKey.NUMBER_STRATEGY_SAVE_TIME.getTimeUnit());

            //预测量会很大，所以后面再加一个3位随机数，保证唯一性
            String bizSerialPrefix =  UUID.randomUUID().toString();
            //构建策略req
            List<RunBizFlowReq> reqList = new ArrayList<>();

            //获取案件上的uid
            String uidByCaseNumber = caseInfo.getUid();
            String aresShowNumberStrategyKey = configs.getAresShowNumberStrategyKey();
            for (int i = 0; i < newPersonList.size(); i++){
                //拼接策略参数
                PersonalContact bo = newPersonList.get(i);
                String connect = cn.caijiajia.aresplus.dto.common.Constants.CONNECT;
                String bizSerial = bizSerialPrefix + connect + caseNumber + connect + i;

                //构建策略参数
                reqList.add(getRunBizFlowReq(userModel, bizSerial, aresShowNumberStrategyKey, uidByCaseNumber, bo));
            }
            String userName = userModel.getUserName();

            //使用线程池调用策略
            List<Future<PlcNumberStrategyResult>> futureList = new ArrayList<>();
            //用线程池调用策略
            reqList.forEach(e -> {
                Callable<PlcNumberStrategyResult> task = () -> handleNumberStrategy(e, bizSerialPrefix, userName, caseNumber, uidByCaseNumber);
                try{
                    futureList.add(numberStrategyTaskExecutor.submit(task));
                } catch (Exception ex) {
                    log.warn("handleNumberStrategy：拒绝策略error", ex);
                    // 尝试解析错误信息
                    String message = ExceptionUtil.getMessageFromException(ex);
                    if (StringUtils.isBlank(message)) {
                        // 默认错误原因
                        message = ErrorResponseConstant.NUMBER_STRATEGY_ERROR;
                    }
                    PlcNumberStrategyResult numberStrategyResult = buildPlcNumberStrategyResult(e, null, NumberStrategyResultStatus.REJECT.getCode(), bizSerialPrefix, message, userName, uidByCaseNumber, caseNumber);
                    plcNumberStrategyResultMapper.insertSelective(numberStrategyResult);
                }
            });
            //获取结果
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
            //新改动批量插入
            try {
                plcNumberStrategyResultMapper.batchInsertSelective(resultList);
            } catch (Exception e) {
                log.warn("handleNumberStrategy：批量插入error", e);
                //如果插入报错，走兜底
                return buildPersonalContactsResponses(caseNumber, needSort, userModel, newPersonList, caseInfo);
            }
            //策略执行完毕，查询结果
            //获取err_msg为"兜底成功"的数据
            long count = resultList.stream().filter(e -> {
                if(NumberStrategyResultStatus.FAIL.getCode().equals(e.getStatus()) || Objects.equals(e.getErrorMsg(), cn.caijiajia.aresplus.dto.common.Constants.SUCCESS_NOTARY)){
                    return true;
                }
                return false;
            }).count();
            //如果不存在说明失败，或者resultList的长度等于
            if(CollectionUtils.isEmpty(resultList) || count == resultList.size()){
                //修改redis
                redisDTO.setNowResult(NumberStrategyRunStatus.FAIL.name());
                redisDTO.setNowBizSerial(bizSerialPrefix);
                log.info("策略执行完毕，查询结果失败，修改redis，redisKey：{}，redisValue：{}", redisKey, redisRes);
                stringRedisTemplate.opsForValue().set(redisKey, JSON.toJSONString(redisDTO), aresNumberStrategyRedisTime, RedisCacheKey.NUMBER_STRATEGY_SAVE_TIME.getTimeUnit());
                //走兜底
                return buildPersonalContactsResponses(caseNumber, needSort, userModel, newPersonList, caseInfo);
            } else {
                //说明是部分成功，这种情况下主逻辑不变，只是redis的保存时间改变
                Integer redisTimeout = aresNumberStrategyRedisTime;
                if(reqList.size() != resultList.size()){
                    redisTimeout = aresplusNumberStrategyPartFailRedisTime;
                }
                //修改redis
                redisDTO.setNowResult(NumberStrategyRunStatus.SUCCESS.name());
                redisDTO.setNowBizSerial(bizSerialPrefix);
                log.info("策略执行完毕，查询结果成功，修改redis，redisKey：{}，redisValue：{}", redisKey, redisRes);
                stringRedisTemplate.opsForValue().set(redisKey, JSON.toJSONString(redisDTO), redisTimeout, RedisCacheKey.NUMBER_STRATEGY_SAVE_TIME.getTimeUnit());
                List<PlcNumberStrategyResult> sucList = new ArrayList<>(resultList);
                //先过滤掉状态为失败的数据
                sucList = sucList.stream().filter(e -> {
                    if(NumberStrategyResultStatus.FAIL.getCode().equals(e.getStatus())){
                        return false;
                    }
                    return true;
                }).collect(Collectors.toList());
                return getPersonalContactsResponsesForStrategySuc(caseNumber, uidByCaseNumber, userModel, sucList, bizSerialPrefix);
            }
        } else {
            //如果不为空说明5min之内执行过
            NumStrategySaveRedisDTO dto = JSON.parseObject(redisRes, NumStrategySaveRedisDTO.class);
            //为空的保护校验 redis的特殊情况，对象存在，但是里面的字段都是空的
            if(Objects.isNull(dto) || checkRedisData(dto)){
                return buildPersonalContactsResponses(caseNumber, needSort, userModel, newPersonList, caseInfo);
            } else if(NumberStrategyRunStatus.RUNNING.name().equals(dto.getNowResult())){
                //说明号码策略还在跑，直接返回null
                return appendLostContactContacts(caseNumber, caseInfo.getUid(), Lists.newArrayList(), userModel);
            } else {
                //上次策略结果不为空，判断上次结果是否为成功，如果成功，直接返回上次结果，如果失败，走兜底逻辑
                if(NumberStrategyRunStatus.SUCCESS.name().equals(dto.getNowResult())){
                    //上次策略成功，直接返回上次结果
                    String nowBizSerial = dto.getNowBizSerial();
                    //根据流水号和caseNumber，可展示状态获取数据
                    List<PlcNumberStrategyResult> resultList = getNumStrategyResultByBizSerialAndCaseNumber(nowBizSerial, caseNumber);
                    //还有一种特殊情况，就是成功数据都是兜底成功
                    long count = resultList.stream().filter(e -> Objects.equals(e.getErrorMsg(), cn.caijiajia.aresplus.dto.common.Constants.SUCCESS_NOTARY)).count();
                    //都是兜底成功，走兜底逻辑
                    if(CollectionUtils.isEmpty(resultList) || count == resultList.size()){
                        return buildPersonalContactsResponses(caseNumber, needSort, userModel, newPersonList, caseInfo);
                    }
                    //策略成功，返回结果
                    return getPersonalContactsResponsesForStrategySuc(caseNumber, caseInfo.getUid(), userModel, resultList, nowBizSerial);
                } else {
                    //上次策略失败，走兜底逻辑
                    return buildPersonalContactsResponses(caseNumber, needSort, userModel, newPersonList, caseInfo);
                }
            }
        }
    }

    /**
     * 校验redis数据
     * @param dto dto
     * @return boolean
     */
    private boolean checkRedisData(NumStrategySaveRedisDTO dto) {
        //如果都为空
        return StringUtils.isAllEmpty(dto.getNowResult(), dto.getNowBizSerial());
    }

    /**
     * 构建策略请求参数
     * @param userModel userModel
     * @param bizSerial bizSerial
     * @param aresShowNumberStrategyKey aresShowNumberStrategyKey
     * @param uidByCaseNumber uidByCaseNumber
     * @param personalContact personalContact
     * @return RunBizFlowReq
     */
    private RunBizFlowReq getRunBizFlowReq(UserModel userModel, String bizSerial, String aresShowNumberStrategyKey, String uidByCaseNumber, PersonalContact personalContact) {
        String phone = personalContact.getContValue();
        String yes = CommonFlag.YES.toString();
        //统一参数
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        runBizFlowReq.setBizSerial(bizSerial);
        runBizFlowReq.setBizKey(aresShowNumberStrategyKey);
        runBizFlowReq.setTenant(userModel.getSelectTenantCode());
        Map<String, Object> fact = Maps.newHashMap();
        //策略特殊参数
        fact.put(Constants.UID, uidByCaseNumber);
        fact.put(Constants.CUS_NO, personalContact.getCaseNumber());
        fact.put(Constants.USER_TYPE, userModel.getDepartmentType().name());
        fact.put(Constants.USER_NAME, userModel.getUserName());
        fact.put(Constants.CALL_SCENE, CallSceneEnum.CUS_SCENE.getCode());
        fact.put(Constants.CONTACT_ID, personalContact.getId());
        fact.put(Constants.PHONE, phone);
        fact.put(Constants.CONTACT_NAME, personalContact.getContName());
        fact.put(Constants.CONTACT_RELATION, personalContact.getContactRelation());
        fact.put(Constants.SOCIAL_RELATION, personalContact.getSocialRelation());
        byte[] sha256 = DigestUtil.sha256(phone);
        String encodeMobile = HexUtil.encodeHexStr(sha256);
        fact.put(Constants.PHONE_SHA256, encodeMobile);
        fact.put(Constants.IS_PHONE_STOP, yes.equals(personalContact.getPausePhone()) ? 1 : 0);
        fact.put(Constants.IS_SMS_STOP, yes.equals(personalContact.getPauseSms()) ? 1 : 0);
        Date createdAt = personalContact.getCreatedAt();
        //创建时间
        if(Objects.nonNull(createdAt)){
            fact.put(Constants.CREATED_AT, DateUtils.convert2Str(createdAt, DateUtils.YMDHMS2));
        }
        //红警
        boolean exists = plcRedAlertService.redAlertExists(personalContact.getContValue());
        fact.put(Constants.IS_RED_ALERT,exists ? 1 : 0);
        runBizFlowReq.setFacts(fact);
        return runBizFlowReq;
    }

    private List<PersonalContactsResponse> getPersonalContactsResponsesForStrategySuc(String caseNumber, String uid, UserModel userModel, List<PlcNumberStrategyResult> resultList, String nowBizSerial) {
        log.info("caseNumber：{} 策略返回结果：{}", caseNumber, JSON.toJSONString(resultList));
        //如果不为空，排序和保留的规则
        //还要过滤是否可展示
        resultList = resultList.stream().filter(e -> e.getCusDisplayFlg() == 1).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(resultList)){
            log.warn("策略返回结果都为不展示，data：" + nowBizSerial);
            return appendLostContactContacts(caseNumber, uid, Lists.newArrayList(), userModel);
        }
        //排序
        resultList.sort(Comparator.comparingInt(PlcNumberStrategyResult::getIsSelf)
                .thenComparing(PlcNumberStrategyResult::getDisplayOrderScore)
                .thenComparingLong(PlcNumberStrategyResult::getContactId).reversed());
        //保留规则是本人的全保留，第三方联系人取topX
        // 取topx时，取数据id最大的一个
        AtomicInteger topX = new AtomicInteger(0);
        resultList.stream().min(Comparator.comparing(PlcNumberStrategyResult::getTopDisplayNum)).ifPresent(e -> topX.set(e.getTopDisplayNum() == null ? 0 : e.getTopDisplayNum() ));

        //分组
        Map<Integer, List<PlcNumberStrategyResult>> listMap = resultList.stream().collect(Collectors.groupingBy(PlcNumberStrategyResult::getIsSelf, Collectors.toList()));
        List<PlcNumberStrategyResult> selfList = listMap.get(1);
        List<PlcNumberStrategyResult> zeroList =  listMap.get(0);
        List<PlcNumberStrategyResult> noSelfList = listMap.get(-1);
        //获取topX
        int topXInt = topX.get();
        int zeroListSize = !CollectionUtils.isEmpty(zeroList) ? zeroList.size() : 0;
        //展示第三方人员，对比topX和可展示的第三方的数据长度，取最小值
        int relationTagFlagCount = Math.min(topXInt, zeroListSize);
        //特殊情况successList的长度小于topX
        if(!CollectionUtils.isEmpty(zeroList) && zeroList.size() > topXInt){
            zeroList = zeroList.subList(0, topXInt);
        }
        //重新组装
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
        //获取关系标签
        log.info("过滤后的策略返回结果：" + JSONObject.toJSONString(newResultList));
        int highCount = BigDecimal.valueOf(relationTagFlagCount)
                .multiply(BigDecimal.valueOf(cn.caijiajia.aresplus.dto.common.Constants.ZERO_POINT_THREE))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        int midCount = BigDecimal.valueOf(relationTagFlagCount)
                .multiply(BigDecimal.valueOf(cn.caijiajia.aresplus.dto.common.Constants.ZERO_POINT_FOUR))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        //有一种特殊情况，那就是count为1
        if(relationTagFlagCount == 1){
            highCount = 1;
        }
        List<NumberStrategyResultSortDto> sortDtos = new ArrayList<>(newResultList.size());
        //策略返回的临时字段
        for(int i = 0; i < newResultList.size(); i++){
            NumberStrategyResultSortDto sortDto = new NumberStrategyResultSortDto();
            PlcNumberStrategyResult strategyResult = newResultList.get(i);
            BeanUtils.copyProperties(strategyResult, sortDto);
            sortDto.setSortNumber(i);
            if(strategyResult.getIsSelf() == 0){
                if(highCount != 0){
                    sortDto.setRelationTag("高");
                    highCount--;
                } else if(midCount != 0){
                    sortDto.setRelationTag("中");
                    midCount--;
                } else {
                    sortDto.setRelationTag("低");
                }

                //判断后，再抹去是否展示
                if(strategyResult.getRelationTagFlag() == 0){
                    sortDto.setRelationTag("");
                }
            }
            //策略返回的临时字段
            String extendedFields = strategyResult.getExtendedFields();
            buildNumberStrategyFields(extendedFields, sortDto);

            sortDtos.add(sortDto);
        }
        //构建返回结果
        return buildPersonalContactsResponsesForNumberStrategy(caseNumber, uid, userModel, sortDtos);
    }

    /**
     * 策略返回字段转换
     * @param extendedFields extendedFields
     * @param sortDto sortDto
     */
    private void buildNumberStrategyFields(String extendedFields, NumberStrategyResultSortDto sortDto) {
        if(StringUtils.isEmpty(extendedFields)) {
            return;
        }
        //再转换为map
        Map<String, String> extendedFieldMap = JSONObject.parseObject(extendedFields, Map.class);
        List<String> numberStrategyFields = configs.getNumberStrategyFields();
        //"answerCount","callCount","callMax" 顺序不能变
        sortDto.setAnswerCount(extendedFieldMap.get(numberStrategyFields.get(0)));
        sortDto.setCallCount(extendedFieldMap.get(numberStrategyFields.get(1)));
        sortDto.setCallMax(extendedFieldMap.get(numberStrategyFields.get(2)));
    }

    /**
     * 策略执行
     * @param runBizFlowReq runBizFlowReq
     * @param bizSerialPrefix bizSerialPrefix
     * @param userName userName
     * @return PlcNumberStrategyResult
     */
    private PlcNumberStrategyResult handleNumberStrategy(RunBizFlowReq runBizFlowReq, String bizSerialPrefix, String userName, String caseNumber, String uid) {
        //策略执行
        //策略的执行时间不能大于1s
        Integer timeout = configs.getAresNumberStrategyTimeout();
        RunBizFlowResp runBizFlowResp = null;
        PlcNumberStrategyResult result = null;
        try {
            runBizFlowResp = ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> collectionengineFeignClient.runBizFlow(runBizFlowReq), runBizFlowReq.getUid(), timeout);
            //有返回值构建 PlcNumberStrategyResult
            result = buildPlcNumberStrategyResultWithSuc(runBizFlowReq, runBizFlowResp, NumberStrategyResultStatus.SUCCESS.getCode(), bizSerialPrefix, userName, uid, caseNumber);
            //策略执行成功，如果返回展示联系人信息，要把推荐分更新到联系人表
            personalContactMapper.updateRelationScore(result.getContactId(), result.getDisplayOrderScore());
        } catch (Exception e) {
            log.warn("策略执行异常，data：" + JSONObject.toJSONString(runBizFlowReq), e);
            // 尝试解析错误信息
            String message = ExceptionUtil.getMessageFromException(e);
            if (StringUtils.isBlank(message)) {
                // 默认错误原因
                message = ErrorResponseConstant.NUMBER_STRATEGY_ERROR;
            }
            result = buildPlcNumberStrategyResult(runBizFlowReq, runBizFlowResp, NumberStrategyResultStatus.FAIL.getCode(), bizSerialPrefix, message, userName, uid, caseNumber);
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
    private PlcNumberStrategyResult buildPlcNumberStrategyResultWithSuc(RunBizFlowReq runBizFlowReq, RunBizFlowResp runBizFlowResp, String status, String bizSerialPrefix, String userName , String uid , String caseNumber) {
        return buildPlcNumberStrategyResult(runBizFlowReq, runBizFlowResp, status, bizSerialPrefix, null, userName, uid , caseNumber);
    }

    /**
     * 构建策略结果
     * @param runBizFlowReq runBizFlowReq
     * @param runBizFlowResp runBizFlowResp
     * @param status numberStrategyResultStatus
     * @param bizSerialPrefix bizSerialPrefix
     * @param msg msg
     * @return PlcNumberStrategyResult String jsonString = "{\"contact_model_score\":\"\",\"phone_status\":\"\",\"off_dev_black_list_label\":\"\",\"off_dev_callrate_total_dp\":\"\",\"phone_code\":\"\"}";
     */
    private PlcNumberStrategyResult buildPlcNumberStrategyResult(RunBizFlowReq runBizFlowReq, RunBizFlowResp runBizFlowResp, String status, String bizSerialPrefix, String msg, String userName, String uid , String caseNumber) {
       //获取请求参数
        Map<String, Object> reqFacts = runBizFlowReq.getFacts();
        String socialRelation = null;
        String contactRelation = null;
        Long contId = null;
        //获取参数
        try {
            socialRelation = Objects.nonNull(reqFacts.get(Constants.SOCIAL_RELATION)) ? String.valueOf(reqFacts.get(Constants.SOCIAL_RELATION)) : null;
            contactRelation = Objects.nonNull(reqFacts.get(Constants.CONTACT_RELATION)) ? String.valueOf(reqFacts.get(Constants.CONTACT_RELATION)) : null;
            contId = Objects.nonNull(reqFacts.get(Constants.CONTACT_ID)) ? (Long) reqFacts.get(Constants.CONTACT_ID) : null;
        } catch (Exception e) {
            log.warn("字段转换异常userName：{}, caseNumber：{}", userName, caseNumber, e);
        }
        //构建结果
        PlcNumberStrategyResult numberStrategyResult = new PlcNumberStrategyResult();
        numberStrategyResult.setBizSerial(runBizFlowReq.getBizSerial());
        numberStrategyResult.setCallScene(CallSceneEnum.CUS_SCENE.getCode());
        numberStrategyResult.setStatus(status);
        numberStrategyResult.setUid(uid);
        numberStrategyResult.setBizSerialPrefix(bizSerialPrefix);
        numberStrategyResult.setOperatorUserName(userName);
        numberStrategyResult.setCaseNumber(caseNumber);
        numberStrategyResult.setContactId(contId);
        numberStrategyResult.setSocialRelation(socialRelation);
        numberStrategyResult.setContactRelation(contactRelation);
        //策略执行成功
        if(NumberStrategyResultStatus.SUCCESS.getCode().equals(status)){
            Map<String, Object> facts = runBizFlowResp.getFacts();
            Object output = facts.get(cn.caijiajia.aresplus.dto.common.Constants.OUTPUT);
            ContactDisplayBo displayBo =JSONObject.parseObject(JSONObject.toJSONString(output), ContactDisplayBo.class);
            Integer isSelf = displayBo.getIs_self();
            BigDecimal displayOrderScore = displayBo.getDisplay_order_score();
            numberStrategyResult.setContactId(displayBo.getContact_id());
            numberStrategyResult.setContactRelation(displayBo.getContact_relation());
            numberStrategyResult.setCusDisplayFlg(displayBo.getCus_display_flg());
            numberStrategyResult.setIsAllowCall(displayBo.getIs_allow_call());
            numberStrategyResult.setIsSelf(isSelf);
            numberStrategyResult.setCaseNumber(displayBo.getCus_no());
            numberStrategyResult.setTopDisplayNum(displayBo.getCus_display_num());
            numberStrategyResult.setSocialRelation(displayBo.getSocial_relation());
            numberStrategyResult.setRelationTagFlag(displayBo.getRelation_tag_flag());
            numberStrategyResult.setIsShowCredit(displayBo.getCredit_data_flag());
            numberStrategyResult.setPhoneFeatures(displayBo.getPhone_features());
            //策略执行成功，如果返回展示联系人信息，要把推荐分更新到联系人表
            if(1 == isSelf){
                BigDecimal multiply = displayOrderScore.multiply(BigDecimal.valueOf(100));
                numberStrategyResult.setDisplayOrderScore(multiply);
            } else {
                numberStrategyResult.setDisplayOrderScore(displayOrderScore);
            }
            //新逻辑新增三个字段
            List<String> numberStrategyFields = configs.getNumberStrategyFields();
            //构成对应的map
            Map<String, String> numberStrategyFieldMap = new HashMap<>();
            for (String numberStrategyField : numberStrategyFields) {
                numberStrategyFieldMap.put(numberStrategyField, facts.get(numberStrategyField) == null ? "" : facts.get(numberStrategyField).toString());
            }
            //把map转换成json字符串
            numberStrategyResult.setExtendedFields(JSONObject.toJSONString(numberStrategyFieldMap));
        } else {
            //策略执行失败        fact.put(Constants.CONTACT_RELATION, personalContact.getContactRelation());
            numberStrategyResult.setErrorMsg(msg);
        }
        //有一种特殊情况就是本人的数据返回的失败，需要特殊处理 本人(注册号码)
        if ("本人(注册号码)".equals(contactRelation) && NumberStrategyResultStatus.FAIL.getCode().equals(status) && contId != null) {
            //把状态改为成功
            numberStrategyResult.setStatus(NumberStrategyResultStatus.SUCCESS.getCode());
            numberStrategyResult.setErrorMsg(cn.caijiajia.aresplus.dto.common.Constants.SUCCESS_NOTARY);
            numberStrategyResult.setTopDisplayNum(999);
            numberStrategyResult.setCusDisplayFlg(1);
            numberStrategyResult.setDisplayOrderScore(BigDecimal.valueOf(1000000.000000));
            numberStrategyResult.setRelationTagFlag(0);
            numberStrategyResult.setIsSelf(1);
            numberStrategyResult.setIsShowCredit(1);
        }
        //构建联系人信息
        return numberStrategyResult;
    }

    /**
     * 根据策略来构建联系人信息
     *
     * @param caseNumber caseNumber
     * @param userModel userModel
     * @param sortDtos sortDtos
     * @return return
     */
    private List<PersonalContactsResponse> buildPersonalContactsResponsesForNumberStrategy(String caseNumber, String uid, UserModel userModel, List<NumberStrategyResultSortDto> sortDtos) {
        // 查系统进线配置
        String inboundTagDay = constantConfigRepository.queryParamValueByCode(Constants.inboundTagDay);
        //联系人名称替换特殊字符
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        //直辖市
        List<String> aresMunicipality = configs.getAresMunicipality();
        //资信产品授权Token
        String creditToken = configs.getCreditToken();
        //资信号码标签
        Map<String, String> mobileStatus = configs.getCreditMobileStatus();
        //号码标签开关
        String numberLabelSwitch = constantConfigRepository.queryParamValueByCode(Constants.numberLabelSwitch);
        //今日已拨已接
        String today = DateUtils.convert2Str(DateUtils.currentDay(), DateUtils.YMD);
        List<PlcCaseDaycall> caseDaycallList = plcCaseDaycallMapper.findByCaseNumber(caseNumber, today);
        Map<String, List<PlcCaseDaycall>> caseDaycallMap = caseDaycallList.stream().collect(Collectors.groupingBy(PlcCaseDaycall::getPhone));
        //构建联系人信息
        CopyOnWriteArrayList<PersonalContactsResponse> personalContactsResponses = new CopyOnWriteArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(sortDtos.size());
        //线程池执行
        for (NumberStrategyResultSortDto numberStrategyResultSortDto : sortDtos) {
            taskExecutor.execute(() -> {
                buildPersonalContactsResponseForNumberStrategy(numberStrategyResultSortDto,
                        userModel,
                        aresMunicipality,
                        aresPersonContactSpecialSymbols,
                        inboundTagDay,
                        creditToken,
                        mobileStatus,
                        caseDaycallMap,
                        personalContactsResponses,
                        numberLabelSwitch,
                        countDownLatch);
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("工作台-联系人列表查询失败:", e);
            return appendLostContactContacts(caseNumber, uid, Lists.newArrayList(), userModel);
        }

        //排序
        List<PersonalContactsResponse> personalContactsResponseList = personalContactsResponses.stream().sorted(Comparator.comparing(PersonalContactsResponse::getSortLevel)).collect(Collectors.toList());
        //查名单
        setListHubTagValue(personalContactsResponseList, userModel.getSelectTenantCode());
        //设置微信状态
        setWechatStatus(personalContactsResponseList,caseNumber,userModel.getUserName());
        // 返回给前端前处理手机号脱敏
        personalContactsResponseList.forEach(r -> {
            if (StringUtils.isNotBlank(r.getContValue())) {
                r.setSecCode("");
                r.setContValue(PrivacyUtil.encryptMobile(r.getContValue()));
            }
        });
        return appendLostContactContacts(caseNumber, uid, personalContactsResponseList, userModel);
    }

    /**
     * 设置微信状态
     * 此方法用于根据个人联系人响应列表、案件编号和真实姓名来设置微信状态
     * 它可能涉及到更新或显示微信状态的操作，具体取决于个人联系人信息和案件上下文
     *
     * @param personalContactsResponseList 个人联系人响应列表，包含与案件相关的个人联系人信息
     * @param caseNumber 案件编号，用于标识特定案件
     * @param realName 真实姓名，用于与案件关联的真实姓名信息
     */
    public void setWechatStatus(List<PersonalContactsResponse> personalContactsResponseList,String caseNumber,String realName){
        //判断开关
        if(switchConfigs.getQueryWechatFriendStatusSwitch()==1||CollectionUtils.isEmpty(personalContactsResponseList)){
            return;
        }
        try{
            //判断当前是否绑定微信
//            PlcCloudMobileAccount checkAccount = plcCloudMobileAccountMapper.selectByStaffUserName(realName, DeleteStatus.NO.getCode());
//            if(checkAccount==null){
//                return;
//            }
            //查询当前案件绑定的微信
            String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
            HttpClientThreadLocal.setConnectTimeout(2000);
            HttpClientThreadLocal.setReadTimeout(2000);
            ResultDto<List<WechatFriendRelationship>> resultDto = cloudWorkPhoneFeignClient.getWeChatFriends(uid);
            //判断结果
            if(!"000".equals(resultDto.getCode())){
                return;
            }
            Map<String,Boolean> resultMap = new HashMap<>();
            //循环处理结果
            resultDto.getData().stream().forEach(r->{
                if(resultMap.get(r.getCustPhoneSha256())==null){
                    resultMap.put(r.getCustPhoneSha256(), r.getIsValid());
                }else if(r.getIsValid()){
                    resultMap.put(r.getCustPhoneSha256(), r.getIsValid());
                }
            });
            //处理结果
            personalContactsResponseList.stream().forEach(r->{
                byte[] sha256 = DigestUtils.sha256(r.getContValue());
                String encodeMobile = HexUtil.encodeHexStr(sha256);
                Boolean booleanValue = resultMap.get(encodeMobile);
                if(booleanValue!=null){
                    //绑定
                    if(booleanValue){
                        r.setWechatStatus(WechatStatusEnum.FRIEND.name());
                    }else{
                        r.setWechatStatus(WechatStatusEnum.DEL_FRIEND.name());
                    }
                }else{
                    r.setWechatStatus(WechatStatusEnum.NOT_FRIEND.name());
                }

            });
        }catch (Exception e){
            log.warn("setWechatStatus error,caseNumber:{}",caseNumber,e);
        }


    }

    /**
     * 根据流水号和caseNumber，可展示状态获取数据
     *
     * @param preBizSerial preBizSerial
     * @param caseNumber caseNumber
     * @return List<PlcNumberStrategyResult>
     */
    private List<PlcNumberStrategyResult> getNumStrategyResultByBizSerialAndCaseNumber(String preBizSerial, String caseNumber) {
        //查询流水号
        PlcNumberStrategyResultExample example = new PlcNumberStrategyResultExample();
        example.createCriteria().andBizSerialPrefixEqualTo(preBizSerial)
                .andCaseNumberEqualTo(caseNumber)
                .andStatusEqualTo(NumberStrategyResultStatus.SUCCESS.getCode());
        return plcNumberStrategyResultMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 构建个人联系人响应
     *
     * @param caseNumber caseNumber
     * @param needSort needSort
     * @param userModel userModel
     * @return List<PersonalContactsResponse>
     */
    private List<PersonalContactsResponse> buildPersonalContactsResponses(String caseNumber, Boolean needSort, UserModel userModel, List<PersonalContact> person, CaseInfo caseInfo) {
        // 查系统进线配置
        String inboundTagDay = constantConfigRepository.queryParamValueByCode(Constants.inboundTagDay);
        //联系人名称替换特殊字符
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        //直辖市
        List<String> aresMunicipality = configs.getAresMunicipality();
        //资信产品授权Token
        String creditToken = configs.getCreditToken();
        //资信号码标签
        Map<String, String> mobileStatus = configs.getCreditMobileStatus();
        //权限code/排序code
        List<ConstantConfig> constantConfigList = constantConfigRepository.findByParentParamCode(Constants.Contact_Relation_Order);
        Map<String, List<ConstantConfig>> sortConfigMap = constantConfigList.stream().collect(Collectors.groupingBy(ConstantConfig::getParamName));
        //号码标签开关
        String numberLabelSwitch = constantConfigRepository.queryParamValueByCode(Constants.numberLabelSwitch);
        //今日已拨已接
        String today = DateUtils.convert2Str(DateUtils.currentDay(), DateUtils.YMD);
        List<PlcCaseDaycall> caseDaycallList = plcCaseDaycallMapper.findByCaseNumber(caseNumber, today);
        Map<String, List<PlcCaseDaycall>> caseDaycallMap = caseDaycallList.stream().collect(Collectors.groupingBy(PlcCaseDaycall::getPhone));
        //构建联系人响应
        CopyOnWriteArrayList<PersonalContactsResponse> personalContactsResponses = new CopyOnWriteArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(person.size());
        for (PersonalContact personalContact : person) {
            taskExecutor.execute(() -> {
                buildPersonalContactsResponse(personalContact,
                                caseInfo.getUid(),
                                aresMunicipality,
                                aresPersonContactSpecialSymbols,
                                sortConfigMap,
                                inboundTagDay,
                                creditToken,
                                mobileStatus,
                                caseDaycallMap,
                                personalContactsResponses,
                                numberLabelSwitch,
                                countDownLatch);
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("工作台-联系人列表查询失败:", e);
            return appendLostContactContacts(caseNumber, caseInfo.getUid(), Lists.newArrayList(), userModel, constantConfigList);
        }
        //排序
        List<PersonalContactsResponse> oldResponse = new ArrayList<>(personalContactsResponses);
        List<PersonalContactsResponse> personalContactsResponseList = new ArrayList<>(oldResponse);
        // 需要排序
        try {
            if (needSort) {
                log.debug("before sort,caseNumber:{},resp:{}", caseNumber, personalContactsResponses);
                //过滤排序等级为空的联系人
                personalContactsResponseList = personalContactsResponses.stream().filter(response -> Objects.nonNull(response.getSortLevel())).collect(Collectors.toList());
                log.debug("sort level,caseNumber:{},resp:{}", caseNumber, personalContactsResponseList);
                // 权限控制
                if (switchConfigs.getAresPhoneAuthControl() == 1) {
                    dealPhoneByAuth(personalContactsResponseList, userModel, constantConfigList);
                    log.debug("auth,caseNumber:{},resp:{}", caseNumber, personalContactsResponseList);
                }
                //去重
                duplicatePhoneList(personalContactsResponseList);
                log.debug("duplicatePhone,caseNumber:{},resp:{}", caseNumber, personalContactsResponseList);
                //排序
                personalContactsResponseList.sort(Comparator.comparing(PersonalContactsResponse::getSortLevel)
                        .thenComparing(PersonalContactsResponse::getSortCode));
                log.debug("sort code,caseNumber:{},resp:{}", caseNumber, personalContactsResponseList);
            }
        } catch (Exception e) {
            log.error("号码排序去重异常caseNumber={},", caseNumber,e);
            personalContactsResponseList = oldResponse;
        }
        //查特征
        setFeatureSceneValue(personalContactsResponseList, userModel.getSelectTenantCode());
        //查名单
        setListHubTagValue(personalContactsResponseList, userModel.getSelectTenantCode());
        //设置微信好友状态
        setWechatStatus(personalContactsResponseList, caseNumber,userModel.getUserName());
        // 返回给前端前处理手机号脱敏
        personalContactsResponseList.forEach(r -> {
            if (StringUtils.isNotBlank(r.getContValue())) {
                r.setSecCode("");
                r.setContValue(PrivacyUtil.encryptMobile(r.getContValue()));
            }
        });
        return appendLostContactContacts(caseNumber, caseInfo.getUid(), personalContactsResponseList, userModel, constantConfigList);
    }

    /**
     * 在普通联系人结果后追加失联辅助联系人。
     *
     * <p>数据来源为失联修复明细表和虚拟号表，只补充成功且未过期的记录。</p>
     *
     * @param caseNumber 客户号
     * @param uid 用户 UID
     * @param contacts 原始联系人列表
     * @return 追加失联辅助联系人后的列表
     */
    private List<PersonalContactsResponse> appendLostContactContacts(String caseNumber, String uid, List<PersonalContactsResponse> contacts) {
        return appendLostContactContacts(caseNumber, uid, contacts, null, null);
    }

    /**
     * 追加失联辅助联系人，并按当前登录人的号码类型权限过滤。
     *
     * @param caseNumber 客户号
     * @param uid 用户 UID
     * @param contacts 原始联系人列表
     * @param userModel 当前登录人
     * @return 追加并过滤后的联系人列表
     */
    private List<PersonalContactsResponse> appendLostContactContacts(String caseNumber, String uid,
                                                                     List<PersonalContactsResponse> contacts,
                                                                     UserModel userModel) {
        return appendLostContactContacts(caseNumber, uid, contacts, userModel, null);
    }

    /**
     * 追加失联辅助联系人。
     *
     * <p>这里复用现有号码类型常量和角色权限配置，避免失联辅助联系人绕过工作台原有的数据权限。</p>
     *
     * <p>最终追加到联系人列表中的每一条“失联辅助”联系人，本质上对应的是：
     * 一条有效失联修复明细 + 一条或多条 virtual_id 记录。</p>
     *
     * @param caseNumber 客户号
     * @param uid 用户 UID
     * @param contacts 原始联系人列表
     * @param userModel 当前登录人
     * @param constantConfigList 联系人号码类型配置
     * @return 追加并过滤后的联系人列表
     */
    private List<PersonalContactsResponse> appendLostContactContacts(String caseNumber, String uid,
                                                                     List<PersonalContactsResponse> contacts,
                                                                     UserModel userModel,
                                                                     List<ConstantConfig> constantConfigList) {
        List<PersonalContactsResponse> responseList = contacts == null ? Lists.newArrayList() : new ArrayList<>(contacts);
        if (StringUtils.isBlank(caseNumber) && StringUtils.isBlank(uid)) {
            return responseList;
        }
        try {
            // 失联辅助联系人沿用联系人排序和角色权限配置，避免额外引入一套平行配置。
            List<ConstantConfig> contactRelationConfigs = CollectionUtils.isEmpty(constantConfigList)
                    ? constantConfigRepository.queryConstantByParamCache(Constants.Contact_Relation_Order, null)
                    : constantConfigList;
            ConstantConfig lostContactConfig = getLostContactContactConfig(contactRelationConfigs);
            // 角色权限仍然走“号码类型 -> 是否可见”的老逻辑，避免失联辅助绕过号码权限控制。
            Map<String, List<PhoneTypeRoleVo>> authMap = getLostContactAuthMap(userModel, contactRelationConfigs);
            Map<String, PlcCaseDaycall> caseDaycallMap = Collections.emptyMap();
            if (StringUtils.isNotBlank(caseNumber)) {
                // “已拨/已接”继续复用工作台现有日拨打统计，只是 phone 键改成失联辅助虚拟Id。
                String today = DateUtils.convert2Str(DateUtils.currentDay(), DateUtils.YMD);
                caseDaycallMap = plcCaseDaycallMapper.findByCaseNumber(caseNumber, today).stream()
                        .filter(daycall -> daycall != null && StringUtils.isNotBlank(daycall.getPhone()))
                        .collect(Collectors.toMap(PlcCaseDaycall::getPhone, daycall -> daycall, (left, right) -> left));
            }
            List<PlcLostContactDetail> details = plcLostContactDetailMapper.selectSuccessAndNotExpiredByCaseNumberOrUid(caseNumber, uid, new Date());
            if (CollectionUtils.isEmpty(details)) {
                return responseList;
            }

            Map<Long, PlcLostContactDetail> detailMap = details.stream()
                    .filter(detail -> detail.getId() != null)
                    .collect(Collectors.toMap(PlcLostContactDetail::getId, detail -> detail, (left, right) -> left, LinkedHashMap::new));
            if (CollectionUtils.isEmpty(detailMap)) {
                return responseList;
            }
            String customerName = LOST_CONTACT_TAG;
            if (StringUtils.isNotBlank(caseNumber)) {
                // 联系人展示名优先使用案件主表里的客户姓名，避免列表直接显示“失联辅助”占位文案。
                CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
                if (caseInfo != null && StringUtils.isNotBlank(caseInfo.getCustomerName())) {
                    customerName = caseInfo.getCustomerName();
                }
            }

            // 同一条有效修复明细可能带回多个虚拟Id，需要逐条展开成工作台联系人。
            List<PlcLostContactVirtualId> virtualIds = plcLostContactVirtualIdMapper.selectByDetailIds(new ArrayList<>(detailMap.keySet()));
            if (CollectionUtils.isEmpty(virtualIds)) {
                return responseList;
            }

            Set<String> duplicateKeys = new HashSet<>();
            for (PlcLostContactVirtualId virtualId : virtualIds) {
                if (virtualId == null || virtualId.getDetailId() == null || StringUtils.isBlank(virtualId.getVirtualId())) {
                    continue;
                }
                PlcLostContactDetail detail = detailMap.get(virtualId.getDetailId());
                if (detail == null) {
                    continue;
                }
                // 防止上游重复回写导致联系人列表中出现重复的“失联辅助”号码。
                String duplicateKey = virtualId.getDetailId() + "_" + virtualId.getVirtualId();
                if (!duplicateKeys.add(duplicateKey)) {
                    continue;
                }
                PersonalContactsResponse response = buildLostContactResponse(detail, virtualId, customerName,
                        lostContactConfig, caseDaycallMap);
                // 权限过滤放在最后做，确保无权限号码不会被拼进最终联系人结果。
                if (hasPhoneTypeAuth(response, authMap)) {
                    responseList.add(response);
                }
            }
        } catch (Exception e) {
            log.warn("工作台-失联辅助联系人组装失败, caseNumber:{}", caseNumber, e);
        }
        return responseList;
    }

    /**
     * 将失联修复结果组装成工作台可展示的特殊联系人。
     *
     * <p>这里故意把联系人 id 固定成 -1，表示它不是普通联系人表里的真实联系人，
     * 而是由失联修复结果动态拼出来的特殊联系人。</p>
     *
     * @param detail 失联修复明细
     * @param virtualId 虚拟号记录
     * @return 特殊联系人响应
     */
    private PersonalContactsResponse buildLostContactResponse(PlcLostContactDetail detail, PlcLostContactVirtualId virtualId,
                                                              String customerName,
                                                              ConstantConfig lostContactConfig,
                                                              Map<String, PlcCaseDaycall> caseDaycallMap) {
        PersonalContactsResponse response = new PersonalContactsResponse();
        // 失联辅助联系人列表固定返回 -1，前端外呼直接透传该特殊 contId。
        response.setId(-1L);
        response.setContactRelation(LOST_CONTACT_TAG);
        response.setSocialRelation("本人");
        response.setContName(StringUtils.isBlank(customerName) ? LOST_CONTACT_TAG : customerName);
        response.setPhoneType(LOST_CONTACT_TAG);
        // 失联辅助场景继续复用联系人号码字段，下游拿到的是 virtual_id。
        response.setContValue(virtualId.getVirtualId());
        response.setPhoneCode(virtualId.getLatelyPhoneCode());
        response.setFollowTime(virtualId.getLatelyContactTime());
        response.setFollowAcceptedTime(virtualId.getLatelyAnswerTime());
        response.setPauseSms(LOST_CONTACT_DEFAULT_FLAG);
        response.setPausePhone(LOST_CONTACT_DEFAULT_FLAG);
        response.setCreatedAt(detail.getRepairSuccessTime());
        // 失联辅助联系人不参与普通号码“最大呼叫次数”口径，这里固定占位值。
        response.setCallMax("-");
        response.setPhoneHome("");
        // 工作台日拨打统计也按虚拟Id聚合，保证联系人列表和外呼流水展示的是同一口径。
        PlcCaseDaycall plcCaseDaycall = caseDaycallMap.get(virtualId.getVirtualId());
        response.setTodayAccepted(plcCaseDaycall == null || plcCaseDaycall.getTodayAccepted() == null
                ? 0 : plcCaseDaycall.getTodayAccepted().intValue());
        response.setTodayDial(plcCaseDaycall == null || plcCaseDaycall.getTodayDial() == null
                ? 0 : plcCaseDaycall.getTodayDial().intValue());
        response.setInboundTag(0);
        response.setSecCode("");
        if (lostContactConfig != null) {
            response.setSortCode(lostContactConfig.getParamCode());
            try {
                response.setSortLevel(Integer.parseInt(lostContactConfig.getParamValue()));
            } catch (NumberFormatException e) {
                log.warn("失联辅助号码类型排序值非法, paramCode:{}, paramValue:{}",
                        lostContactConfig.getParamCode(), lostContactConfig.getParamValue(), e);
            }
        }
        return response;
    }

    /**
     * 获取“失联辅助”对应的号码类型常量。
     *
     * @param constantConfigList 联系人号码类型配置
     * @return 失联辅助常量，不存在时返回 null
     */
    private ConstantConfig getLostContactContactConfig(List<ConstantConfig> constantConfigList) {
        if (CollectionUtils.isEmpty(constantConfigList)) {
            return null;
        }
        return constantConfigList.stream()
                .filter(config -> LOST_CONTACT_TAG.equals(config.getParamName()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 构建失联辅助号码类型的角色权限映射。
     *
     * <p>返回结构使用 {@code paramCode -> 权限列表}，和普通号码类型查询保持一致，
     * 这样后续的权限判断方法可以完全复用既有逻辑。</p>
     *
     * @param userModel 当前登录人
     * @param constantConfigList 联系人号码类型配置
     * @return 号码类型权限映射
     */
    private Map<String, List<PhoneTypeRoleVo>> getLostContactAuthMap(UserModel userModel, List<ConstantConfig> constantConfigList) {
        if (switchConfigs.getAresPhoneAuthControl() != 1 || userModel == null || CollectionUtils.isEmpty(userModel.getRoleIds())
                || CollectionUtils.isEmpty(constantConfigList)) {
            return Collections.emptyMap();
        }
        // queryPhoneTypeByRoleList 返回拍平结构，这里再次按 paramCode 聚合，方便后续 O(1) 命中。
        List<PhoneTypeRoleVo> phoneTypeRoleResponseList = queryPhoneTypeByRoleList(new ArrayList<>(userModel.getRoleIds()), constantConfigList);
        return phoneTypeRoleResponseList.stream().collect(Collectors.groupingBy(PhoneTypeRoleVo::getParamCode));
    }

    /**
     * 判断当前登录人是否有权查看失联辅助联系人。
     *
     * @param response 失联辅助联系人
     * @param authMap 号码类型权限映射
     * @return true-有权限；false-无权限
     */
    private boolean hasPhoneTypeAuth(PersonalContactsResponse response, Map<String, List<PhoneTypeRoleVo>> authMap) {
        if (switchConfigs.getAresPhoneAuthControl() != 1 || StringUtils.isBlank(response.getSortCode())) {
            return true;
        }
        List<PhoneTypeRoleVo> phoneTypeRoleResponses = authMap.get(response.getSortCode());
        if (CollectionUtils.isEmpty(phoneTypeRoleResponses)) {
            return true;
        }
        return phoneTypeRoleResponses.get(0).isAuthFlag();
    }

    /**
     * 获取多通话个人联系人列表
     *
     * @param caseNumbers caseNumbers
     * @param roleIds   roleIds
     * @param strategy  strategy
     * @return List<PersonalContact>
     */
    public List<MultiCallPersonalResp> getMultiCallPersonalList(List<String> caseNumbers, Set<Long> roleIds, boolean strategy) {
        // 渠道客户唯一标识
        List<PersonalContact> personalList = getPersonalList(caseNumbers, roleIds, strategy, true);
        if(CollectionUtils.isEmpty(personalList)){
            return Lists.newArrayList();
        }
        return personalContactConverter.toMultiCallPersonalResp(personalList);
    }

    /**
     * 获取个人联系人列表
     *
     * @param caseNumbers caseNumbers
     * @param roleIds   roleIds
     * @param strategy  strategy
     * @param multiCall  multiCall
     * @return List<PersonalContact>
     */
    public List<PersonalContact> getPersonalList(List<String> caseNumbers, Set<Long> roleIds, boolean strategy, boolean multiCall){
        // 渠道客户唯一标识
        List<CaseInfo> caseInfos = plcCaseInfoMapper.selectByCaseNumbersForCustomer(caseNumbers);
        if(CollectionUtils.isEmpty(caseInfos)){
            return Lists.newArrayList();
        }
        // 渠道客户唯一标识
        List<String> newCaseNumbers = caseInfos.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
        List<PersonalContact> personList;
        // 号码平台灰度版本,根据登录用户的角色来判定去哪取联系人信息，若命中角色规则就去号码平台取号码list,否则从ares数据库中取
        if (roleIds.contains(configs.getAresPhonePlatformRole())) {
            //因为调解案件，caseInfo中的uid是假的，要到ext表中取真的uid
            List<PlcCaseInfoExt> plcCaseInfoExts = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumbers(newCaseNumbers);
            if(!CollectionUtils.isEmpty(plcCaseInfoExts)){
                Map<String, String> caseNumberMap = plcCaseInfoExts.stream().collect(Collectors.toMap(PlcCaseInfoExt::getCaseNumber, PlcCaseInfoExt::getChannelCustNo));
                caseInfos.forEach(caseInfo -> {
                    String custNo = caseNumberMap.get(caseInfo.getCaseNumber());
                    caseInfo.setUid(StringUtils.isEmpty(custNo) ? caseInfo.getUid() : custNo);
                });
            }
            List<String> uidList = caseInfos.stream().map(CaseInfo::getUid).collect(Collectors.toList());
            Map<String, List<CustomerCollectionDto>> constactMap;
            try {
                CustomerCollectionLatestReq queryLatestForm = new CustomerCollectionLatestReq();
                queryLatestForm.setQuerySystem(Constants.ARES);
                queryLatestForm.setUseScene(Constants.MANUAL_CALL);
                queryLatestForm.setUidList(uidList);
                // 客户中心
                ResponseData<Map<String, List<CustomerCollectionDto>>> mapResponseData = customerContactCollectionFeignClient.queryLatest(queryLatestForm);
                if(Objects.isNull(mapResponseData) || CollectionUtils.isEmpty(mapResponseData.getData())){
                    constactMap = new HashMap<>();
                } else {
                    constactMap = mapResponseData.getData();
                }
            }catch (Exception e){
                constactMap = new HashMap<>();
                log.error("调用号码平台异常，客户号：{}", JSONObject.toJSONString(uidList), e);
            }
            //该查询包含号码平台和本地的
            personList = this.findAllByCaseNumbers(newCaseNumbers, multiCall);
            List<PersonalContact> phoneList = null;
            try {
                phoneList = newFindByPhonePlatform(caseInfos, constactMap, personList);
            } catch (Exception e) {
                phoneList = new ArrayList<>(1);
                log.error("号码平台查询联系人异常,", e);
            }
            //然后对All联系人去除老的号码平台号码
            personList = personList.stream().filter(pc -> ContactSourceEnum.ORI_SYS.getCode().equals(pc.getSource())).collect(Collectors.toList());
            List<Long> ids = personList.stream().map(PersonalContact::getId).collect(Collectors.toList());
            log.info("caseNumbers:{},person:{}", newCaseNumbers, ids);
            if (!CollectionUtils.isEmpty(phoneList)) {
                // 去除重复的号码类型
                if(!CollectionUtils.isEmpty(personList)){
                    for (PersonalContact personalContact : personList) {
                        phoneList.removeIf(phone -> Objects.equals(phone.getContactRelation(), personalContact.getContactRelation())
                                && Objects.equals(phone.getContValue(), personalContact.getContValue()));
                    }
                }
                personList.addAll(phoneList);
            }
        } else {
            personList = this.findByCaseNumbers(newCaseNumbers, multiCall);
            List<Long> ids = personList.stream().map(PersonalContact::getId).collect(Collectors.toList());
            log.info("caseNumber:{},person:{}", newCaseNumbers, ids);
        }
        //过数据权限
        //补充权限code/排序code
        //权限code/排序code
        List<ConstantConfig> constantConfigList = constantConfigRepository.queryConstantByParamCache(Constants.Contact_Relation_Order, null);
        Map<String, List<ConstantConfig>> sortConfigMap = constantConfigList.stream().collect(Collectors.groupingBy(ConstantConfig::getParamName));
        personList.removeIf(p ->{
            List<ConstantConfig> configs = sortConfigMap.get(p.getContactRelation());
            if (!CollectionUtils.isEmpty(configs)) {
                ConstantConfig constantConfig = configs.get(0);
                String sortCode = constantConfig.getParamCode();
                List<PhoneTypeRoleVo> phoneTypeRoleResponseList = queryPhoneTypeByRoleList(new ArrayList<>(roleIds), constantConfigList);
                Map<String, List<PhoneTypeRoleVo>> authMap = phoneTypeRoleResponseList.stream().collect(Collectors.groupingBy(PhoneTypeRoleVo::getParamCode));
                List<PhoneTypeRoleVo> phoneTypeRoleResponses = authMap.get(sortCode);
                if (CollectionUtils.isEmpty(phoneTypeRoleResponses)) {
                    return false;
                } else {
                    PhoneTypeRoleVo phoneTypeRoleResponse = phoneTypeRoleResponses.get(0);
                    // 取反的逻辑:有权限返回false从集合不剔除,无权限则返回true从集合剔除
                    return !phoneTypeRoleResponse.isAuthFlag();
                }
            }
            return true;
        });
        List<Long> ids = personList.stream().map(PersonalContact::getId).collect(Collectors.toList());
        log.info("权限过滤后的personList：{}", ids);
        personList.sort(Comparator.comparing(PersonalContact::getContactRelation ,(o1, o2) -> {
            //已经过滤了sortCode为空的情况，所以不用考虑
            List<ConstantConfig> configs1 = sortConfigMap.get(o1);
            ConstantConfig constantConfig1 = configs1.get(0);
            Integer paramValue = Integer.parseInt(constantConfig1.getParamValue());
            List<ConstantConfig> configs2 = sortConfigMap.get(o2);
            ConstantConfig constantConfig2 = configs2.get(0);
            Integer paramValue2 =  Integer.parseInt(constantConfig2.getParamValue());
            int i = paramValue - paramValue2;
            if (i == 0) {
                String paramCode1 = constantConfig1.getParamCode();
                String paramCode2 = constantConfig2.getParamCode();
                return paramCode1.compareTo(paramCode2);
            } else {
                return i;
            }

        }).thenComparing(Comparator.comparing(PersonalContact::getLatelyAnswerTime, Comparator.nullsFirst(Comparator.naturalOrder())).reversed())
                .thenComparing(Comparator.comparing(PersonalContact::getCreatedAt, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()));



        //走策略的话要提前去重
        if(strategy){
            Map<String, Integer> distinctMap = new HashMap<>();
            Map<Long, String> contactValueMap = personList.stream()
                    .filter(v -> StringUtils.equals(v.getContactRelation(), Constants.REGISTRATION_NUMBER))
                    .collect(Collectors.toMap(PersonalContact::getId, PersonalContact::getContValue, (k1, k2) -> k1));
            Set<Long> idList = new HashSet();
            if (!CollectionUtils.isEmpty(contactValueMap)) {
                idList = contactValueMap.keySet();
                contactValueMap.values().forEach(v -> distinctMap.put(v, 1));
            }
            Set<Long> finalIdList = idList;
            personList.removeIf(personalContactsResponse -> {
                boolean flag = distinctMap.containsKey(personalContactsResponse.getContValue());
                if (flag) {
                    if (finalIdList.contains(personalContactsResponse.getId())) {
                        return false;
                    }
                    return true;
                } else {
                    distinctMap.put(personalContactsResponse.getContValue(), 1);
                    return false;
                }
            });
            ids = personList.stream().map(PersonalContact::getId).collect(Collectors.toList());
            log.info("重复号码过滤后的personList：{}", ids);
        }
        return personList;
    }

    /**
     * 根据渠道客户编号查询个人联系人
     * @param caseNumbers caseNumbers
     * @param multiCall multiCall
     * @return List<PersonalContact>
     */
    private List<PersonalContact> findAllByCaseNumbers(List<String> caseNumbers, boolean multiCall){
        //多次通话
        if(multiCall){
            return personalContactMapper.findAllByCaseNumbersMultiCall(caseNumbers);
        } else {
            return personalContactMapper.findAllByCaseNumbers(caseNumbers);
        }
    }

    /**
     * 根据渠道客户编号查询个人联系人
     * @param caseNumbers caseNumbers
     * @param multiCall multiCall
     * @return List<PersonalContact>
     */
    private List<PersonalContact> findByCaseNumbers(List<String> caseNumbers, boolean multiCall){
        //多次通话
        if(multiCall){
            return personalContactMapper.findByCaseNumbersMultiCall(caseNumbers);
        } else {
            return personalContactMapper.findByCaseNumbers(caseNumbers);
        }
    }


    /**
     * 获取个人联系人
     * @param caseInfo caseInfo
     * @param userModel userModel
     * @return List<PersonalContact>
     */
    private List<PersonalContact> getPersonalList(CaseInfo caseInfo, UserModel userModel){
        // 渠道客户唯一标识
        String caseNumber = caseInfo.getCaseNumber();
        String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
        String realUid = StringUtils.isNotBlank(channelCustNo) ? channelCustNo : caseInfo.getUid();
        Map<String, List<ConstactResponse>> constactMap;
        try {
            QueryLatestForm queryLatestForm = new QueryLatestForm();
            queryLatestForm.setQuerySystem(Constants.ARES);
            queryLatestForm.setUseScene(Constants.MANUAL_CALL);
            queryLatestForm.setUids(Lists.newArrayList(realUid));
            constactMap = customerContactFeignClientProxy.queryLatest(queryLatestForm);
        }catch (Exception e){
            constactMap = new HashMap<>();
            log.error("调用号码平台异常，客户号：{}", caseNumber, e);
        }
        //Jitu
        queryCreditContact(caseInfo, constactMap);
        List<PersonalContact> person ;
        // 号码平台灰度版本,根据登录用户的角色来判定去哪取联系人信息，若命中角色规则就去号码平台取号码list,否则从ares数据库中取
        Set<Long> roleIds = userModel.getRoleIds();
        if (roleIds.contains(configs.getAresPhonePlatformRole())) {
            List<PersonalContact> phoneList = null;
            try {
                phoneList = findByPhonePlatform(caseInfo, constactMap);
            } catch (Exception e) {
                phoneList = new ArrayList<>(1);
                log.error("号码平台查询联系人异常,", e);
            }
            person = personalContactMapper.findByCaseNumber(caseNumber);
            log.info("caseNumber:{},person:{}", caseNumber, person);
            if (!CollectionUtils.isEmpty(phoneList)) {
                // 去除重复的号码类型
                if(!CollectionUtils.isEmpty(person)){
                    for (PersonalContact personalContact : person) {
                        phoneList.removeIf(phone -> Objects.equals(phone.getContactRelation(), personalContact.getContactRelation())
                                && Objects.equals(phone.getContValue(), personalContact.getContValue()));
                    }
                }
                person.addAll(phoneList);
            }
        } else {
            person = personalContactMapper.findByCaseNumber(caseNumber);
            log.info("caseNumber:{},person:{}", caseNumber, person);
        }
        return person;
    }


    /**
     * 获取个人联系人
     * @param personalContact  personalContact
     * @param uid uid
     * @param aresMunicipality aresMunicipality
     * @param aresPersonContactSpecialSymbols aresPersonContactSpecialSymbols
     * @param sortConfigMap sortConfigMap
     * @param inboundTagDay inboundTagDay
     * @param creditToken creditToken
     * @param mobileStatus mobileStatus
     * @param caseDaycallMap caseDaycallMap
     * @param responseList responseList
     * @param numberLabelSwitch numberLabelSwitch
     * @param countDownLatch countDownLatch
     */
    private void buildPersonalContactsResponse(PersonalContact personalContact,
                                               String uid,
                                               List<String> aresMunicipality,
                                               List<String> aresPersonContactSpecialSymbols,
                                               Map<String, List<ConstantConfig>> sortConfigMap,
                                               String inboundTagDay,
                                               String creditToken,
                                               Map<String, String> mobileStatus,
                                               Map<String, List<PlcCaseDaycall>> caseDaycallMap,
                                               CopyOnWriteArrayList<PersonalContactsResponse> responseList,
                                               String numberLabelSwitch,
                                               CountDownLatch countDownLatch){
        try {
            // 联系人
            PersonalContactsResponse personalContactsResponse = new PersonalContactsResponse();
            personalContactsResponse.setPhoneHome(getPhoneHome(aresMunicipality, personalContact.getContValue()));
            personalContactsResponse.setId(personalContact.getId());
            personalContactsResponse.setContactRelation(personalContact.getContactRelation());
            personalContactsResponse.setSocialRelation(personalContact.getSocialRelation());
            personalContactsResponse.setContName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(personalContact.getContName(), aresPersonContactSpecialSymbols));
            personalContactsResponse.setPhoneType(personalContact.getPhoneType());
            personalContactsResponse.setContValue(personalContact.getContValue());
            personalContactsResponse.setPhoneCode(personalContact.getPhoneCode());
            personalContactsResponse.setFollowAcceptedTime(personalContact.getLatelyAnswerTime());
            personalContactsResponse.setFollowTime(personalContact.getLatelyContactTime());
            personalContactsResponse.setPauseSms(personalContact.getPauseSms() == null ? "NO" : personalContact.getPauseSms());
            personalContactsResponse.setPausePhone(personalContact.getPausePhone() == null ? "NO" : personalContact.getPausePhone());
            personalContactsResponse.setCreatedAt(personalContact.getCreatedAt());
            personalContactsResponse.setOperatorRealName(personalContact.getOperatorRealName());
            personalContactsResponse.setCallMax("-");
            //补充权限code/排序code
            List<ConstantConfig> configs = sortConfigMap.get(personalContactsResponse.getContactRelation());
            log.debug("caseNumber:{},sortConfigMap:{},configs:{},contactRelation:{}",
                    personalContact.getCaseNumber(), sortConfigMap, configs, personalContactsResponse.getContactRelation());
            if (!CollectionUtils.isEmpty(configs)) {
                ConstantConfig constantConfig = configs.get(0);
                personalContactsResponse.setSortCode(constantConfig.getParamCode());
                personalContactsResponse.setSortLevel(Integer.parseInt(constantConfig.getParamValue()));
            }else {
                personalContactsResponse.setSortLevel(null);
            }
            //已拨未拨
            List<PlcCaseDaycall> caseDaycallList = caseDaycallMap.get(personalContactsResponse.getContValue());
            if (!CollectionUtils.isEmpty(caseDaycallList)) {
                PlcCaseDaycall plcCaseDaycall = caseDaycallList.get(0);
                personalContactsResponse.setTodayAccepted(plcCaseDaycall.getTodayAccepted().intValue());
                personalContactsResponse.setTodayDial(plcCaseDaycall.getTodayDial().intValue());
            }else {
                personalContactsResponse.setTodayAccepted(0);
                personalContactsResponse.setTodayDial(0);
            }
            // 根据手机号查询是否为进线(呼入)电话
            // 联系人不会过多,循环查询无性能影响
            if (StringUtils.isNotBlank(inboundTagDay)) {
                PlcCallRecord plcCallRecord = plcCallRecordMapper.selectInboundByContIdCreatedAtDesc(personalContact.getId(),
                        personalContact.getCaseNumber(), personalContact.getContValue());
                if (Objects.nonNull(plcCallRecord)) {
                    // 判断与今日日期差额是否小于配置值
                    int daysBetween = DateUtils.daysBt(new Date(), plcCallRecord.getCreatedAt());
                    personalContactsResponse.setInboundTag(daysBetween > Integer.parseInt(inboundTagDay) ? 0 : 1);
                } else {
                    personalContactsResponse.setInboundTag(0);
                }
            }
            if(StringUtils.equals(numberLabelSwitch, Constants.ONE)){// 资信平台
                try {
                    CreditDataCollectReq dataCollectReq = new CreditDataCollectReq();
                    dataCollectReq.setCreditName(Constants.CL_QUERY_MOBILE_STATUS_BASIC);
                    Map<String, Object> param = new HashMap<>();
                    param.put("mobile", personalContact.getContValue());
                    dataCollectReq.setParam(param);
                    dataCollectReq.setExternal(false);
                    dataCollectReq.setTokenId(creditToken);
                    CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(dataCollectReq);
                    if (Objects.nonNull(creditDataCollectResp) && Objects.equals(creditDataCollectResp.getCollectStatus(), CreditCollectStatusEnum.SUCCESS)) {
                        Map<String, Object> data = creditDataCollectResp.getData();
                        if (Objects.nonNull(data)) {
                            JSONObject jsonObject = JSONObject.parseObject(data.get(Constants.ClQueryMobileStatusBasic).toString());
                            String createdAt = DateUtils.convert2Str(jsonObject.getDate(Constants.createdAt), DateUtils.YMD2);
                            StringBuilder builder = new StringBuilder();
                            builder.append(mobileStatus.get(jsonObject.get("status"))).append("(").append(createdAt).append(")");
                            personalContactsResponse.setTagsAndStatus(builder.toString());
                        }
                    }
                }catch (Exception e){
                    log.error("获取资信号码标签失败: ", e);
                }
            }
            responseList.add(personalContactsResponse);
        }catch (Exception e){
            log.error("工作台-联系人列表补全信息异常,personalContact:{}", personalContact, e);
        }finally {
            countDownLatch.countDown();
        }
    }

    /**
     * 构建个人联系人响应对象
     * @param sortDto sortDto
     * @param userModel userModel
     * @param aresMunicipality aresMunicipality
     * @param aresPersonContactSpecialSymbols aresPersonContactSpecialSymbols
     * @param inboundTagDay inboundTagDay
     * @param creditToken creditToken
     * @param mobileStatus mobileStatus
     * @param caseDaycallMap caseDaycallMap
     * @param responseList responseList
     * @param numberLabelSwitch numberLabelSwitch
     * @param countDownLatch countDownLatch
     */
    private void buildPersonalContactsResponseForNumberStrategy(NumberStrategyResultSortDto sortDto,
                                               UserModel userModel,
                                               List<String> aresMunicipality,
                                               List<String> aresPersonContactSpecialSymbols,
                                               String inboundTagDay,
                                               String creditToken,
                                               Map<String, String> mobileStatus,
                                               Map<String, List<PlcCaseDaycall>> caseDaycallMap,
                                               CopyOnWriteArrayList<PersonalContactsResponse> responseList,
                                               String numberLabelSwitch,
                                               CountDownLatch countDownLatch){
        try {
            //先获取对应的原始联系人信息
            Long contactId = sortDto.getContactId();
            PersonalContact personalContact = personalContactMapper.selectByPrimaryKey(contactId);

            PersonalContactsResponse personalContactsResponse = new PersonalContactsResponse();
            personalContactsResponse.setPhoneHome(getPhoneHome(aresMunicipality, personalContact.getContValue()));
            personalContactsResponse.setId(personalContact.getId());
            personalContactsResponse.setContactRelation(sortDto.getContactRelation());
            personalContactsResponse.setSocialRelation(sortDto.getSocialRelation());
            personalContactsResponse.setContName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(personalContact.getContName(), aresPersonContactSpecialSymbols));
            personalContactsResponse.setPhoneType(personalContact.getPhoneType());
            personalContactsResponse.setContValue(personalContact.getContValue());
            personalContactsResponse.setPhoneCode(personalContact.getPhoneCode());
            personalContactsResponse.setFollowAcceptedTime(personalContact.getLatelyAnswerTime());
            personalContactsResponse.setFollowTime(personalContact.getLatelyContactTime());
            personalContactsResponse.setPauseSms(personalContact.getPauseSms() == null ? "NO" : personalContact.getPauseSms());
            personalContactsResponse.setPausePhone(personalContact.getPausePhone() == null ? "NO" : personalContact.getPausePhone());
            personalContactsResponse.setCreatedAt(personalContact.getCreatedAt());
            personalContactsResponse.setOperatorRealName(personalContact.getOperatorRealName());
            personalContactsResponse.setSortLevel(sortDto.getSortNumber());
            personalContactsResponse.setRelationTag(sortDto.getRelationTag());
            //特征是策略给的
            String phoneFeatures = sortDto.getPhoneFeatures();
            Map<String, String> map = new HashMap<>();
            if(StringUtils.isNotEmpty(phoneFeatures)){
                ObjectMapper mapper = new ObjectMapper();
                map = mapper.readValue(phoneFeatures, new TypeReference<Map<String, String>>() {
                });
            }
            List<PortraitFeatureConf> portraitFeatureConfList = portraitFeatureConfMapper.findByScene(Constants.PHONE_TYPE, userModel.getSelectTenantCode());
            List<Map<String,String>> featureValues = new ArrayList<>();
            for (PortraitFeatureConf codeConfig : portraitFeatureConfList){
                Map<String,String> temp = new HashMap<>();
                temp.put(Constants.FEATURE_NAME, codeConfig.getFeatureName());
                temp.put(Constants.FEATURE_VALUE, map.get(codeConfig.getFeatureKey()));
                featureValues.add(temp);
            }
            personalContactsResponse.setFeatureValues(featureValues);

            //已拨未拨
            List<PlcCaseDaycall> caseDaycallList = caseDaycallMap.get(personalContactsResponse.getContValue());
            if (!CollectionUtils.isEmpty(caseDaycallList)) {
                PlcCaseDaycall plcCaseDaycall = caseDaycallList.get(0);
                personalContactsResponse.setTodayAccepted(plcCaseDaycall.getTodayAccepted().intValue());
                personalContactsResponse.setTodayDial(plcCaseDaycall.getTodayDial().intValue());
            }else {
                personalContactsResponse.setTodayAccepted(0);
                personalContactsResponse.setTodayDial(0);
            }

            //新逻辑 已拨未拨要从策略获取
            String todayAccepted = sortDto.getAnswerCount();
            String todayDial = sortDto.getCallCount();
            String callMax = sortDto.getCallMax();
            personalContactsResponse.setCallMax(StringUtils.isNotEmpty(callMax) ? callMax : "-");
            personalContactsResponse.setTodayAccepted(StringUtils.isNotEmpty(todayAccepted) ? Integer.parseInt(todayAccepted) : personalContactsResponse.getTodayAccepted());
            personalContactsResponse.setTodayDial(StringUtils.isNotEmpty(todayDial) ? Integer.parseInt(todayDial) : personalContactsResponse.getTodayDial());


            // 根据手机号查询是否为进线(呼入)电话
            // 联系人不会过多,循环查询无性能影响
            if (StringUtils.isNotBlank(inboundTagDay)) {
                PlcCallRecord plcCallRecord = plcCallRecordMapper.selectInboundByContIdCreatedAtDesc(personalContact.getId(),
                        personalContact.getCaseNumber(), personalContact.getContValue());
                if (Objects.nonNull(plcCallRecord)) {
                    // 判断与今日日期差额是否小于配置值
                    int daysBetween = DateUtils.daysBt(new Date(), plcCallRecord.getCreatedAt());
                    personalContactsResponse.setInboundTag(daysBetween > Integer.parseInt(inboundTagDay) ? 0 : 1);
                } else {
                    personalContactsResponse.setInboundTag(0);
                }
            }
            //策略是否展示资信信息，1为展示，0为不展示
            if(sortDto.getIsShowCredit() == 1 && StringUtils.equals(numberLabelSwitch, Constants.ONE)){// 资信平台
                try {
                    CreditDataCollectReq dataCollectReq = new CreditDataCollectReq();
                    dataCollectReq.setCreditName(Constants.CL_QUERY_MOBILE_STATUS_BASIC);
                    Map<String, Object> param = new HashMap<>();
                    param.put("mobile", personalContact.getContValue());
                    dataCollectReq.setParam(param);
                    dataCollectReq.setExternal(false);
                    dataCollectReq.setTokenId(creditToken);
                    CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(dataCollectReq);
                    if (Objects.nonNull(creditDataCollectResp) && Objects.equals(creditDataCollectResp.getCollectStatus(), CreditCollectStatusEnum.SUCCESS)) {
                        Map<String, Object> data = creditDataCollectResp.getData();
                        if (Objects.nonNull(data)) {
                            JSONObject jsonObject = JSONObject.parseObject(data.get(Constants.ClQueryMobileStatusBasic).toString());
                            String createdAt = DateUtils.convert2Str(jsonObject.getDate(Constants.createdAt), DateUtils.YMD2);
                            StringBuilder builder = new StringBuilder();
                            builder.append(mobileStatus.get(jsonObject.get("status"))).append("(").append(createdAt).append(")");
                            personalContactsResponse.setTagsAndStatus(builder.toString());
                        }
                    }
                }catch (Exception e){
                    log.error("获取资信号码标签失败: ", e);
                }
            }
            responseList.add(personalContactsResponse);
        }catch (Exception e){
            log.error("工作台-联系人列表补全信息异常,sortDto:{}", sortDto, e);
        }finally {
            countDownLatch.countDown();
        }
    }

    /***
     * 未来产品要废弃这块逻辑，目前这块逻辑仅支持催收案件
     * aresCreditContact 生产开关为关
     *
     * @param caseInfo caseInfo
     * @param constactMap constactMap
     */
    @Deprecated
    public void queryCreditContact(CaseInfo caseInfo, Map<String, List<ConstactResponse>> constactMap){
        String caseNumber = caseInfo.getCaseNumber();
        String lockKey= DistributedLockConstant.ARES_CREDIT_CONTACT + caseNumber;
        try{
            boolean isLock = distributedLock.tryLock(lockKey);
            if (!isLock) {
                return;
            }
            //加开关
            if(!Constants.OPEN.equals(configs.getAresCreditContact())){
                log.debug("queryCreditContact 开关关闭:{}", caseNumber);
                return;
            }
            log.info("queryCreditContact 号码平台返回:{}",constactMap);
            if(CollectionUtils.isEmpty(constactMap)){
                return;
            }
            List<String> mobiles =constactMap.get(caseInfo.getUid()).stream().filter(e-> Constants.PHONE_TYPE_SIM_PHONE.equals(e.getPhoneType())).map(ConstactResponse::getPhone).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(mobiles)){
                return;
            }
            String mobile = mobiles.get(0);
            //根据手机号取查联系人是否在联系人表中
            List<PersonalContact> personalContacts = personalContactMapper.findByCaseNumberAndContValue(caseNumber, mobile);
            if(!CollectionUtils.isEmpty(personalContacts)){
                log.info("queryCreditContact 联系人号码存在:{}",personalContacts);
                return;
            }

            //查询资信表中是否有 //根据手机号+uid
            List<PlcCreditContactCheckLog> list = plcCreditContactCheckLogMapper.findUidAndMobile(caseInfo.getUid(),mobile);
            if(CollectionUtils.isEmpty(list)){
                //查询资信
                boolean identical = queryCreditJitu(mobile,caseInfo.getCustomerName(),caseInfo.getUid());
                //保存记录
                if(identical){
                    log.debug("queryCreditContact 保存联系人信息:{}", identical);
                    PersonalContact personalContact = new PersonalContact();
                    personalContact.setContName(caseInfo.getCustomerName());
                    personalContact.setCaseNumber(caseNumber);
                    personalContact.setPhoneType(PhoneType.MOBILE.name());
                    personalContact.setCustomerName(caseInfo.getCustomerName());
                    personalContact.setSocialRelation("本人");
                    personalContact.setContactRelation("本人(号码1)");
                    personalContact.setContValue(mobile);
                    personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                    personalContact.setCreatedAt(new Date());
                    personalContact.setUpdatedAt(new Date());
                    personalContactMapper.insertSelective(personalContact);
                }
            }
        }catch (Exception e){
            log.error("queryCreditContact:{}",caseNumber,e);
        }finally {
            distributedLock.unlock(lockKey);
        }
    }

    public boolean  queryCreditJitu(String mobile,String name,String uid){
        boolean identical=false;
        try {
            String creditToken = configs.getCreditToken();
            CreditDataCollectReq dataCollectReq = new CreditDataCollectReq();
            dataCollectReq.setCreditName(Constants.JITUI_SECOND_ELEMENT_CHECK);
            Map<String, Object> param = new HashMap<>();
            param.put("mobile", mobile);
            param.put("name", name);
            dataCollectReq.setParam(param);
            dataCollectReq.setExternal(false);
            dataCollectReq.setUid(uid);
            dataCollectReq.setTokenId(creditToken);
            CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(dataCollectReq);

            if (Objects.nonNull(creditDataCollectResp) && Objects.equals(creditDataCollectResp.getCollectStatus(), CreditCollectStatusEnum.SUCCESS)) {
                Map<String, Object> data = creditDataCollectResp.getData();
                if (Objects.nonNull(data)) {
                    JSONArray jsonArray = JSONObject.parseArray(JSON.toJSONString(data.get(Constants.JituiSecondElementCheck)));
                    if(!jsonArray.isEmpty()||jsonArray.size()>0){
                        String result = jsonArray.getJSONObject(0).getString(Constants.RESULT);
                        if(StringUtils.isNotBlank(result)){
                            Boolean bool = JSON.parseObject(result).getBoolean(Constants.IDENTICAL);
                            if(bool!=null){
                                PlcCreditContactCheckLog plcCreditContactCheckLog = new PlcCreditContactCheckLog();
                                plcCreditContactCheckLog.setUid(uid);
                                plcCreditContactCheckLog.setMobile(mobile);
                                if(bool){
                                    identical=true;
                                    plcCreditContactCheckLog.setStatus(Constants.PASS);
                                }else{
                                    plcCreditContactCheckLog.setStatus(Constants.NOPASS);
                                }
                                plcCreditContactCheckLogMapper.insertSelective(plcCreditContactCheckLog);
                            }
                        }
                    }

                }
            }
        }catch (Exception e){
            log.error("获取资信号码标签失败: ", e);
        }
        return identical;
    }

    private List<PersonalContact> findByPhonePlatform(CaseInfo caseInfo, Map<String, List<ConstactResponse>> constactMap) {
        if (CollectionUtils.isEmpty(constactMap.get(caseInfo.getUid()))) {
            return new ArrayList<>();
        }
        List<CustomerContactInfoVO> customerContactInfoVOList = JSON.parseArray(JSON.toJSONString(constactMap.get(caseInfo.getUid())), CustomerContactInfoVO.class);
        return customerContactInfoVOList.stream().filter(e-> !Constants.PHONE_TYPE_SIM_PHONE.equals(e.getPhoneType())).map(vo -> {
            PersonalContact personalContact = saveOrUpdatePersonContactByPhonePlatform(caseInfo, vo);
            return personalContact;
        }).collect(Collectors.toList());
    }

    /**
     * 新的号码平台查询
     * @param caseInfos  caseInfos
     * @param constactMap constactMap
     * @return List<PersonalContact>
     */
    private List<PersonalContact> newFindByPhonePlatform(List<CaseInfo> caseInfos, Map<String, List<CustomerCollectionDto>> constactMap, List<PersonalContact> personList) {
        List<PersonalContact> personalContacts = new ArrayList<>();
        for (CaseInfo caseInfo : caseInfos) {
            if (CollectionUtils.isEmpty(constactMap.get(caseInfo.getUid()))) {
                return new ArrayList<>();
            }
            List<CustomerContactInfoVO> customerContactInfoVOList = JSON.parseArray(JSON.toJSONString(constactMap.get(caseInfo.getUid())), CustomerContactInfoVO.class);
            List<PersonalContact> list = customerContactInfoVOList.stream().filter(e -> !Constants.PHONE_TYPE_SIM_PHONE.equals(e.getPhoneType())).map(vo -> newSaveOrUpdatePersonContactByPhonePlatform(caseInfo, vo, personList)).collect(Collectors.toList());
            personalContacts.addAll(list);
        }
        return personalContacts;
    }

    /**
     * 根据号码平台查询
     * @param caseInfo  caseInfo
     * @param vo vo
     * @param personList personList
     * @return List<PersonalContact>
     */
    private PersonalContact newSaveOrUpdatePersonContactByPhonePlatform(CaseInfo caseInfo, CustomerContactInfoVO vo, List<PersonalContact> personList) {
        // 查询库中是否存在(号码唯一性是根据caseNumber+contValue+contactRelation确定)
        // 需要根据号码平台的码值映射，查找ares库中的联系人是否已经从DP上游获取
        HashMap<String, String> phoneTypeMap = configs.getAresPhoneRelationMapping();
        String contactRelation = phoneTypeMap.get(vo.getPhoneType());
        if (StringUtils.isBlank(contactRelation)) {
            contactRelation = vo.getPhoneType();
        }
        //这里就不用再查询数据库，而是直接对比personList
        String finalContactRelation = contactRelation;
        List<PersonalContact> personalContactList = personList.stream().filter(p -> {
            if (p.getCaseNumber().equals(caseInfo.getCaseNumber()) && p.getContValue().equals(vo.getPhone()) && p.getContactRelation().equals(finalContactRelation)) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());
        PersonalContact personalContact;
        Date now = new Date();
        if (CollectionUtils.isEmpty(personalContactList)) {
            //不存在就新增
            personalContact = new PersonalContact();
            personalContact.setContactServiceId(vo.getId());
            personalContact.setCreatedAt(now);
            personalContact.setOperatorId(0L);
            personalContact.setOperatorRealName(Constants.SYSTEM);
            personalContact.setCaseNumber(caseInfo.getCaseNumber());
            personalContact.setCustomerName(caseInfo.getCustomerName());
            personalContact.setContName(vo.getUseName());
            personalContact.setContValue(vo.getPhone());
            HashMap<String, String> socialMap = new HashMap<>(8);
            configs.getAresPhoneSocialRelationMapping().forEach((k,v)->{
                socialMap.put(v,k);
            });
            personalContact.setSocialRelation(StringUtils.isBlank(socialMap.get(vo.getUseRelation())) ? Constants.OTHER : socialMap.get(vo.getUseRelation()));
            personalContact.setContactRelation(contactRelation);
            personalContact.setPhoneType(PhoneType.MOBILE.name());
            personalContact.setUpdatedAt(now);
            personalContact.setSource(ContactSourceEnum.PHN_SYS.getCode());
            personalContact.setSourceScene(vo.getSourceScene());
            personalContact.setPhnSystemPhoneType(vo.getPhoneType());
            personalContact.setShowStrategyFlag(1);
            personalContactMapper.insertSelective(personalContact);
            return personalContact;
        } else {
            // 存在就更新
            personalContact = personalContactList.get(0);
            String source = personalContact.getSource();
            if(!Objects.equals(source, ContactSourceEnum.PHN_SYS.getCode())){
                return personalContact;
            }
            personalContact.setContactServiceId(vo.getId());
            personalContact.setSourceScene(vo.getSourceScene());
            personalContact.setPhnSystemPhoneType(vo.getPhoneType());
            personalContact.setUpdatedAt(new Date());
            personalContactMapper.updateByPrimaryKey(personalContact);
            // 提前返回
            return personalContact;
        }
    }

    /**
     * 保存号码平台传来的联系人信息
     */
    private PersonalContact saveOrUpdatePersonContactByPhonePlatform(CaseInfo caseInfo, CustomerContactInfoVO vo) {
        // 查询库中是否存在(号码唯一性是根据caseNumber+contValue+contactRelation确定)
        // 需要根据号码平台的码值映射，查找ares库中的联系人是否已经从DP上游获取
        HashMap<String, String> phoneTypeMap = configs.getAresPhoneRelationMapping();
        String contactRelation = phoneTypeMap.get(vo.getPhoneType());
        if (StringUtils.isBlank(contactRelation)) {
            contactRelation = vo.getPhoneType();
        }
        List<PersonalContact> personalContactList = personalContactMapper.findByCaseNumberAndContValueAndContactRelation(caseInfo.getCaseNumber(), vo.getPhone(), contactRelation);
        PersonalContact personalContact;
        Date now = new Date();
        if (!CollectionUtils.isEmpty(personalContactList)) {
            personalContact = personalContactList.get(0);
            if (StringUtils.isBlank(personalContact.getContactServiceId())
                    && !Objects.equals(personalContact.getSource(), ContactSourceEnum.PHN_SYS.getCode())) {
                // 走到这说明此号码早已存在于DP推过来的数据中,更新一下serviceId表明这个号码在号码平台也有
                personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                personalContact.setContactServiceId(vo.getId());
                personalContact.setSourceScene(vo.getSourceScene());
                personalContact.setPhnSystemPhoneType(vo.getPhoneType());
                personalContact.setUpdatedAt(new Date());
                personalContactMapper.updateByPrimaryKey(personalContact);
                // 提前返回
                return personalContact;
            } else {
                if (!Objects.equals(personalContact.getSource(), ContactSourceEnum.PHN_SYS.getCode())) {
                    return personalContact;
                }
            }
        } else {
            // 根据contact_service_id查是否已经收录到号码平台中
            PersonalContact optional = personalContactMapper.findByContactServiceId(vo.getId());
            if (optional != null) {
                personalContact = optional;
                if (Objects.equals(personalContact.getSource(), ContactSourceEnum.ORI_SYS.getCode())) {
                    return personalContact;
                }
            } else {
                personalContact = new PersonalContact();
                personalContact.setContactServiceId(vo.getId());
                personalContact.setCreatedAt(now);
                personalContact.setOperatorId(0L);
                personalContact.setOperatorRealName(Constants.SYSTEM);
            }
        }
        personalContact.setContactServiceId(vo.getId());
        personalContact.setCaseNumber(caseInfo.getCaseNumber());
        personalContact.setCustomerName(caseInfo.getCustomerName());
        personalContact.setContName(vo.getUseName());
        personalContact.setContValue(vo.getPhone());
        HashMap<String, String> socialMap = new HashMap<>(8);
        configs.getAresPhoneSocialRelationMapping().forEach((k,v)->{
            socialMap.put(v,k);
        });
        personalContact.setSocialRelation(StringUtils.isBlank(socialMap.get(vo.getUseRelation())) ? Constants.OTHER : socialMap.get(vo.getUseRelation()));
        personalContact.setContactRelation(contactRelation);
        personalContact.setPhoneType(PhoneType.MOBILE.name());
        personalContact.setUpdatedAt(now);
        personalContact.setSource(ContactSourceEnum.PHN_SYS.getCode());
        personalContact.setSourceScene(vo.getSourceScene());
        personalContact.setPhnSystemPhoneType(vo.getPhoneType());
        if (personalContact.getId() != null) {
            personalContactMapper.updateByPrimaryKey(personalContact);
        }else {
            personalContact.setShowStrategyFlag(1);
            personalContactMapper.insertSelective(personalContact);
        }
        return personalContact;
    }
    private String getPhoneHome(List<String> aresMunicipality, String mobile){
        StringBuilder phoneHome = new StringBuilder();
        try {
            PhoneHomeResp phoneHomeResp = phoneHomeFeignClient.getPhoneHomeByPhoneNo(mobile);
            if (Objects.nonNull(phoneHomeResp)) {
                phoneHome.append("(");
                if (aresMunicipality.contains(phoneHomeResp.getProvince())) {
                    phoneHome.append(phoneHomeResp.getProvince());
                }else {
                    phoneHome.append(phoneHomeResp.getProvince()).append("|").append(phoneHomeResp.getCity());
                }
                phoneHome.append(")");
            }
        }catch (Exception e){
            log.error("获取号码归属地异常", e);
        }
        return phoneHome.toString();
    }

    /**
     * 号码权限控制
     */
    private void dealPhoneByAuth(List<PersonalContactsResponse> personalContactsResponseList, UserModel userModel, List<ConstantConfig> constantConfigList) {
        List<PhoneTypeRoleVo> phoneTypeRoleResponseList = queryPhoneTypeByRoleList(new ArrayList<>(userModel.getRoleIds()), constantConfigList);
        Map<String, List<PhoneTypeRoleVo>> authMap = phoneTypeRoleResponseList.stream().collect(Collectors.groupingBy(PhoneTypeRoleVo::getParamCode));
        personalContactsResponseList.removeIf(response -> {
            if (StringUtils.isBlank(response.getSortCode())) {
                return false;
            } else {
                List<PhoneTypeRoleVo> phoneTypeRoleResponses = authMap.get(response.getSortCode());
                if (CollectionUtils.isEmpty(phoneTypeRoleResponses)) {
                    return false;
                } else {
                    PhoneTypeRoleVo phoneTypeRoleResponse = phoneTypeRoleResponses.get(0);
                    // 取反的逻辑:有权限返回false从集合不剔除,无权限则返回true从集合剔除
                    return !phoneTypeRoleResponse.isAuthFlag();
                }
            }
        });
    }

    /**
     * 查询多个角色关联的去重后的号码权限常量
     *
     * @return
     */
    public List<PhoneTypeRoleVo> queryPhoneTypeByRoleList(List<Long> roleIdList, List<ConstantConfig> constantConfigList) {
        if (CollectionUtils.isEmpty(constantConfigList)) {
            return new ArrayList<>(0);
        }
        constantConfigList.sort(Comparator.comparing(ConstantConfig::getParamCode));
        // 查询多个角色关联的常量
        List<PlcRoleConstantRelation> constantRelationList = plcRoleConstantRelationMapper.findByByRoleIdList(roleIdList);
        return genPhoneTypeRoleResponse(constantConfigList, constantRelationList);
    }

    private List<PhoneTypeRoleVo> genPhoneTypeRoleResponse(List<ConstantConfig> constantConfigList, List<PlcRoleConstantRelation> constantRelationList) {
        Map<String, List<PlcRoleConstantRelation>> constantMap = constantRelationList.stream().collect(Collectors.groupingBy(PlcRoleConstantRelation::getParamCode));
        return constantConfigList.stream().map(constant -> {
            PhoneTypeRoleVo phoneTypeRoleResponse = new PhoneTypeRoleVo();
            phoneTypeRoleResponse.setId(constant.getId());
            phoneTypeRoleResponse.setParamCode(constant.getParamCode());
            phoneTypeRoleResponse.setParamName(constant.getParamName());
            phoneTypeRoleResponse.setParamValue(constant.getParamValue());
            List<PlcRoleConstantRelation> hasConstantList = constantMap.get(constant.getParamCode());
            phoneTypeRoleResponse.setAuthFlag(!CollectionUtils.isEmpty(hasConstantList));
            return phoneTypeRoleResponse;
        }).collect(Collectors.toList());
    }

    /**
     * 相同号码去重
     */
    private void duplicatePhoneList(List<PersonalContactsResponse> personalContactsResponseList) {
        Map<String, Integer> distinctMap = new HashMap<>();
        //根据排序码排序,排序码相同,根据最近接通时间倒序,最近接通时间为null,根据创建时间倒序
        personalContactsResponseList.sort(Comparator.comparing(PersonalContactsResponse::getSortLevel)
                .thenComparing(Comparator.comparing(PersonalContactsResponse::getFollowAcceptedTime, Comparator.nullsFirst(Comparator.naturalOrder())).reversed())
                .thenComparing(Comparator.comparing(PersonalContactsResponse::getCreatedAt, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()));
        Map<Long, String> contactValueMap = personalContactsResponseList.stream()
                .filter(v -> StringUtils.equals(v.getContactRelation(), Constants.REGISTRATION_NUMBER))
                .collect(Collectors.toMap(k -> k.getId(), v -> v.getContValue(), (k1, k2) -> k1));
        Set<Long> idList = new HashSet();
        if (!CollectionUtils.isEmpty(contactValueMap)) {
            idList = contactValueMap.keySet();
            contactValueMap.values().forEach(v -> distinctMap.put(v, 1));
        }
        Set<Long> finalIdList = idList;
        personalContactsResponseList.removeIf(personalContactsResponse -> {
            boolean flag = distinctMap.containsKey(personalContactsResponse.getContValue());
            if (flag) {
                if (finalIdList.contains(personalContactsResponse.getId())) {
                    return false;
                }
                return true;
            } else {
                distinctMap.put(personalContactsResponse.getContValue(), 1);
                return false;
            }
        });
    }

    public void setFeatureSceneValue(List<PersonalContactsResponse> personalContactsResponseList,String tenantCode){
        if(!Constants.OPEN.equals(configs.getAresFeatureScene())){
            return;
        }
        List<PortraitFeatureConf> portraitFeatureConfList = portraitFeatureConfMapper.findBySourceAndScene(Constants.PHONE_TYPE, FeatureSourceEnum.FEATURE_HUB.name(), tenantCode);
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(portraitFeatureConfList)){
            return;
        }
        personalContactsResponseList.parallelStream().forEach(personalContactsResponse -> {
            personalContactsResponse.setFeatureValues(execFeatureValue(personalContactsResponse.getContValue(),portraitFeatureConfList,tenantCode));
        });

    }

    public List<Map<String,String>>  execFeatureValue(String mobile,List<PortraitFeatureConf> portraitFeatureConfList,String tenantCode){
        String strTemp="aresPlus:tag:%s:%s";
        Map<String,String> paramMapFeatureHub=new HashMap<>(10);
        Map<String,String> resMap=new HashMap<>(10);
        Map<String,String> paramMap=new HashMap<>(10);
        try{
            byte[] sha256 = DigestUtil.sha256(mobile);
            String encodeMobile = HexUtil.encodeHexStr(sha256);
            portraitFeatureConfList.forEach(conf->{
                //redis取值过滤
                String key = String.format(strTemp,conf.getFeatureKey(),mobile);
                Object obj1 = jacksonObjectRedisTemplate.opsForValue().get(key);
                String redisValue = obj1 == null ? null : obj1.toString();
                if(StringUtils.isEmpty(redisValue)){
                    paramMapFeatureHub.put(conf.getFeatureKey(),conf.getFeatureSource());
                }else{
                    paramMap.put(conf.getFeatureKey(),redisValue);
                }

            });
            log.debug("paramMapFeatureHub:{}", paramMapFeatureHub);
            //特征
            if (!paramMapFeatureHub.isEmpty()) {
                //目前只查数禾内部
                List<String> keys = new ArrayList<>(paramMapFeatureHub.keySet());
                HttpClientThreadLocal.setConnectTimeout(2000);
                HttpClientThreadLocal.setReadTimeout(2000);
                // 获取输入项值
                resMap.putAll(featureStoreService.fetchFeatureValues(keys,
                        encodeMobile,
                        FeatureIdTypeEnum.DEV_ID.name()));
            }
            log.debug("resMap:{}", resMap);

            //放入redis
            resMap.entrySet().stream().forEach(stringEntry -> {
                String value = stringEntry.getValue();
                if (value == null) {
                    return;
                }
                String key = String.format(strTemp, stringEntry.getKey(), mobile);
                jacksonObjectRedisTemplate.opsForValue().set(key, value, 240L, TimeUnit.MINUTES);
            });
        }catch (Exception e){
            // 异常处理
            ExceptionUtil.dealFeignClientException(e, "execFeatureValue error");
        }

        List<Map<String,String>> featureValues = new ArrayList<>();
        resMap.putAll(paramMap);
        portraitFeatureConfList.forEach(codeConfig->{
            Map<String,String> temp = new HashMap<>();
            temp.put(Constants.FEATURE_NAME, codeConfig.getFeatureName());
            temp.put(Constants.FEATURE_VALUE, resMap.get(codeConfig.getFeatureKey()));
            featureValues.add(temp);
        });
        return featureValues;
    }

    public void setListHubTagValue(List<PersonalContactsResponse> personalContactsResponseList,String tenantCode){
        if(!Constants.OPEN.equals(configs.getAresListHubTag())){
            return;
        }
        personalContactsResponseList.parallelStream().forEach(personalContactsResponse->{
            personalContactsResponse.setListHubTag(execListHub(personalContactsResponse.getContValue()));
        });

    }

    public String execListHub(String mobiles){
        try{
            String sha256Mobile = HexUtil.encodeHexStr(DigestUtil.sha256(mobiles));
            HttpClientThreadLocal.setConnectTimeout(1000);
            HttpClientThreadLocal.setReadTimeout(1000);
            ListContentBo listContentBo = listhubApiFeignClient.queryListContent(null,configs.getAresListHubTagContact(),sha256Mobile);
            if(listContentBo!=null){
                return listContentBo.getRemark();
            }
        }catch (Exception e){
            log.warn("execListHub:{}",mobiles,e);
        }
        return null;

    }

    /**
     * 上传文件
     * @param file    file
     * @param category category
     * @param userModel userModel
     * @return AddPersonUploadResp
     * @throws IOException IOException
     */
    public AddPersonUploadResp uploadFile(MultipartFile file, String category, UserModel userModel) throws IOException {
        Map<String, String> aresplusOssPathFileCategory = configs.getAresplusOssPathFileCategory();
        // req
        byte[] fileBytes = file.getBytes();
        String fileName = file.getOriginalFilename();
        String fileContentType = file.getContentType();
        // do
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        String fileOssPath = aresplusOssPathFileCategory.get(category);
        if(StringUtils.isEmpty(fileOssPath)){
            log.warn("addPerson upload fail,fileOssPath is null,fileName:{},userId:{},category:{}", fileName, userModel.getUserId(), category);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        boolean uploadResult;
        try {
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(fileBytes), fileContentType);
        } catch (Exception e) {
            log.info("addPerson upload fail,fileName:{},userId:{}", fileName, userModel.getUserId());
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(FileCategoryEnum.ADD_PERSONAL.getCode());
        plcCollectionFileInfo.setFileName(fileName);
        plcCollectionFileInfo.setFilePath(fileOssPath + cn.caijiajia.aresplus.dto.common.Constants.SEPARATOR + newFileName);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
        Long id = plcCollectionFileInfo.getId();
        log.info("addPerson upload suc,fileId:{},userId:{}", id, userModel.getUserId());
        // resp
        AddPersonUploadResp resp = new AddPersonUploadResp();
        resp.setFileId(id);
        return resp;
    }

    /**
     * 新增联系人
     * @param req PersonalContactRequest
     * @param userModel userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> addPersonalContact(PersonalContactRequest req, UserModel userModel) {
        HashMap<String, Object> objectObjectHashMap = new HashMap<>();
        String caseNumber = req.getCaseNumber();
        String key = RedisLockKey.ADD_PERSONAL_CONTACT_CASE_NUMBER.getCode() + caseNumber;
        boolean isLock = distributedLock.tryLock(key);
        if(isLock){
            String uid = null;
            Long applyId = null;
            try {
                //虚拟码转号码
                if (req.getCallType() == 1) {
                    req.setContValue(fakeMobileFeignClient.getRealMobile(req.getContValue()));
                }
                //先判断该客户是否存在
                CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
                if(caseInfo == null){
                    objectObjectHashMap.put("result", "202");
                    objectObjectHashMap.put("description", "无效客户号，不能添加！");
                    insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.FAIL.name(), "无效客户号，不能添加！", null, uid, null);
                    return objectObjectHashMap;
                }
                uid = caseInfo.getUid();
                //判断该客户是否已经存在申请中的数据
                List<PlcContactAddApply> plcContactAddApplyList = plcContactAddApplyMapper.selectByCaseNumber(caseNumber);
                if(!CollectionUtils.isEmpty(plcContactAddApplyList) && checkApplyCategory(plcContactAddApplyList)){
                    objectObjectHashMap.put("result", "202");
                    objectObjectHashMap.put("description", "该客户已经存在申请中的数据，不能添加！");
                    insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.FAIL.name(), "该客户已经存在申请中的数据，不能添加！", null, uid, null);
                    return objectObjectHashMap;
                }
                //判断附件id是否存在，存在就校验
                if(req.getFileId() != null){
                    PlcCollectionFileInfo fileInfo = plcCollectionFileInfoMapper.findById(req.getFileId());
                    if(fileInfo == null){
                        objectObjectHashMap.put("result", "202");
                        objectObjectHashMap.put("description", "附件不存在，不能添加！");
                        insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.FAIL.name(), "附件不存在，不能添加！", null, uid, null);
                        return objectObjectHashMap;
                    }
                }
                //判断联系人是否存在
                List<PersonalContact> personalContacts = personalContactMapper.findByCaseNumberAndContValueAndContactRelation(caseNumber, req.getContValue(), req.getContactRelation());
                if(!CollectionUtils.isEmpty(personalContacts)){
                    objectObjectHashMap.put("result", "202");
                    objectObjectHashMap.put("description", "该客户已经存在该联系人，不能添加！");
                    insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.FAIL.name(), "该客户已经存在该联系人，不能添加！", null, uid, null);
                    return objectObjectHashMap;
                }
                //调策略判断是否可以添加
                byte[] sha256 = DigestUtil.sha256(req.getContValue());
                String encodeMobile = HexUtil.encodeHexStr(sha256);

                Map<String,Object> paramMap = new HashMap<>();
                paramMap.put("mobile",req.getContValue());
                paramMap.put("mobile_sha256",encodeMobile);
                paramMap.put("scene_type",7);
                paramMap.put("uid",caseInfo.getUid());
                paramMap.put("oper_time",DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
                paramMap.put("oper_name",userModel.getUserName());
                CallAssistResultVo callAssistResultVo = callAssistService.callAssistControl(caseInfo.getUid(),req.getContValue(),userModel.getUserName(),"add_mobile",paramMap);
                if(callAssistResultVo.getIsAllowCall() == null || !callAssistResultVo.getIsAllowCall()){
                    objectObjectHashMap.put("result", "202");
                    objectObjectHashMap.put("description", StringUtils.isEmpty(callAssistResultVo.getRefuseMsg()) ? "该号码策略不通过！" : callAssistResultVo.getRefuseMsg());
                    insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.FAIL.name(), callAssistResultVo.getRefuseMsg(), null, uid, null);
                    return objectObjectHashMap;
                }
                //先插入申请记录
                applyId = insertAddApply(req, userModel, PlcContactAddApplyStatusEnum.AUDITING.name(), null, null, uid, null);
                // 发起审批
                ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
                approvalCreateReq.setApplyCategory(ApplyCategory.CONTACT_ADD.name());
                approvalCreateReq.setApplyUserId(userModel.getUserId());
                approvalCreateReq.setCaseNumber(caseInfo.getCaseNumber());
                approvalCreateReq.setApplyDescription(req.getApplyReason());
                if (req.getFileId() != null) {
                    approvalCreateReq.setFileIdList(Collections.singletonList(req.getFileId()));
                }
                // 脱敏申请内容
                String contValue = req.getContValue();
                PersonApprovalDataBo dataBo = new PersonApprovalDataBo();
                dataBo.setContactRelation(req.getContactRelation());
                dataBo.setContName(req.getContName());
                dataBo.setContValue(PrivacyUtil.encryptMobile(contValue));
                dataBo.setSocialRelation(req.getSocialRelation());
                dataBo.setPhoneType(req.getPhoneType().getDesc());
                dataBo.setCaseNumber(caseNumber);
                dataBo.setUid(uid);
                dataBo.setSource(req.getMobSource());
                approvalCreateReq.setData(JsonUtil.writeValueAsString(dataBo));
                // 敏感数据
                PersonApprovalSensitiveDataBo sensitiveDataBo = new PersonApprovalSensitiveDataBo();
                sensitiveDataBo.setContValue(contValue);
                approvalCreateReq.setSensitiveData(JsonUtil.writeValueAsString(sensitiveDataBo));
                // 发起审批
                ApprovalResultResp resp = approval.createAndAutoApproval(approvalCreateReq);
                if (resp == null || StringUtils.isBlank(resp.getApplyNo())) {
                    log.warn("审批发起失败，请稍后重试！");
                    updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), "审批发起失败，请稍后重试！", null);
                    objectObjectHashMap.put("result", "202");
                    objectObjectHashMap.put("description", "审批发起失败，请稍后重试！");
                    return objectObjectHashMap;
                }
                processApprovalResults(req, userModel, resp, applyId, caseInfo.getCustomerName());
                //判断申请后返回的状态是否为成功，如果是成功的话添加联系人
                objectObjectHashMap.put("result", "200");
                objectObjectHashMap.put("description", "添加联系人申请成功！");
            } catch (Exception e) {
                log.warn("添加联系人申请失败！", e);
                objectObjectHashMap.put("result", "202");
                objectObjectHashMap.put("description", "添加联系人申请失败！");
                if(applyId != null){
                    updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), "添加联系人申请失败！", null);
                }
            } finally {
                distributedLock.unlock(key);
            }
        }
        return objectObjectHashMap;
    }

    /**
     * 添加或者修改联系人申请
     * @param req               PersonalContactRequest
     * @param userModel         UserModel
     * @param resp              ApprovalResultResp
     * @param applyId           applyId
     * @param customerName      customerName
     */
    public void processApprovalResults(PersonalContactRequest req, UserModel userModel, ApprovalResultResp resp, Long applyId, String customerName) {
        log.info("processApprovalResults start.req:{},userId:{},resp:{},applyId:{},customerName:{}", req, userModel.getUserId(), resp, applyId, customerName);
        //如果审批返回成功，则异步添加联系人
        CompletableFuture.runAsync(()->{
            //此方法会有两个地方使用，一个是在添加联系人接口，一个是在审批通过后MQ触发的消息中，所以这个方法要单独加锁
            String key = RedisLockKey.ADD_PERSONAL_CONTACT_APPLY_NO.getCode() + resp.getApplyNo();
            boolean isLock = distributedLock.tryLock(key);
            if(!isLock){
                return;
            }
            try{
                if(applyId != null){
                    //接口返回逻辑
                    if(ApplyStatus.PENDING.name().equals(resp.getApplyStatus())){
                        updateApplyById(applyId, PlcContactAddApplyStatusEnum.AUDITING.name(), null, resp.getApplyNo());
                    } else if(ApplyStatus.REJECT.name().equals(resp.getApplyStatus())){
                        updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), ApplyStatus.REJECT.getDesc(), resp.getApplyNo());
                    } else if(ApplyStatus.OVERDUE.name().equals(resp.getApplyStatus())){
                        updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), ApplyStatus.OVERDUE.getDesc(), resp.getApplyNo());
                    } else if(ApplyStatus.PASS.name().equals(resp.getApplyStatus())){
                        runAsyncPersonalContact(req, resp.getApplyNo(), userModel, customerName, applyId);
                    }
                } else {
                    //MQ触发的逻辑
                    addPersonalContactByMQ(resp);

                }
            } catch (BeansException e) {
                log.warn("添加联系人失败", e);
            } finally {
                distributedLock.unlock(key);
            }
        });

    }

    /**
     * MQ触发的添加联系人
     * @param resp ApprovalResultResp
     */
    private void addPersonalContactByMQ(ApprovalResultResp resp) {
        String applyNo = resp.getApplyNo();
        PlcContactAddApply apply = plcContactAddApplyMapper.selectByApplyNo(applyNo);
        if(apply == null){
            log.warn("addPersonalContactByMQ:根据applyNo查询申请表数据为空，applyNo:{}", applyNo);
            return;
        }
        String status = apply.getStatus();
        Long applyId = apply.getId();
        if(PlcContactAddApplyStatusEnum.SUCCESS.name().equals(status) || PlcContactAddApplyStatusEnum.FAIL.name().equals(status)){
            log.info("addPersonalContactByMQ:根据applyNo查询申请表数据状态为{},applyNo:{}", status, applyNo);
            return;
        }
        if(PlcContactAddApplyStatusEnum.AUDITING.name().equals(status)){
            if(ApplyStatus.REJECT.name().equals(resp.getApplyStatus())){
                updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), ApplyStatus.REJECT.getDesc(), resp.getApplyNo());
            } else if(ApplyStatus.OVERDUE.name().equals(resp.getApplyStatus())){
                updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), ApplyStatus.OVERDUE.getDesc(), resp.getApplyNo());
            } else if(ApplyStatus.PASS.name().equals(resp.getApplyStatus())){
                //判断联系人是否存在
                List<PersonalContact> personalContacts = personalContactMapper.findByCaseNumberAndContValueAndContactRelation(apply.getCaseNumber(), apply.getContValue(), apply.getContactRelation());
                if(!CollectionUtils.isEmpty(personalContacts)){
                    log.warn("addPersonalContactByMQ:根据applyNo查询联系人数据不为空，applyNo:{}", applyNo);
                    updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), "MQ:根据applyNo查询联系人数据不为空", resp.getApplyNo());
                    return;
                }
                PlcUser user = plcUserMapper.findById(apply.getOperatorId());
                CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(apply.getCaseNumber());

                //调策略判断是否可以添加
                byte[] sha256 = DigestUtil.sha256(apply.getContValue());
                String encodeMobile = HexUtil.encodeHexStr(sha256);

                Map<String,Object> paramMap = new HashMap<>();
                paramMap.put("mobile",apply.getContValue());
                paramMap.put("mobile_sha256",encodeMobile);
                paramMap.put("scene_type",7);
                paramMap.put("uid",apply.getUid());
                paramMap.put("oper_time",DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
                paramMap.put("oper_name",user.getUserName());
                CallAssistResultVo callAssistResultVo = callAssistService.callAssistControl(apply.getUid(),apply.getContValue(),user.getUserName(),"add_mobile",paramMap);
                if(callAssistResultVo.getIsAllowCall() == null || !callAssistResultVo.getIsAllowCall()){
                    log.warn("addPersonalContactByMQ:策略判断不可添加，applyNo:{}, msg:{}", applyNo, callAssistResultVo.getRefuseMsg());
                    updateApplyById(applyId, PlcContactAddApplyStatusEnum.FAIL.name(), "MQ:策略判断不可添加", resp.getApplyNo());
                    return;
                }
                Long conId = insertPersonalContact(apply, caseInfo.getCustomerName());
                updateApplyBySuc(applyId, PlcContactAddApplyStatusEnum.SUCCESS.name(), conId, applyNo);
            }
        }
    }

    /**
     * MQ添加联系人
     *
     * @param apply        PlcContactAddApply
     * @param customerName customerName
     */
    private Long insertPersonalContact(PlcContactAddApply apply, String customerName) {
        PersonalContact personalContact = new PersonalContact();
        BeanUtils.copyProperties(apply, personalContact);
        personalContact.setOperatorRealName(apply.getOperatorName());
        personalContact.setCustomerName(customerName);
        personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
        personalContact.setId(null);
        personalContactMapper.insertSelective(personalContact);
        return personalContact.getId();
    }

    /**
     * 异步添加联系人
     * @param req        PersonalContactRequest
     * @param applyNo    applyNo
     * @param userModel  userModel
     * @param customerName customerName
     */
    private void runAsyncPersonalContact(PersonalContactRequest req, String applyNo, UserModel userModel, String customerName, Long applyId) {
        PersonalContact personalContact = new PersonalContact();
        BeanUtils.copyProperties(req, personalContact);
        personalContact.setOperatorId(userModel.getUserId());
        personalContact.setOperatorRealName(userModel.getRealName());
        personalContact.setCustomerName(customerName);
        personalContact.setCreatedAt(new Date());
        personalContact.setUpdatedAt(new Date());
        personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
        personalContact.setPhoneType(req.getPhoneType().getCode());
        personalContactMapper.insertSelective(personalContact);
        //根据applyNo查询申请表数据
        updateApplyBySuc(applyId, PlcContactAddApplyStatusEnum.SUCCESS.name(), personalContact.getId(), applyNo);
    }

    /**
     * 判断是否是重复申请
     * @param plcContactAddApplyList plcContactAddApplyList
     * @return boolean
     */
    private boolean checkApplyCategory(List<PlcContactAddApply> plcContactAddApplyList) {
        for (PlcContactAddApply apply : plcContactAddApplyList){
             if(!PlcContactAddApplyStatusEnum.SUCCESS.toString().equals(apply.getStatus()) && !PlcContactAddApplyStatusEnum.FAIL.toString().equals(apply.getStatus())){
                 return true;
             }
        }
        return false;
    }

    /**
     * 添加申请数据
     *
     * @param req       PersonalContactRequest
     * @param userModel userModel
     * @param status    状态
     * @param failMsg   错误信息
     * @param applyNo   申请单号
     * @param uid       uid
     * @param conId     conId
     * @return Long
     */
    private Long insertAddApply(PersonalContactRequest req, UserModel userModel, String status, String failMsg, String applyNo, String uid, Long conId){
        //新增申请数据
        Date now = new Date();
        PlcContactAddApply addApply = new PlcContactAddApply();
        BeanUtils.copyProperties(req, addApply);
        addApply.setStatus(status);
        addApply.setFailMsg(failMsg);
        addApply.setApplyNo(applyNo);
        addApply.setUid(uid);
        addApply.setOperatorName(userModel.getRealName());
        addApply.setOperatorId(userModel.getUserId());
        addApply.setOperatorTime(now);
        addApply.setCreatedAt(now);
        addApply.setUpdatedAt(now);
        addApply.setContId(conId);
        addApply.setPhoneType(req.getPhoneType().getCode());
        plcContactAddApplyMapper.insert(addApply);
        return addApply.getId();
    }

    /**
     * 根据id更新申请单状态
     * @param applyId    applyId
     * @param status     status
     * @param failMsg    failMsg
     * @param applyNo    applyNo
     */
    private void updateApplyById(Long applyId, String status, String failMsg, String applyNo){
        PlcContactAddApply addApply = new PlcContactAddApply();
        addApply.setId(applyId);
        addApply.setStatus(status);
        addApply.setFailMsg(failMsg);
        addApply.setApplyNo(applyNo);
        plcContactAddApplyMapper.updateByPrimaryKeySelective(addApply);
    }

    /**
     * 根据id更新申请单状态
     * @param applyId    applyId
     * @param status     status
     * @param conId      conId
     */
    private void updateApplyBySuc(Long applyId, String status, Long conId, String applyNo){
        PlcContactAddApply addApply = new PlcContactAddApply();
        addApply.setId(applyId);
        addApply.setStatus(status);
        addApply.setContId(conId);
        addApply.setApplyNo(applyNo);
        plcContactAddApplyMapper.updateByPrimaryKeySelective(addApply);
    }
}
