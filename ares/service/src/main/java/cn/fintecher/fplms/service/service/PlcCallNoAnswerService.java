package cn.fintecher.fplms.service.service;

import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CallRecordListResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Plc call no answer service.
 */
@Service
@Slf4j
public class PlcCallNoAnswerService {

    @Autowired
    private CallRecordService callRecordService;

    @Autowired
    private PlcCallNoAnswerRecordRepository plcCallNoAnswerRecordRepository;

    @Autowired
    private PlcCallRecordExtRepository plcCallRecordExtRepository;

    @Autowired
    private PlcCallRecordExtendService plcCallRecordExtendService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Autowired
    private LoanInfoRepository loanInfoRepository;

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private PlcCallRecordExtendRepository plcCallRecordExtendRepository;
    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;

    @Resource
    private Configs configs;

    @Resource
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    /**
     * 处理未接电话回调请求。
     *
     * @param request 包含呼叫未接通详细信息的请求对象，例如呼叫的发起方、接收方和未接通的时间等。                该参数用于指导后续的业务逻辑处理，例如记录日志、发送通知等。 该方法不返回任何值，其主要作用是处理并响应特定的未接电话回调请求。
     */
    public void dealNoAnswerCallback(CallNoAnswerRequest request) {
        if (!Objects.equals(request.getCallType(), 2) && !Objects.equals(request.getCallType(), 6)) {
            log.info("呼叫方式不为2或6,不处理,connId={}", request.getConnId());
            return;
        }
        // 如果传了uid,需要根据uid和手机号查出联系人信息,将request参数补全
        if (StringUtils.isNotBlank(request.getUid())) {
            CaseInfo caseInfo = caseInfoRepository.findByUid(request.getUid());
            if (Objects.nonNull(caseInfo)) {
                request.setCaseNumber(caseInfo.getCaseNumber());
                List<PersonalContact> contactList = personalContactRepository.findByCaseNumber(caseInfo.getCaseNumber());
                // 筛选出手机号一致的联系人
                PersonalContact personalContact = contactList.stream().filter(contact -> Objects.equals(contact.getContValue(), request.getAni())).findFirst().orElse(null);
                if (Objects.nonNull(personalContact)) {
                    request.setContId(personalContact.getId());
                }
            }
        }

        // 记录电话流水
        AddCallRecordRequest addCallRecordRequest = new AddCallRecordRequest();
        addCallRecordRequest.setCallType(request.getCallType() + "");
        addCallRecordRequest.setCaseNumber(request.getCaseNumber());
        addCallRecordRequest.setConnId(request.getConnId());
        addCallRecordRequest.setContId(Objects.isNull(request.getContId()) ? 0 : request.getContId());
        addCallRecordRequest.setContPhone(request.getAni());
        addCallRecordRequest.setAni(request.getAni());
        addCallRecordRequest.setDnis(request.getDnis());
        //根据connId生成lock
        String lockKey = DistributedLockConstant.NO_ANSWER_RECORD_CONNID_LOCK + request.getConnId();
        try{
            //加锁
            distributedLock.lock(lockKey);
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findPlcCallRecordByConnId(request.getConnId());
            //如果不存在则写入
            if(plcCallRecord==null){
                callRecordService.saveCallRecordByNoAnswer(addCallRecordRequest, null);
            }else {
                log.info("幂等拦截,inbound未接听connId={}重复请求", request.getConnId());
                return;
            }
        }finally {
            distributedLock.unlock(lockKey);
        }


        if(StringUtils.isNotBlank(request.getBusinessCode())){
            PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
            plcCallRecordExt.setCallId(addCallRecordRequest.getCallId());
            plcCallRecordExt.setBusinessCode(request.getBusinessCode());
            plcCallRecordExt.setUpdatedAt(new Date());
            plcCallRecordExt.setCreatedAt(new Date());
            plcCallRecordExt.setLostCall("0");
            plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
        }

        // 幂等判断
        Optional<PlcCallNoAnswerRecord> optional = plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(addCallRecordRequest.getCallId());
        if (optional.isPresent()) {
            log.info("幂等拦截,inbound未接听callId={}重复请求", addCallRecordRequest.getCallId());
            return;
        }
        // 记录电话未接听明细表
        CaseInfo caseInfo = this.saveNoAnswerRecord(request, addCallRecordRequest.getCallId());

        // 案件存在的情况下,记录催记
        if (Objects.nonNull(caseInfo)) {
            CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
            caseFollowupRecord.setCallId(addCallRecordRequest.getCallId());
            caseFollowupRecord.setCaseNumber(caseInfo.getCaseNumber());
            caseFollowupRecord.setTargetPhone(addCallRecordRequest.getAni());
            caseFollowupRecord.setPhoneCode("HRWJT");
            caseFollowupRecord.setFollowAmount(0);
            caseFollowupRecord.setCheckTime(null);
            caseFollowupRecord.setCheckAt(null);
            caseFollowupRecord.setFollowContent("呼入未接听");
            caseFollowupRecord.setOperatorId(0L);
            caseFollowupRecord.setOperatorRealName("system");
            Date now = new Date();
            caseFollowupRecord.setCreatedAt(now);
            caseFollowupRecord.setOperatorTime(now);
            caseFollowupRecord.setUpdatedAt(now);
            caseFollowupRecord.setCallType(1);
            caseFollowupRecordRepository.save(caseFollowupRecord);

            // 更新plc_case_info_record表最后呼入时间
            caseInfoRecordRepository.updateLastInboundTime(now, caseInfo.getCaseNumber());

            // 发送消息提醒
            this.sendMessage(caseInfo,request.getResponsibleId(),request.getBusinessCode() );
        }
        log.info("手机号:{}的电话呼入未接听,回调处理成功,connId={}", request.getAni(), request.getConnId());
    }

    /**
     * 保存未接通记录的方法。
     *
     * @param request 包含呼叫未接通请求的详细信息。
     * @param callId 呼叫的唯一标识符。
     * @return 返回一个CaseInfo对象，包含保存后的案件信息。
     */
    private CaseInfo saveNoAnswerRecord(CallNoAnswerRequest request, String callId) {
        CaseInfo result = null;
        // 记录呼入未接听明细表
        PlcCallNoAnswerRecord plcCallNoAnswerRecord = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord.setCallId(callId);
        plcCallNoAnswerRecord.setCaseNumber(request.getCaseNumber());
        plcCallNoAnswerRecord.setUid(request.getUid());
        plcCallNoAnswerRecord.setCallType(request.getCallType());
        // 查询uid
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(request.getCaseNumber());
            if (Objects.nonNull(caseInfo)) {
                plcCallNoAnswerRecord.setUid(caseInfo.getUid());
            }
            result = caseInfo;
        }
        plcCallNoAnswerRecord.setAni(request.getAni());
        plcCallNoAnswerRecord.setDnis(request.getDnis());
        plcCallNoAnswerRecord.setConnId(request.getConnId());

        // 查询联系人
        if (Objects.nonNull(request.getContId())) {
            PersonalContact personalContact = personalContactRepository.findById(request.getContId()).orElse(null);
            if (Objects.nonNull(personalContact)) {
                plcCallNoAnswerRecord.setContactId(personalContact.getId());
                plcCallNoAnswerRecord.setContactName(personalContact.getContName());
            }
        }
        plcCallNoAnswerRecord.setRecallStatus((byte) 0);
        Date now = new Date();
        plcCallNoAnswerRecord.setCallTime(now);
        plcCallNoAnswerRecord.setCreatedAt(now);
        plcCallNoAnswerRecord.setUpdatedAt(now);
        plcCallNoAnswerRecord.setBusinessCode(request.getBusinessCode());
        plcCallNoAnswerRecord.setAgentId(request.getAgentId());
        //根据坐席查对应的userId
        if(StringUtils.isNotBlank(request.getAgentId())){
            PlcUserAgentRecord user = plcUserAgentRecordRepository.findByAgentId(request.getAgentId());
            if(user!=null){
                plcCallNoAnswerRecord.setResponsibleId(user.getUserId());
                request.setResponsibleId(user.getUserId());
            }
        }
        plcCallNoAnswerRecordRepository.save(plcCallNoAnswerRecord);
        return result;
    }

    /**
     * 查询未接来电列表。
     *
     * @param request   查询请求对象，包含查询条件和分页信息。
     * @param userModel the user model
     * @return 返回未接来电列表的页面对象 ，包含当前页的未接来电数据和分页信息。
     */
    public Page<CallRecordListResponse> queryNoAnswerList(CallRecordListRequest request, UserModel userModel) {
        Pageable pageable = PageRequest.of(request.getPageNumber().intValue(), request.getPageSize().intValue());

        //如果有订单号 先根据订单号查案件
        String queryCaseNumber = null;
        if (StringUtils.isNotBlank(request.getOrderNo())) {
            List<LoanInfo> loanInfoList = loanInfoRepository.findByLoanNo(request.getOrderNo());
            List<String> caseNumberList = loanInfoList.stream().map(LoanInfo::getCaseNumber).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(caseNumberList)) {
                queryCaseNumber =caseNumberList.get(0);
            } else {
                return new PageImpl<>(new ArrayList<>(), pageable, 0L);
            }
        }
        //判断是否精确查caseNumber
        if(StringUtils.isNotBlank(request.getCaseNumber())) {
            //如果根据订单号没查到caseNumber
            if(StringUtils.isBlank(queryCaseNumber)){
                queryCaseNumber=request.getCaseNumber();
            }else{
                //如果传入的caseNumber和订单对应的caseNumber不一致，则返回空
                if(!queryCaseNumber.equals(request.getCaseNumber())){
                    return new PageImpl<>(new ArrayList<>(), pageable, 0L);
                }
            }
        }
        List<String> caseNumberList = new ArrayList<>();
        if(StringUtils.isNotBlank(request.getIdNo())
                ||StringUtils.isNotBlank(request.getCustomerName())){
            //先从plc_case_number中查询caseNumber
            List<String> caseNumbers = plcCallRecordServer.findCaseNumberByRequest(request.getUid(),request.getCustomerName(),request.getIdNo(),queryCaseNumber);
            if(CollectionUtils.isNotEmpty(caseNumbers)){
                if(StringUtils.isNotBlank(queryCaseNumber) && !caseNumbers.contains(queryCaseNumber)){
                    //如果传入的caseNumber和其他条件的信息不一致，则返回空
                    return new PageImpl<>(new ArrayList<>(), pageable, 0L);
                }else if(StringUtils.isNotBlank(queryCaseNumber) && caseNumbers.contains(queryCaseNumber)){
                    caseNumberList.add(queryCaseNumber);
                }else{
                    caseNumberList.addAll(caseNumbers);
                    queryCaseNumber = caseNumberList.get(0);
                }
            }else{
                caseNumberList.add("-1");
                queryCaseNumber = "-1";
            }
        }else{
            if(StringUtils.isNotBlank(queryCaseNumber)){
                caseNumberList.add(queryCaseNumber);
            }
        }
        String queryUserId="";
        List<Long> userIdList = new ArrayList<>();
        //数据权限
        if(DataAuthType.SELF.name().equals(userModel.getDataAuth())){
            queryUserId=userModel.getUserId().toString();
            userIdList.add(userModel.getUserId());
        }else if(DataAuthType.DEPARTMENT.name().equals(userModel.getDataAuth())){
            queryUserId=userModel.getUserId().toString();
            userIdList.addAll(userModel.getDeptAllUserId());
        }
        log.info("queryUserId:{}",queryUserId);
        log.info("userIdList:{}",userIdList);
        log.info("queryCaseNumber:{}",queryCaseNumber);
        log.info("caseNumberList:{}",caseNumberList);
        if(CollectionUtils.isEmpty(caseNumberList)){
            caseNumberList.add("-1");
        }
        if(CollectionUtils.isEmpty(userIdList)){
            userIdList.add(-1L);
        }
        Page<PlcCallNoAnswerRecordExt> pageResult = plcCallRecordExtRepository.selectNoAnswerListByPageNew(request, queryCaseNumber, caseNumberList, pageable,queryUserId,userIdList);
        Page<CallRecordListResponse> result = this.genCallRecordResponse(pageResult, pageable);
        // 处理dnis手机号脱敏,并给出加密手机串
        plcCallRecordServer.dealPhoneSecret(result);
        return result;
    }

    /**
     * 生成通话记录响应页面。
     *
     * @param pageResult 源数据页面对象，包含PLC未接通电话记录的扩展信息。
     * @param pageable   分页参数，用于定义分页查询的方式。
     * @return 返回一个通话记录列表响应页面对象 ，其中包含了处理后的通话记录信息。
     */
    public Page<CallRecordListResponse> genCallRecordResponse(Page<PlcCallNoAnswerRecordExt> pageResult, Pageable pageable) {
        if (pageResult.getTotalElements() == 0L) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0L);
        }
        List<String> caseNumberList = pageResult.getContent().stream().map(PlcCallNoAnswerRecordExt::getCaseNumber).collect(Collectors.toList());
        List<String> callIdList = pageResult.getContent().stream().map(PlcCallNoAnswerRecordExt::getCallId).collect(Collectors.toList());

        List<Long> userIdList = pageResult.getContent().stream().filter(e -> e.getResponsibleId()!=null ).map(PlcCallNoAnswerRecordExt::getResponsibleId).collect(Collectors.toList());

        Map<String,String> userMap = new HashMap<>();

        if(CollectionUtils.isNotEmpty(userIdList)){
            List<User> userList = userRepository.findByIdIn(userIdList);
            if(CollectionUtils.isNotEmpty(userList)){
                userList.stream().forEach(e->{
                    userMap.put(e.getId().toString(),e.getRealName());
                });
            }
        }


        //获取场景ID

        List<ConstantConfig> constantConfigs = constantConfigRepository.findByParentParamCode("ibRouteCode");
        Map<String,String> bizcodeMap = new HashMap<>();
        if(CollectionUtils.isNotEmpty(constantConfigs)){
            constantConfigs.forEach(e->{
                bizcodeMap.put(e.getParamCode(),e.getParamName());
            });
        }

        Map<String,String> callIdBizCodeMap = new HashMap<>();
        if(CollectionUtils.isNotEmpty(callIdList)){
            List<PlcCallRecordExt> exts = plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(callIdList);
            if(CollectionUtils.isNotEmpty(exts)){
                exts.forEach(e->{
                    callIdBizCodeMap.put(e.getCallId(),bizcodeMap.get(e.getBusinessCode()));
                });
            }
        }



        //查询分案表获取主催、协催
        Map<String,CaseInfo> caseInfoMap=new HashMap<>();
        if(CollectionUtils.isNotEmpty(caseNumberList)){
            List<CaseInfo> caseInfos = caseInfoRepository.findCaseInfoByCaseNumbers(caseNumberList);
            if(ObjectUtil.isNotEmpty(caseInfos)){
                caseInfos.forEach(e->{
                    caseInfoMap.put(e.getCaseNumber(),e);
                });
            }
        }


        // 查询今日拨打次数字段
        List<PlcCaseDaycall> plcCaseDaycallList = plcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(caseNumberList, DateUtils.convert2Str(new Date(), DateUtils.YMD));
        Map<String, List<PlcCaseDaycall>> dayCallMap = plcCaseDaycallList.stream().collect(Collectors.groupingBy(PlcCaseDaycall::getCaseNumber));
        // 查询phoneCode字段
        List<CaseFollowupRecord> followupRecordList = caseFollowupRecordRepository.findByCallIdIn(callIdList);
        Map<String, List<CaseFollowupRecord>> followupMap = followupRecordList.stream().collect(Collectors.groupingBy(CaseFollowupRecord::getCallId));
        List<CallRecordListResponse> responseList = pageResult.getContent().stream().map(record -> {
            CallRecordListResponse response = new CallRecordListResponse();
            response.setCallId(record.getCallId());
            response.setCaseNumber(record.getCaseNumber());
            response.setCustomerName(record.getCustomerName());
            response.setUid(record.getUid());
            response.setAni(record.getAni());
            response.setDnis(record.getDnis());
            response.setContactId(record.getContactId());
            response.setContactName(record.getContactName());
            response.setCallTime(record.getCreatedAt());
            response.setCallType(Objects.isNull(record.getCallType()) ? 0L : record.getCallType());
            response.setBusinessName(callIdBizCodeMap.get(record.getCallId()));
            if(record.getResponsibleId()!=null){
                response.setRealName(userMap.get(record.getResponsibleId().toString()));
            }
            List<CaseFollowupRecord> caseFollowupRecords = followupMap.get(record.getCallId());
            if (CollectionUtils.isNotEmpty(caseFollowupRecords)) {
                response.setPhoneCode(caseFollowupRecords.get(0).getPhoneCode());
            }
            if(ObjectUtil.isNotEmpty(caseInfoMap.get(record.getCaseNumber()))){
                if(CollectionUtils.isNotEmpty(caseInfoMap.get(record.getCaseNumber()).getCaseInfoRecords())){
                    CaseInfoRecord caseInfoRecord = caseInfoMap.get(record.getCaseNumber()).getCaseInfoRecords().get(0);
                    response.setCurrentCollectorRealName(caseInfoRecord.getCurrentCollectorRealName());
                    response.setAssistCollectorRealName(caseInfoRecord.getAssistCollectorRealName());
                }
                response.setUid(caseInfoMap.get(record.getCaseNumber()).getUid());
                response.setCustomerName(caseInfoMap.get(record.getCaseNumber()).getCustomerName());
            }
            List<PlcCaseDaycall> plcCaseDaycalls = dayCallMap.get(record.getCaseNumber());
            if (CollectionUtils.isNotEmpty(plcCaseDaycalls)) {
                plcCaseDaycalls.forEach(daycall -> {
                    // callType2、6为呼入
                    if ((Objects.equals(2, record.getCallType()) || Objects.equals(6, record.getCallType())) &&
                            Objects.equals(daycall.getPhone(), record.getAni())) {
                        response.setCallTimes(daycall.getTodayDial());
                        response.setConnectTimes(daycall.getTodayAccepted());
                    }
                    // callType不为2、6则代表呼出,只需要号码判断
                    else if (Objects.equals(daycall.getPhone(), record.getDnis())) {
                        response.setCallTimes(daycall.getTodayDial());
                        response.setConnectTimes(daycall.getTodayAccepted());
                    }
                });
            }

            return response;
        }).collect(Collectors.toList());
        return new PageImpl<>(responseList, pageResult.getPageable(), pageResult.getTotalElements());
    }

    /**
     * 处理没有案例编号的未接来电。
     *
     * @param noAnswerCallId 未接来电的ID标识。                      该参数用于在系统中唯一标识一个未接来电记录。
     */
    public void dealRecallWithoutCaseNumber(String noAnswerCallId) {
        Optional<PlcCallNoAnswerRecord> optional = plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(noAnswerCallId);
        if (optional.isPresent()) {
            PlcCallNoAnswerRecord plcCallNoAnswerRecord = optional.get();
            plcCallNoAnswerRecord.setRecallStatus((byte) 1);
            plcCallNoAnswerRecord.setRecallTime(new Date());
            plcCallNoAnswerRecord.setUpdatedAt(new Date());
            plcCallNoAnswerRecordRepository.save(plcCallNoAnswerRecord);
        }
    }

    /**
     * 发送消息给指定的责任人。
     *
     * @param caseInfo      案例信息，包含案件的详细情况。
     * @param responsibleId 责任人的ID，标识消息应该发送给哪个责任人。
     * @param businessCode  the business code
     */
    public void sendMessage(CaseInfo caseInfo,Long responsibleId,String businessCode){
        List<CaseInfoRecord> caseInfoRecordList = caseInfo.getCaseInfoRecords();
        if(CollectionUtils.isEmpty(caseInfoRecordList)){
            return;
        }
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        for (CaseInfoRecord caseInfoRecord : caseInfoRecordList) {
            // 超级管理员用户不发消息
            Long adminId = 1L;
            if (adminId.equals(caseInfoRecord.getCurrentCollectorId())) {
                return;
            }
            MsgNotice msgNotice = new MsgNotice();
            msgNotice.setUid(caseInfo.getUid());
            msgNotice.setCaseNumber(caseInfo.getCaseNumber());
            msgNotice.setCustomerName(caseInfo.getCustomerName());
            msgNotice.setMsgName(NoticeMsgName.INBOUND);
            msgNotice.setMsgType(NoticeMsgType.INBOUND);
            Date now = new Date();
            msgNotice.setCreatedAt(now);

            String businessName="";
            if(StringUtils.isNotBlank(businessCode)){
                businessName=constantConfigRepository.findParamNameByParamCodeAndParentParamCode(businessCode);
            }
            String msgContent = "客户" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber()) +
                    "呼入进线时间为:"+DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2)+"请跟进！";
            if(StringUtils.isNotBlank(businessName)){
                msgContent = "客户" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber()) +
                        "呼入进线时间为:"+DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2)+",进线来源"+businessName+",请跟进！";
            }


            msgNotice.setMsgContent(msgContent);
            msgNotice.setNoticeType(MsgNoticeType.BUSINESS);

            msgNotice.setNoticeTime(now);
            //主催发送
            if(caseInfoRecord.getCurrentCollectorId()!=null){
                msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                msgNoticeList.add(msgNotice);
            }

            //协催发送
            Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
            if (assistCollectorId != null) {
                MsgNotice assistMsgNotice = new MsgNotice();
                BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                assistMsgNotice.setId(null);
                assistMsgNotice.setUserId(assistCollectorId);
                msgNoticeList.add(assistMsgNotice);
                //也给协催的主任发消息
                //给协催主任发送消息
                Long deptByUser = userRepository.findDeptByUser(assistCollectorId);
                if (Objects.nonNull(deptByUser)) {
                    //还有主任
                    List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, deptByUser);
                    if (org.apache.commons.collections.CollectionUtils.isNotEmpty(adminMsg)) {
                        msgNoticeList.addAll(adminMsg);
                    }
                }
            }
            //上级
            List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
            msgNoticeList.addAll(adminMsg);
            //应答人
            if (responsibleId != null) {
                MsgNotice assistMsgNotice = new MsgNotice();
                BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                assistMsgNotice.setId(null);
                assistMsgNotice.setUserId(responsibleId);
                msgNoticeList.add(assistMsgNotice);
            }
            msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
        }

    }

    /**
     * 进线消息
     *
     * @param inboundSendMsgReq the inbound send msg req
     * @param userModel         the user model
     */
    public void inboundSendMsg(InboundSendMsgReq inboundSendMsgReq, UserModel userModel){
        if(StringUtils.isBlank(inboundSendMsgReq.getCaseNumber())){
            return;
        }
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(inboundSendMsgReq.getCaseNumber());
        if(caseInfo==null){
            return;
        }
        sendMessage(caseInfo,null,inboundSendMsgReq.getBusinessCode());
    }


    /**
     * 获取进线消息
     *
     * @param userName the user name
     * @return string string
     */
    public String getScene(String userName){
        String businessCode=null;
        Map<String, Object> paramMap = new HashMap<>(1);
        paramMap.put("accountNo", userName);
        List<String> codeList = new ArrayList<>();
        String key = configs.getTiaojieKey();
        codeList.add(key);
        //特征平台查询标签
        Map<String, FetchFeatureResultResp> result = featureQueryApiService.fetchFeatureValues(FetchFeatureReq.builder()
                .bizSerial(IdUtil.fastSimpleUUID())
                .param(paramMap)
                .featureKeyList(codeList)
                .callerInfo(CallerInfoReq.builder().callerType(CallerTypeEnum.SYSTEM).callerStatus(CallerStatusEnum.NORMAL_RUN).build())
                .build());
        if (MapUtils.isEmpty(result)) {
            return businessCode;
        }
        FetchFeatureResultResp fakeRegisterTime = result.get(key);
        if (fakeRegisterTime.getResultCode() == 20000 && Objects.nonNull(fakeRegisterTime.getResult()) && StringUtils.isNotBlank(fakeRegisterTime.getResult().toString())) {
            businessCode = fakeRegisterTime.getResult().toString();
            ConstantConfig constantConfig = constantConfigRepository.findInfoByParamValueAndParentParamCode(businessCode);
            if(constantConfig==null){
                return businessCode;
            }
            return constantConfig.getParamCode();
        }

        return businessCode;
    }


    /**
     * Deal no answer hecc callback.
     *
     * @param request the request
     */
    public void dealNoAnswerHeccCallback(HeccCallNoAnswerRequest request) {
        // 如果传了caseNumber,需要根据uid和手机号查出联系人信息,将request参数补全
        String uid = null;
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(request.getCaseNumber());
            if(caseInfo!=null){
                uid=caseInfo.getUid();
            }
            if("0".equals(request.getContId())){
                request.setContId(null);
            }
            if (Objects.nonNull(caseInfo)&&StringUtils.isBlank(request.getContId())) {
                List<PersonalContact> contactList = personalContactRepository.findByCaseNumber(caseInfo.getCaseNumber());
                // 筛选出手机号一致的联系人
                PersonalContact personalContact = contactList.stream().filter(contact -> Objects.equals(contact.getContValue(), request.getAni())).findFirst().orElse(null);
                if (Objects.nonNull(personalContact)) {
                    request.setContId(personalContact.getId().toString());
                }
            }
        }

        // 记录电话流水
        AddCallRecordRequest addCallRecordRequest = new AddCallRecordRequest();
        addCallRecordRequest.setCallType("2");
        addCallRecordRequest.setCaseNumber(request.getCaseNumber());
        // hecc:connId=calluuid
        addCallRecordRequest.setCallUUID(request.getConnId());
        addCallRecordRequest.setCallDialTime(request.getCallDialTime());
        addCallRecordRequest.setConnId(request.getConnId());
        addCallRecordRequest.setContId(StringUtils.isBlank(request.getContId()) ? 0 : Long.parseLong(request.getContId()));
        addCallRecordRequest.setContPhone(request.getAni());
        addCallRecordRequest.setAni(request.getAni());
        addCallRecordRequest.setDnis(request.getDnis());
        addCallRecordRequest.setTelService(CallServiceType.HECC.getCode());
        addCallRecordRequest.setCallId(request.getBusinessCallIdFs());
        //根据connId生成lock
        String lockKey = DistributedLockConstant.NO_ANSWER_RECORD_CONNID_LOCK + request.getConnId();
        try{
            //加锁
            distributedLock.lock(lockKey);
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findPlcCallRecordByConnId(request.getConnId());
            //如果不存在则写入
            if(plcCallRecord==null){
                callRecordService.saveCallRecordByNoAnswer(addCallRecordRequest, null);
            }else {
                log.info("幂等拦截,inbound未接听connId={}重复请求", request.getConnId());
                return;
            }
        }finally {
            distributedLock.unlock(lockKey);
        }


        if(StringUtils.isNotBlank(request.getBusinessCode())){
            PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
            plcCallRecordExt.setCallId(addCallRecordRequest.getCallId());
            plcCallRecordExt.setBusinessCode(request.getBusinessCode());
            plcCallRecordExt.setUpdatedAt(new Date());
            plcCallRecordExt.setCreatedAt(new Date());
            plcCallRecordExt.setLostCall("0");
            plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
        }

        // 幂等判断
        Optional<PlcCallNoAnswerRecord> optional = plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(addCallRecordRequest.getCallId());
        if (optional.isPresent()) {
            log.info("幂等拦截,inbound未接听callId={}重复请求", addCallRecordRequest.getCallId());
            return;
        }
        // 记录电话未接听明细表
        CaseInfo caseInfo = this.saveNoAnswerHeccRecord(request, addCallRecordRequest.getCallId());

        // 案件存在的情况下,记录催记
        if (Objects.nonNull(caseInfo)) {
            CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
            caseFollowupRecord.setCallId(addCallRecordRequest.getCallId());
            caseFollowupRecord.setCaseNumber(caseInfo.getCaseNumber());
            caseFollowupRecord.setTargetPhone(addCallRecordRequest.getAni());
            caseFollowupRecord.setPhoneCode("HRWJT");
            caseFollowupRecord.setFollowAmount(0);
            caseFollowupRecord.setCheckTime(null);
            caseFollowupRecord.setCheckAt(null);
            caseFollowupRecord.setFollowContent("呼入未接听");
            caseFollowupRecord.setOperatorId(0L);
            caseFollowupRecord.setOperatorRealName("system");
            Date now = new Date();
            caseFollowupRecord.setCreatedAt(now);
            caseFollowupRecord.setOperatorTime(now);
            caseFollowupRecord.setUpdatedAt(now);
            caseFollowupRecord.setCallType(1);
            caseFollowupRecordRepository.save(caseFollowupRecord);

            // 更新plc_case_info_record表最后呼入时间
            caseInfoRecordRepository.updateLastInboundTime(now, caseInfo.getCaseNumber());

            // 发送消息提醒
            this.sendMessage(caseInfo,request.getResponsibleId(),request.getBusinessCode() );
        }
        log.info("手机号:{}的电话呼入未接听,回调处理成功,connId={}", request.getAni(), request.getConnId());
    }


    /**
     * Save no answer hecc record case info.
     *
     * @param request the request
     * @param callId  the call id
     * @return the case info
     */
    public CaseInfo saveNoAnswerHeccRecord(HeccCallNoAnswerRequest request, String callId) {
        CaseInfo result = null;
        // 记录呼入未接听明细表
        PlcCallNoAnswerRecord plcCallNoAnswerRecord = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord.setCallId(callId);
        plcCallNoAnswerRecord.setCaseNumber(request.getCaseNumber());
        plcCallNoAnswerRecord.setCallType(2);

        // 查询uid
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(request.getCaseNumber());
            if (Objects.nonNull(caseInfo)) {
                plcCallNoAnswerRecord.setUid(caseInfo.getUid());
            }
            result = caseInfo;
        }
        plcCallNoAnswerRecord.setAni(request.getAni());
        plcCallNoAnswerRecord.setDnis(request.getDnis());
        plcCallNoAnswerRecord.setConnId(request.getConnId());

        // 查询联系人
        if (StringUtils.isNotBlank(request.getContId())) {
            PersonalContact personalContact = personalContactRepository.findById(Long.parseLong(request.getContId())).orElse(null);
            if (Objects.nonNull(personalContact)) {
                plcCallNoAnswerRecord.setContactId(personalContact.getId());
                plcCallNoAnswerRecord.setContactName(personalContact.getContName());
            }
        }
        plcCallNoAnswerRecord.setRecallStatus((byte) 0);
        Date now = new Date();
        plcCallNoAnswerRecord.setCallTime(now);
        plcCallNoAnswerRecord.setCreatedAt(now);
        plcCallNoAnswerRecord.setUpdatedAt(now);
        plcCallNoAnswerRecord.setBusinessCode(request.getBusinessCode());
        plcCallNoAnswerRecord.setAgentId(request.getAgentId());
        //根据坐席查对应的userId
        if(StringUtils.isNotBlank(request.getAgentId())){
            PlcHeccAccountLog user = plcHeccAccountLogRepository.findByAgentExt(request.getAgentId());
            if(user!=null){
                plcCallNoAnswerRecord.setResponsibleId(user.getUserId());
                request.setResponsibleId(user.getUserId());
            }
        }
        plcCallNoAnswerRecordRepository.save(plcCallNoAnswerRecord);
        return result;
    }

}
