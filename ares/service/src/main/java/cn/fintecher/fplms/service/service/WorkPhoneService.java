package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectioncore.common.req.MsgInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.contactinfrastructure.common.resp.WorkPhoneDeviceInfo;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.WpTestScene;
import cn.fintecher.fplms.common.enums.WpTestType;
import cn.fintecher.fplms.common.enums.WpTspType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.entity.domain.PlcWorkPhoneSuspendRecord;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.feign.WorkPhoneFeignClient;
import cn.fintecher.fplms.service.model.request.SendWorkPhoneMsgRequest;
import cn.fintecher.fplms.service.model.request.SimSendMsgReq;
import cn.fintecher.fplms.service.model.request.TmpltSendMsgReq;
import cn.fintecher.fplms.service.model.response.ChangeWorkPhoneSimSlotResp;
import cn.fintecher.fplms.service.model.response.TmpltReceiveListResponse;
import cn.fintecher.fplms.service.model.response.TmpltSendListResponse;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcWorkPhoneSuspendRecordRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 工作手机服务类
 */
@Service
@Slf4j
public class WorkPhoneService {

    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;
    @Autowired
    private WorkPhoneFeignClient workPhoneFeignClient;

    @Autowired
    private PlcWorkPhoneSuspendRecordRepository plcWorkPhoneSuspendRecordRepository;

    @Autowired
    private SystemParamRepository systemParamRepository;
    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;
    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    /**
     * 切换工作手机 SIM 卡槽。
     *
     * <p>该方法用于坐席在工作手机的双卡槽之间进行切换，切换前会校验目标卡槽的合法性和可用性。
     *
     * @param userModel 当前用户信息
     * @param targetSimSlot 目标卡槽编号（1 或 2）
     * @return 切换结果，包含新卡槽号、手机号和更新时间
     * @throws CjjClientException 1000201 - 目标卡槽不合法（非 1 或 2）
     * @throws CjjClientException 1000205 - 工作手机已解绑
     * @throws CjjClientException 1000204 - 已是当前卡槽，无需更换
     * @throws CjjClientException 1000203 - 目标卡槽未绑定手机号
     */
    public ChangeWorkPhoneSimSlotResp changeSimSlot(UserModel userModel, Integer targetSimSlot) {
        if (targetSimSlot == null || (targetSimSlot != 1 && targetSimSlot != 2)) {
            throw new CjjClientException(1000201, "目标卡槽不合法");
        }
        MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if (mobileAccount == null) {
            throw new CjjClientException(1000205,"您的工作手机已经解绑，请联系管理员！");
        }
        int currentSimSlot = WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
        if (targetSimSlot == currentSimSlot) {
            throw new CjjClientException(1000204,"已是当前卡槽，无需更换");
        }
        String targetSimPhone = WorkPhoneUtils.getSimPhoneBySlot(mobileAccount, targetSimSlot);
        if (StringUtils.isBlank(targetSimPhone)) {
            throw new CjjClientException(1000203,"另一卡槽未绑定手机号，不支持更换！");
        }
        mobileAccount.setCurrentSimSlot(targetSimSlot);
        mobileAccountRepository.save(mobileAccount);
        return new ChangeWorkPhoneSimSlotResp(targetSimSlot, mobileAccount.getMobileNumber(), mobileAccount.getMobileNumber2(), mobileAccount.getUpdatedAt());
    }

    /**
     * 指定卡槽发送消息或拨打电话。
     *
     * <p>该方法用于坐席通过指定的 SIM 卡槽发送短信或拨打电话，主要用于封卡测试场景。
     * 在发送前会执行策略校验，确保操作符合业务规则（如频次限制）。
     *
     * @param simSendMsgReq 消息发送请求对象，包含操作类型（CALL/SMS）、目标卡槽、联系方式等
     * @param userModel 当前操作的用户模型，用于获取工作手机信息和身份校验
     * @throws CjjClientException 1000201 - 目标卡槽不合法或未配置执行流程Key
     * @throws CjjClientException 1000202 - 策略校验未通过或异常
     * @throws CjjClientException 1000203 - 当前卡槽未绑定手机号
     * @throws CjjClientException 1000205 - 工作手机已解绑
     */
    public void simSendMsg(SimSendMsgReq simSendMsgReq, UserModel userModel){
        //读取坐席的工作手机信息
        MobileAccount mobileAccount =mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if(mobileAccount == null){
            log.error("用户{}没有工作手机信息",userModel.getUserName());
            throw new CjjClientException(1000205,"您的工作手机已经解绑，请联系管理员！");
        }
        int currentSimSlot = WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
        Integer reqSimSlot = simSendMsgReq.getSimSlot();
        int targetSimSlot = (reqSimSlot == null) ? currentSimSlot : reqSimSlot;
        if (targetSimSlot != 1 && targetSimSlot != 2) {
            throw new CjjClientException(1000201,"目标卡槽不合法");
        }
        String currentSimPhone = WorkPhoneUtils.getSimPhoneBySlot(mobileAccount, targetSimSlot);
        if (StringUtils.isBlank(currentSimPhone)) {
            throw new CjjClientException(1000203,"您当前卡槽中未绑定手机号！");
        }
        //构建工作手机挂起记录
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = bulidPlcWorkPhoneSuspendRecord(userModel,mobileAccount);
        plcWorkPhoneSuspendRecord.setAni(currentSimPhone);
        plcWorkPhoneSuspendRecord.setTestScene(WpTestScene.SIM.name());
        plcWorkPhoneSuspendRecord.setTestType(simSendMsgReq.getOptType());

        String uid = "workphonetester";
        //调策略
        Map<String, Object> facts=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("uid",uid);
        facts.put("time",DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("cuiShouOperator",userModel.getUserName());
        facts.put("mob", mobileAccount.getMobileAccount());
        facts.put("phone", currentSimPhone);
        facts.put("test_type", WpTestScene.SIM.name());
        facts.put("test_content", simSendMsgReq.getOptType());
        facts.put("sms_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.SMS.name()));
        facts.put("call_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.CALL.name()));
        facts.put("channel", "AO_CHUANG");
        String dnis = "";
        String smsMsg="";
        if(simSendMsgReq.getOptType().equals(WpTestType.CALL.name())){
            dnis= simSendMsgReq.getPhone();
            facts.put("dnis", dnis);
        }else if(simSendMsgReq.getOptType().equals(WpTestType.SMS.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSimSmsTestNo");
            smsMsg = systemParamRepository.findParamValueByParamCode("wpSimSmsTestContent");
            facts.put("sms_msg", smsMsg);
        }else{
            return;
        }


        request.setFacts(facts);
        String bizKey=configs.getWorkPhoneSuspendKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= UUID.randomUUID().toString();
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uid);
        RunBizFlowResp runBizFlowResp=null;
        try {
            log.info("工作手机封卡策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("工作手机封卡策略返回result:{}",runBizFlowResp);
            if("N".equals(runBizFlowResp.getFacts().get("is_allow").toString())){
                throw new CjjClientException(1000202,runBizFlowResp.getFacts().get("refuse_msg").toString());
            }
        } catch (CjjClientException e) {
            log.error("error", e);
            throw e;
        }catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"工作手机封卡策略异常");
        }
        if(simSendMsgReq.getOptType().equals(WpTestType.CALL.name())){
            //拨打电话
            WorkPhoneFeignClientRequest workPhoneCall = new WorkPhoneFeignClientRequest();
            workPhoneCall.setPhone(dnis);
            workPhoneCall.setCallId(uuid);
            workPhoneCall.setUid(uid);
            workPhoneCall.setDeviceId(mobileAccount.getDeviceId());
            workPhoneCall.setChannel(CallServiceType.AOCHUANG.getCode());
            workPhoneCall.setSimSlot(targetSimSlot);
            workPhoneFeignClient.call(workPhoneCall);
        }

        if(simSendMsgReq.getOptType().equals(WpTestType.SMS.name())){
            //发送短信
            SendWorkPhoneMsgRequest simSendMsgRequest=new SendWorkPhoneMsgRequest();
            List<String> phones = new ArrayList<>();
            phones.add(dnis);
            simSendMsgRequest.setPhones(phones);
            simSendMsgRequest.setUid(uid);
            simSendMsgRequest.setMsgId(uuid);
            simSendMsgRequest.setDeviceId(mobileAccount.getDeviceId());
            simSendMsgRequest.setSimSlot(targetSimSlot);
            simSendMsgRequest.setMsgContent(smsMsg);
            collectionCoreFeignClient.sendWorkPhoneMsg(simSendMsgRequest);
        }
        //落表
        plcWorkPhoneSuspendRecord.setDnis(dnis);
        plcWorkPhoneSuspendRecord.setContent(smsMsg);
        plcWorkPhoneSuspendRecord.setSupplier("AO_CHUANG");
        plcWorkPhoneSuspendRecordRepository.save(plcWorkPhoneSuspendRecord);

    }


    /**
     * 根据用户模型和移动账户信息构建PLC工作电话暂停使用记录。
     * <p>
     * 本方法通过聚合用户模型和移动账户的信息，创建一个PLC工作电话暂停使用记录的对象。
     * 这对于跟踪和管理用户的电话服务状态，特别是在暂停服务期间，是非常有用的。
     *
     * @param userModel 用户模型对象，包含有关用户的基本信息。
     * @param mobileAccount 移动账户对象，包含用户的电话账户详细信息。
     * @return 返回构建的PLC工作电话暂停使用记录对象。
     */
    public PlcWorkPhoneSuspendRecord bulidPlcWorkPhoneSuspendRecord(UserModel userModel,MobileAccount mobileAccount){
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = new PlcWorkPhoneSuspendRecord();
        plcWorkPhoneSuspendRecord.setOperatorId(userModel.getUserId());
        plcWorkPhoneSuspendRecord.setAni(WorkPhoneUtils.getCurrentSimPhone(mobileAccount));
        plcWorkPhoneSuspendRecord.setSendTime(DateUtil.offsetSecond(new Date(),-10).toJdkDate());
        plcWorkPhoneSuspendRecord.setDeviceId(mobileAccount.getDeviceId());
        plcWorkPhoneSuspendRecord.setMobileAccount(mobileAccount.getMobileAccount());
        return plcWorkPhoneSuspendRecord;
    }


    /**
     * 封卡模板消息的方法。
     *
     * 该方法用于根据提供的模板消息请求和用户模型信息，发送模板消息。
     * 具体实现逻辑包括但不限于：验证用户信息的合法性，组装消息模板，调用消息发送接口等。
     *
     * @param tmpltSendMsgReq 模板消息请求对象，包含发送模板消息所需的具体信息。
     * @param userModel 用户模型对象，提供接收消息的用户相关信息。
     */
    public void tmpltSendMsg(TmpltSendMsgReq tmpltSendMsgReq, UserModel userModel){
        //读取坐席的工作手机信息
        MobileAccount mobileAccount =mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if(mobileAccount == null){
            log.error("用户{}没有工作手机信息",userModel.getUserName());
            throw new CjjClientException(1000205,"您的工作手机已经解绑，请联系管理员！");
        }
        int currentSimSlot = WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
        Integer reqSimSlot = tmpltSendMsgReq.getSimSlot();
        int targetSimSlot = (reqSimSlot == null) ? currentSimSlot : reqSimSlot;
        if (targetSimSlot != 1 && targetSimSlot != 2) {
            throw new CjjClientException(1000201,"目标卡槽不合法");
        }
        String currentSimPhone = WorkPhoneUtils.getSimPhoneBySlot(mobileAccount, targetSimSlot);
        if (StringUtils.isBlank(currentSimPhone)) {
            throw new CjjClientException(1000203,"您当前卡槽中未绑定手机号！");
        }
        //构建工作手机挂起记录
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = bulidPlcWorkPhoneSuspendRecord(userModel,mobileAccount);
        plcWorkPhoneSuspendRecord.setAni(currentSimPhone);
        plcWorkPhoneSuspendRecord.setTestScene(WpTestScene.TMPLT.name());
        plcWorkPhoneSuspendRecord.setTestType(WpTestType.SMS.name());
        plcWorkPhoneSuspendRecord.setTspType(tmpltSendMsgReq.getTspType());
        plcWorkPhoneSuspendRecord.setSmsScene(tmpltSendMsgReq.getScene());

        String uid = "workphonetester";
        //调策略
        Map<String, Object> facts=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("uid",uid);
        facts.put("time",DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("cuiShouOperator",userModel.getUserName());
        facts.put("mob", mobileAccount.getMobileAccount());
        facts.put("phone", currentSimPhone);
        facts.put("test_type", WpTestScene.TMPLT.name());
        facts.put("test_content", WpTestType.SMS.name());
        facts.put("provider", tmpltSendMsgReq.getTspType());
        facts.put("sms_scene", tmpltSendMsgReq.getScene());
        facts.put("sms_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.TMPLT.name(), WpTestType.SMS.name()));
        facts.put("call_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.CALL.name()));
        facts.put("channel", "AO_CHUANG");


        String dnis = "";
        String smsMsg=tmpltSendMsgReq.getContent();
        facts.put("sms_msg",smsMsg);

        if(tmpltSendMsgReq.getTspType().equals(WpTspType.CMCC.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplMobile");
        }else if(tmpltSendMsgReq.getTspType().equals(WpTspType.CT.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplTelecom");
        }else if(tmpltSendMsgReq.getTspType().equals(WpTspType.CU.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplUnicom");
        }else{
            return;
        }


        request.setFacts(facts);
        String bizKey=configs.getWorkPhoneSuspendKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= UUID.randomUUID().toString();
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uid);
        RunBizFlowResp runBizFlowResp=null;
        try {
            log.info("工作手机封卡策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("工作手机封卡策略返回result:{}",runBizFlowResp);
            if("N".equals(runBizFlowResp.getFacts().get("is_allow").toString())){
                throw new CjjClientException(1000202,runBizFlowResp.getFacts().get("refuse_msg").toString());
            }
        } catch (CjjClientException e) {
            log.error("error", e);
            throw e;
        }catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"工作手机封卡策略异常");
        }

        //发送短信
        SendWorkPhoneMsgRequest simSendMsgRequest=new SendWorkPhoneMsgRequest();
        List<String> phones = new ArrayList<>();
        phones.add(dnis);
        simSendMsgRequest.setPhones(phones);
        simSendMsgRequest.setUid(uid);
        simSendMsgRequest.setMsgId(uuid);
        simSendMsgRequest.setDeviceId(mobileAccount.getDeviceId());
        simSendMsgRequest.setSimSlot(targetSimSlot);
        simSendMsgRequest.setMsgContent(smsMsg);
        collectionCoreFeignClient.sendWorkPhoneMsg(simSendMsgRequest);

        //落表
        plcWorkPhoneSuspendRecord.setDnis(dnis);
        plcWorkPhoneSuspendRecord.setContent(smsMsg);
        plcWorkPhoneSuspendRecord.setSupplier("AO_CHUANG");
        plcWorkPhoneSuspendRecordRepository.save(plcWorkPhoneSuspendRecord);

    }

    /**
     * 根据用户模型获取模板发送列表。
     *
     * 该方法通过接收一个用户模型对象，来查询并返回特定用户的模板发送列表。用户模型包含了用于查询的必要信息。
     * 主要用于在系统中检索用户特定模板的发送历史或记录，以便用户可以查看或管理他们的模板发送情况。
     *
     * @param userModel 用户模型对象，包含用于查询的用户特定信息。
     * @return 返回一个模板发送列表响应对象的列表，每个对象代表了一次模板的发送记录。
     */
    public List<TmpltSendListResponse> tmpltSendList(UserModel userModel){
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(userModel.getUserId(),"AO_CHUANG");
        List<TmpltSendListResponse> responseList = new ArrayList<>();

        if(list != null && list.size() > 0){
            for(PlcWorkPhoneSuspendRecord record : list){
                TmpltSendListResponse response = new TmpltSendListResponse();
                response.setAni(PrivacyUtil.encryptMobile(record.getAni()));
                response.setContent(record.getContent());
                response.setCreatedAt(record.getSendTime());
                response.setDnis(PrivacyUtil.encryptMobile(record.getDnis()));
                response.setTspType(WpTspType.valueOf(record.getTspType()).getValue());
                responseList.add(response);
            }
        }
        return responseList;
    }

    /**
     * 查询模板接收列表
     *
     * @param userModel 用户信息模型，用于指定查询的用户
     * @return 返回模板接收列表的响应数据
     */
    public List<TmpltReceiveListResponse> tmpltReceiveList(UserModel userModel){
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(userModel.getUserId(),"AO_CHUANG");
        List<TmpltReceiveListResponse> tmpltReceiveListResponses = new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return tmpltReceiveListResponses;
        }
        List<String> anis = list.stream().map(PlcWorkPhoneSuspendRecord::getAni).collect(Collectors.toList());
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toList());
        MsgInfoReq msgInfoReq = new MsgInfoReq();
        msgInfoReq.setDnis(dniss);
        msgInfoReq.setAnis(anis);
        ResultDto<List<PcPhoneMsgResp>> resultDto = workPhoneFeignClient.getPhoneMsgList(msgInfoReq);
        if(resultDto.getCode() != 200||CollectionUtils.isEmpty(resultDto.getData())){
            return tmpltReceiveListResponses;
        }
        resultDto.getData().stream().forEach(pcPhoneMsgResp -> {
            TmpltReceiveListResponse tmpltReceiveListResponse = new TmpltReceiveListResponse();
            tmpltReceiveListResponse.setReceiveDate(DateUtil.date(pcPhoneMsgResp.getSendOrReceiveDate()).toJdkDate());
            tmpltReceiveListResponse.setAni(PrivacyUtil.encryptMobile(pcPhoneMsgResp.getPhone()));
            tmpltReceiveListResponse.setContent(pcPhoneMsgResp.getMsgContent());
            tmpltReceiveListResponse.setDnis(PrivacyUtil.encryptMobile(pcPhoneMsgResp.getDevicePhone()));
            tmpltReceiveListResponses.add(tmpltReceiveListResponse);
        });

        return tmpltReceiveListResponses;
    }



    /**
     * 检查用户是否被暂停服务。
     *
     * 此方法通过分析用户模型来确定用户当前的状态是否为暂停服务。
     * 它主要适用于需要对用户权限进行动态管理的场景，例如，在用户违反服务条款时，
     * 可以通过将用户状态设置为暂停服务来限制其账户的功能。
     *
     * @param userModel 用户信息的模型对象，包含用户的狀態等信息。
     * @return 返回一个包含两个键值对的Map，其中"result"键表示检查结果（true表示用户被暂停服务，false表示用户未被暂停服务），
     *         "message"键提供关于检查结果的额外信息（例如，为什么用户被暂停服务）。
     */
    public Map<String,Object> isSuspend(UserModel userModel){
        Map<String,Object> map = new HashMap<>();
        map.put("isSuspend","0");
        map.put("cloudIsSuspend","0");
        //读取坐席的工作手机信息
        MobileAccount mobileAccount =mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if(mobileAccount != null){
            String currentSimPhone = WorkPhoneUtils.getCurrentSimPhone(mobileAccount);
            if (StringUtils.isNotBlank(currentSimPhone)) {
                String smsStatus = collectionFeignClient.getWorkPhoneSmsSuspendStatus(currentSimPhone).getResult().get("simStatus");
                String callStatus = collectionFeignClient.getWorkPhoneCallSuspendStatus(currentSimPhone).getResult().get("simStatus");
                List<String> listMsg = new ArrayList<>();
                if(smsStatus.equals("1")||callStatus.equals("1")){
                    map.put("isSuspend","1");
                    if(smsStatus.equals("1")){
                        listMsg.add("短信");
                    }
                    if(callStatus.equals("1")){
                        listMsg.add("话务");
                    }
                }
                map.put("msg",listMsg);
            }
        }
        //查询云手机的封卡状态
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(userModel.getUserName(), DeleteStatus.NO.getCode());
        if (userAccount != null) {
            //获取云手机的手机号
            cn.caijiajia.contactinfrastructure.common.resp.ResultDto<WorkPhoneDeviceInfo> workPhoneDeviceInfoResultDto = cloudWorkPhoneFeignClient.getDeviceInfo(userAccount.getMobileAccount());
            if(Objects.nonNull(workPhoneDeviceInfoResultDto.getData()) && StringUtils.isNoneBlank(workPhoneDeviceInfoResultDto.getData().getPhone())){
                // 获取设备手机号
                String phone = workPhoneDeviceInfoResultDto.getData().getPhone();
                String smsStatus = collectionFeignClient.getCloudMobileSmsSuspendStatus(phone).getResult().get("simStatus");
                String callStatus = collectionFeignClient.getCloudMobileCallSuspendStatus(phone).getResult().get("simStatus");
                List<String> listMsg = new ArrayList<>();
                if(smsStatus.equals("1")||callStatus.equals("1")){
                    map.put("cloudIsSuspend","1");
                    if(smsStatus.equals("1")){
                        listMsg.add("短信");
                    }
                    if(callStatus.equals("1")){
                        listMsg.add("话务");
                    }
                }
                map.put("cloudMsg",listMsg);
            }
        }
        return map;
    }



}
