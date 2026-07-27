package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.system.MsgMarkReq;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.common.bo.MsgNoticePushBo;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.QMsgNotice;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.request.MsgMatchNoticeRequest;
import cn.fintecher.fplms.service.model.request.MsgNoticeRequest;
import cn.fintecher.fplms.service.model.request.SendMsgRequest;
import cn.fintecher.fplms.service.model.response.MsgNoticeResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MsgNoticePushRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.enums.MessageSendTypeEnum;
import cn.fintecher.fplms.service.service.notice.MessagePushService;
import cn.fintecher.fplms.service.utils.UserUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class MsgNoticeService {
    private static final Logger logger = LoggerFactory.getLogger(MsgNoticeService.class);

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private MessagePushService messagePushService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRecordRepository  caseInfoRecordRepository;
    @Autowired
    private UserRepository userRepository;
    @Resource
    private Configs configs;

    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private MsgNoticePushRepository msgNoticePushRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 保存msgNotice
     * @param msgNotice msgNotice
     */
    public void saveRepository(MsgNotice msgNotice){
        msgNoticeRepository.save(msgNotice);
    }

    /**
     * 保存msgNotice
     * @param msgNotice msgNotice
     */
    public void saveMsgNotice(MsgNotice msgNotice){
        // 部分虚拟经办不发消息
        Set<Long> virtualAgency = configs.getVirtualAgency();
        if (CollectionUtils.isNotEmpty(virtualAgency) &&
                virtualAgency.contains(msgNotice.getUserId())) {
            logger.info("is virtual agency,userId:{},msgContent:{}", msgNotice.getUserId(), JSONObject.toJSON(msgNotice));
            return;
        }
        Date date = new Date();
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
        msgNotice.setCreatedAt(date);
        msgNotice.setUpdatedAt(date);
        msgNotice.setIsDelete(0);
        msgNoticeRepository.save(msgNotice);
        //图标上的动态数字实时展示
        MsgNoticeType noticeType = msgNotice.getNoticeType();
        if("TASK".equals(noticeType.name())){
            this.sendMessageToWeb(msgNotice.getUserId(),MessageType.TASK_NOTICE,MsgNoticeType.TASK);
        }else{
            this.sendMessageToWeb(msgNotice.getUserId(),MessageType.BUSINESS_NOTICE,MsgNoticeType.BUSINESS);
        }
        //业务通知浮窗展示
        sendWebsocketMsgType(msgNotice);
    }

    /**
     * 获取所有通知
     * @param noticeType 通知类型
     * @param noticeMsgType 通知消息类型
     * @param msgStatus 通知状态
     * @param pageable 分页信息
     * @param userModel 用户信息
     * @return Page<MsgNoticeResponse>
     */
    public Page<MsgNoticeResponse> getAllNotice(MsgNoticeType noticeType, NoticeMsgType noticeMsgType, NoticeMsgStatus msgStatus, Pageable pageable, UserModel userModel) {
        Page<MsgNotice> msgNoticePage = msgNoticeRepository.queryAllNotice(userModel.getUserId(), noticeType.name(),
                noticeMsgType.name(), msgStatus.name(), pageable);
        Type type = new TypeToken<List<MsgNoticeResponse>>() {
        }.getType();
        List<MsgNoticeResponse> msgNoticeResponseList = modelMapper.map(msgNoticePage.getContent(), type);
        return new PageImpl<>(msgNoticeResponseList, msgNoticePage.getPageable(), msgNoticePage.getTotalElements());
    }

    /**
     * 根据id获取通知
     * @param id id
     * @return MsgNoticeResponse
     */
    public MsgNoticeResponse getNoticeById(Long id){
        MsgNoticeResponse taskNoticeResponse = new MsgNoticeResponse();
        Optional<MsgNotice> byId = msgNoticeRepository.findById(id);
        if(byId.isPresent()){
            MsgNotice msgNotice = byId.get();
            BeanUtils.copyProperties(msgNotice,taskNoticeResponse);
            //标记消息为已读
            msgNotice.setMsgStatus(NoticeMsgStatus.READ);
            msgNoticeRepository.save(msgNotice);
            if("TASK".equals(msgNotice.getNoticeType().name())){
                this.sendMessageToWeb(msgNotice.getUserId(),MessageType.TASK_NOTICE,MsgNoticeType.TASK);
            }else{
                this.sendMessageToWeb(msgNotice.getUserId(),MessageType.BUSINESS_NOTICE,MsgNoticeType.BUSINESS);
            }
        }
        return taskNoticeResponse;
    }

    /**
     * 更新通知状态
     *
     * @param msgNoticeRequest msgNoticeRequest
     * @param userModel        用户信息
     */
    public void updateNoticeStatusById(MsgNoticeRequest msgNoticeRequest,
                                       UserModel userModel) {
        // 标记
        MsgMarkReq req = new MsgMarkReq();
        req.setMarkAll(CommonFlag.NO.name());
        req.setIdList(msgNoticeRequest.getIds());
        req.setTargetNoticeMsgStatus(msgNoticeRequest.getMsgStatus());
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        systemBasisFeignClient.msgMark(req);
        // 通知
        this.sendMessageToWeb(msgNoticeRequest.getMessageType(), userModel);
    }

    /**
     * 一键已读、删除消息
     *
     * @param msgMatchNoticeRequest 请求
     * @param userModel             用户信息
     */
    public void markAllMsg(MsgMatchNoticeRequest msgMatchNoticeRequest,
                           UserModel userModel) {
        // 标记
        MsgMarkReq req = new MsgMarkReq();
        req.setMarkAll(CommonFlag.YES.name());
        req.setTargetNoticeMsgStatus(msgMatchNoticeRequest.getMsgStatus());
        req.setNoticeType(msgMatchNoticeRequest.getNoticeType());
        req.setMsgStatus(msgMatchNoticeRequest.getNoticeStatus());
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        systemBasisFeignClient.msgMark(req);
        // 通知
        this.sendMessageToWeb(msgMatchNoticeRequest.getMessageType(), userModel);
    }

    /**
     * 通知
     *
     * @param messageType 消息类型
     * @param userModel   用户
     */
    private void sendMessageToWeb(String messageType, UserModel userModel) {
        // 通知
        if (MessageType.TASK_NOTICE.name().equals(messageType)) {
            this.sendMessageToWeb(userModel.getUserId(), MessageType.TASK_NOTICE, MsgNoticeType.TASK);
        }
        this.sendMessageToWeb(userModel.getUserId(), MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);
    }

    /**
     * 发送消息到web端
     * @param userId 用户id
     * @param messageType 消息类型
     * @param msgNoticeType 通知类型
     */
    public void sendMessageToWeb(Long userId,MessageType messageType,MsgNoticeType msgNoticeType){
        CompletableFuture.runAsync(()->{
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QMsgNotice.msgNotice.isDelete.eq(0))
                    .and(QMsgNotice.msgNotice.msgStatus.eq(NoticeMsgStatus.UNREAD))
                    .and(QMsgNotice.msgNotice.userId.eq(userId))
                    .and(QMsgNotice.msgNotice.noticeType.eq(msgNoticeType));
            long count = msgNoticeRepository.count(booleanBuilder);
            WebSocketMessage<Long> webSocketMessage = new WebSocketMessage<>();
            webSocketMessage.setData(count);
            webSocketMessage.setMessageType(messageType);
            logger.info("给用户[{}],开始推送未读的消息,消息类型[{}],消息条数[{}]", userId, msgNoticeType, count);
            webSocketMessage.setMessageSendType(MessageSendTypeEnum.REAL_TIME.getCode());
            messagePushService.pushMsg(userId, webSocketMessage);
        });
    }

    /**
     * 发送消息到web端
     * @param userId 用户id
     */
    public void sendMessageToWeb1(Long userId){
        CompletableFuture.runAsync(()->{
            Date date = new Date();
            List<Object[]> objList = msgNoticePushRepository.getMaxMsgIdByUserIdList(date,userId);
            sendMsgHistory(objList,date);
        });
    }

    /**
     * 发送消息记录
     * @param objList objList
     * @param date 日期
     */
    public void sendMsgHistory(List<Object[]> objList,Date date){
        if(CollectionUtils.isEmpty(objList)){
            return;
        }
        List<MsgNoticePushBo> pushBoList = new ArrayList<>();
        objList.stream().forEach(pushBo->{
            MsgNoticePushBo noticePushBo = new MsgNoticePushBo();
            noticePushBo.setUserId(Long.valueOf(pushBo[0].toString()));
            noticePushBo.setCaseNumber(pushBo[1].toString());
            noticePushBo.setMsgName(pushBo[2].toString());
            noticePushBo.setMid(Long.valueOf(pushBo[3].toString()));
            pushBoList.add(noticePushBo);
        });

        if(CollectionUtils.isEmpty(pushBoList)){
            return;
        }

        Map<Long,List<MsgNoticePushBo>> map = pushBoList.stream().collect(Collectors.groupingBy(MsgNoticePushBo::getUserId));

        List<Long> userIds = pushBoList.stream().map(MsgNoticePushBo::getUserId).distinct().collect(Collectors.toList());
        //限制条数
        int num=configs.getNoticePushLimitNum();
        userIds.parallelStream().forEach(userId -> {
            List<MsgNoticePushBo> msgNoticePushBoList = map.get(userId);
            //限制条数
            if(msgNoticePushBoList.size()>num){
                msgNoticePushBoList=msgNoticePushBoList.subList(0,num);
            }
            List<MsgNotice> list = msgNoticeRepository.findAllById(msgNoticePushBoList.stream().map(MsgNoticePushBo::getMid).collect(Collectors.toList()));
            //过滤未读状态 未删除的消息
            List<MsgNotice> unreadList = list.stream().filter(msgNotice -> (msgNotice.getMsgStatus() == NoticeMsgStatus.UNREAD && msgNotice.getIsDelete()==0 ))
                    .sorted(Comparator.comparing(MsgNotice::getNoticeTime).reversed()).collect(Collectors.toList());

            if(CollectionUtils.isNotEmpty(unreadList)){
                //发信息
                WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage();
                webSocketMessage.setData(unreadList);
                webSocketMessage.setMessageType(MessageType.BUSINESS_NOTICE);
                webSocketMessage.setMessageSendType(MessageSendTypeEnum.HISTORY.getCode());
                boolean bool = webSocketService.sendMessage(userId, webSocketMessage);
                if(bool){
                    //删除信息
                    deleteMsgNoticePush(msgNoticePushBoList,date);
                }
            }else{
                //删除信息
                deleteMsgNoticePush(msgNoticePushBoList,date);
            }
        });

    }

    public void deleteMsgNoticePush(List<MsgNoticePushBo> msgNoticePushBoList,Date date){
        msgNoticePushBoList.parallelStream().forEach(msgNoticePushBo -> {
            List<Long> ids = msgNoticePushRepository.getPushInfoByuserId(msgNoticePushBo.getUserId(),msgNoticePushBo.getCaseNumber(),msgNoticePushBo.getMsgName(),msgNoticePushBo.getMid(),date);
            if(CollectionUtils.isNotEmpty(ids)){
                msgNoticePushRepository.updatePushInfoById(ids);
            }
        });

    }


    /**
     *  案件流转消息
     * @param caseInfoRecord
     * @param flag    true 标识主催   false标识协催
     */
    public void sendMessageForCaseTurn(CaseInfoRecord caseInfoRecord,Boolean flag){
        if (caseInfoRecord.getCurrentCollectorId()!=null){
            MsgNotice msgNotice = new MsgNotice();
            String caseNumber = caseInfoRecord.getCaseInfo().getCaseNumber();
            String customerName = caseInfoRecord.getCaseInfo().getCustomerName();
            String uid = caseInfoRecord.getCaseInfo().getUid();
            msgNotice.setCaseNumber(caseNumber);
            msgNotice.setCustomerName(customerName);
            msgNotice.setMsgContent("客户"+"\""+customerName+"\""+String.format(Constant.MSG_FORMAT, caseNumber)
                    +"案件流转");
            msgNotice.setMsgName(NoticeMsgName.CASE_TURN);
            msgNotice.setMsgType(NoticeMsgType.CASE_TURN);
            msgNotice.setNoticeTime(null);
            msgNotice.setNoticeType(MsgNoticeType.TASK);
            msgNotice.setUid(uid);
            msgNotice.setUserId(flag ? caseInfoRecord.getCurrentCollectorId():caseInfoRecord.getAssistCollectorId());
            msgNotice.setNoticeTime(new Date());
            saveMsgNotice(msgNotice);
            logger.info("开始给用户推送案件流出类信息{}", msgNotice.getMsgContent());
        }
    }
    /**
     * 发送消息
     *
     * @param userId
     * @param message
     */
    public void sendMessage(Long userId, WebSocketMessage message) {
        message.setMessageSendType(MessageSendTypeEnum.REAL_TIME.getCode());
        messagePushService.pushMsg(userId,message);
    }

    /**
     * 发送Websocket消息
     *
     * @param msgNotice msgNotice
     */
    public void sendWebsocketMsg(MsgNotice msgNotice) {
        try {
            // 数字小红点消息
            this.sendMessageToWeb(msgNotice.getUserId(), MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);
            // 消息浮窗
            WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage<>();
            webSocketMessage.setMessageType(MessageType.BUSINESS_NOTICE);
            webSocketMessage.setData(Collections.singletonList(msgNotice));
            webSocketMessage.setMsgId(msgNotice.getId());
            this.sendMessage(msgNotice.getUserId(), webSocketMessage);
        } catch (Exception e) {
            logger.error("消息发送异常", e);
        }
    }

    public void sendWebsocketMsgType(MsgNotice msgNotice) {
        try {
            // 消息浮窗
            WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage<>();

            MsgNoticeType noticeType = msgNotice.getNoticeType();
            if ("TASK".equals(noticeType.name())) {
                webSocketMessage.setMessageType(MessageType.TASK_NOTICE);
            } else {
                webSocketMessage.setMessageType(MessageType.BUSINESS_NOTICE);
            }
            webSocketMessage.setData(Collections.singletonList(msgNotice));
            webSocketMessage.setMsgId(msgNotice.getId());
            this.sendMessage(msgNotice.getUserId(), webSocketMessage);
        } catch (Exception e) {
            logger.error("消息发送异常", e);
        }
    }

    public void readNoticeById(Long id){
        Optional<MsgNotice> byId = msgNoticeRepository.findById(id);
        if(byId.isPresent()){
            try{
                MsgNotice msgNotice = byId.get();
                if(NoticeMsgStatus.UNREAD.toString().equals(msgNotice.getMsgStatus().toString())){
                    //标记消息为已读
                    msgNotice.setMsgStatus(NoticeMsgStatus.READ);
                    msgNoticeRepository.save(msgNotice);
                }
            }catch (Exception e){
                logger.warn("readNoticeById:{}",e);
            }

        }
    }

    public void sendMsgByCaseNumbers(SendMsgRequest request) {
        if (CollectionUtils.isNotEmpty(request.getCaseNumbers())) {
            List<CaseInfoRecord> allByCaseNumber = caseInfoRecordRepository.findAllByCaseNumber(request.getCaseNumbers());
            if (CollectionUtils.isNotEmpty(allByCaseNumber)) {
                logger.info("推送案件转入消息个数：{}", allByCaseNumber.size());
                allByCaseNumber.forEach(v -> sendMessageForCaseTurn(v, request.getFlag()));
            }
        }
    }




    public List<MsgNotice> getAdminMsg(MsgNotice msgNotice, Long deptId){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        List<User> adminList = userRepository.findByDeptIdAndIDAdming(deptId, 1);
        if (CollectionUtils.isEmpty(adminList)) {
            User user = userRepository.findDeptOwnerBydeptId(deptId);
            if (user != null) {
                adminList.add(user);
            }
        }
        if (CollectionUtils.isNotEmpty(adminList)) {
            adminList.forEach(v -> {
                MsgNotice adminMsgNotice = new MsgNotice();
                BeanUtils.copyProperties(msgNotice, adminMsgNotice);
                adminMsgNotice.setId(null);
                adminMsgNotice.setUserId(v.getId());
                msgNoticeList.add(adminMsgNotice);
            });
        }
        return msgNoticeList;
    }

    /**
     * 异步发送消息
     * @param msgNoticeList
     */
    public void sendAsyncMsg(List<MsgNotice> msgNoticeList) {
        if (CollectionUtils.isNotEmpty(msgNoticeList)) {
            AsyncProcessQueue.execute(() -> msgNoticeList.forEach(v -> saveMsgNotice(v)));
        }
    }

}
