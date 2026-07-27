package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRepository;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.QAWorkOrderDTO;
import cn.caijiajia.aresplus.dto.common.WorkOrderReminderDTO;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 质检投诉安抚工单
 *
 * 消息：collectioncore.exchange.quality.work.order 下一个版本废除
 */
@Component
@Slf4j
public class WorkOrderConsumer implements MessageListener {

    @Autowired
    private Configs configs;

    @Autowired
    private PlcMsgNoticeMapper plcMsgNoticeMapper;

    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private PlcWorkOrderMapper plcWorkOrderMapper;

    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private PersonalContactMapper personalContactMapper;
    @Resource
    private PlcCaseApplyRecordMapper plcCaseApplyRecordMapper;

    @Resource
    private DistributedLock distributedLock;
    @Resource
    private RedisTemplate<String, String> jsonRedisTemplate;

    private static final String UNKNOWN999 = "unknown999";

    private static final String SYSTEM = "system";

    private static final String FMORT = "%s-%s-%s, 请及时处理！";

    private static final List<String> CALL_IN = Lists.newArrayList("2", "4", "6");


    /**
     * 监听工单消息
     *
     * @param message 消息体
     */
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        QAWorkOrderDTO qaWorkOrderDTO = JSONObject.parseObject(messageBody, QAWorkOrderDTO.class);
        this.createComplaintWorkOrder(qaWorkOrderDTO);
    }

    /**
     * 创建投诉安抚工单
     *
     * @param qaWorkOrderDTO qaWorkOrderDTO
     */
    public void createComplaintWorkOrder(QAWorkOrderDTO qaWorkOrderDTO) {
        log.info("投诉质检工单: {}", qaWorkOrderDTO);
        //新增校验
        if (checkWorkOrderDTO(qaWorkOrderDTO)) {
            return;
        }
        List<String> aresQAWorkOrderProcessAndLabel = configs.getAresQAWorkOrderProcessAndLabel();
        List<String> labelList = qaWorkOrderDTO.getLabelList();
        List<String> processList = qaWorkOrderDTO.getProcessList();
        //是否命中配置质检项或语义点
        if ((CollectionUtils.isNotEmpty(labelList) && CollectionUtils.isNotEmpty(CollectionUtils.intersection(labelList, aresQAWorkOrderProcessAndLabel)))
                || (CollectionUtils.isNotEmpty(processList) && CollectionUtils.isNotEmpty(CollectionUtils.intersection(processList, aresQAWorkOrderProcessAndLabel)))) {
            // 工单号
            String bpmNo = qaWorkOrderDTO.getSourceId();
            // 锁key
            String key = RedisLockKey.WORK_ORDER_CREATE.getCode() + bpmNo;
            // 加锁
            distributedLock.lock(key);
            try {
                //判断录音所属员工是否是投诉组，如果是直接跳过
                String staffUserName = qaWorkOrderDTO.getStaffUserName();
                PlcUser user = plcUserMapper.findByUserName(staffUserName);
                if (Objects.nonNull(user)) {
                    String userType = user.getUserType();
                    String num = plcConstantConfigMapper.queryParamValueByCode(userType);
                    if (StringUtils.isNotEmpty(num) && Constants.PERSONNEL_TYPE_34.equals(num)) {
                        log.info("录音所属员工是投诉组，跳过工单生成");
                        return;
                    }
                }
                PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
                //默认待分配
                plcWorkOrder.setOrderStatus(0);
                plcWorkOrder.setStaffId(staffUserName);
                Date now = new Date();
                Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = configs.getAresWorkOrderReminder();
                WorkOrderReminderDTO workOrderReminderDTO = aresWorkOrderReminder.get(WorkOrderType.COMPLAINT_APPEASEMENT.getCode());
                //查看bpmNo是否存在
                PlcWorkOrder exists = plcWorkOrderMapper.selectByBpmNo(bpmNo);
                if (Objects.isNull(exists)) {
                    PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(qaWorkOrderDTO.getCallId());
                    String caseNumber = plcCallRecord.getCaseNumber();
                    CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
                    if (Objects.nonNull(caseInfo)) {
                        plcWorkOrder.setUid(caseInfo.getUid());
                        plcWorkOrder.setName(caseInfo.getCustomerName());
                        plcWorkOrder.setCustNo(caseInfo.getCaseNumber());
                    } else {
                        plcWorkOrder.setUid(UNKNOWN999);
                        plcWorkOrder.setName(UNKNOWN999);
                    }
                    //判断案件是委外还是调解/内催
                    boolean flag = false;
                    if (Objects.nonNull(caseInfo) && Objects.nonNull(user)) {
                        //根据staffName来判断是隶属那个机构
                        Long deptId = user.getDeptId();
                        Department department = plcDepartmentMapper.findByPrimaryKey(deptId);
                        if (Objects.nonNull(department)) {
                            //判断是否有对应的工单处理员
                            if (DepartmentType.OUTER.name().equals(department.getDeptType())) {

                                List<Long> userIdList = plcUserMapper.findByUserResourceIdAndDeptId(251560010302L, deptId);
                                if (CollectionUtils.isNotEmpty(userIdList)) {
                                    // 排序
                                    userIdList.sort(Comparator.comparing(Long::intValue));
                                    // 取出缓存中现有的工单处理人
                                    Long currentUserId = null;
                                    String cacheKey = RedisCacheKey.WORK_ORDER_USER.getCode() + deptId;
                                    try {
                                        String value = jsonRedisTemplate.opsForValue().get(cacheKey);
                                        if (StringUtils.isNotBlank(value)) {
                                            currentUserId = Long.valueOf(value);
                                        }
                                    } catch (Exception e) {
                                        log.error("error,cacheKey:{}", cacheKey, e);
                                    }
                                    if (currentUserId == null) {
                                        currentUserId = userIdList.get(0);
                                    } else {
                                        Long finalValue = currentUserId;
                                        // 剩余的工单处理人
                                        List<Long> leftUserList = userIdList.stream().filter(userId -> userId > finalValue).collect(Collectors.toList());
                                        if (CollectionUtils.isEmpty(leftUserList)) {
                                            // 分配了一圈，从头开始分配
                                            currentUserId = userIdList.get(0);
                                        } else {
                                            // 目的为了循环分配工单
                                            currentUserId = leftUserList.get(0);
                                        }
                                    }
                                    plcWorkOrder.setOperatorId(currentUserId);
                                    // 待处理
                                    plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
                                    flag = true;
                                    log.info("distribute suc,bpmNo:{},currentUserId:{},callId:{}", bpmNo, currentUserId, qaWorkOrderDTO.getCallId());
                                    jsonRedisTemplate.opsForValue().set(cacheKey, currentUserId.toString(), RedisCacheKey.WORK_ORDER_USER.getExpire(), RedisCacheKey.WORK_ORDER_USER.getTimeUnit());
                                }
                            }
                        }
                    }

                    if (Objects.nonNull(user) && !flag) {
                        if (StringUtils.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB.name())) {
                            Long deptId = user.getDeptId();
                            Long oneId = plcUserMapper.selectDeptOwnerIdByDeptIds(Collections.singletonList(deptId));
                            plcWorkOrder.setOperatorId(oneId);
                            // 待处理
                            plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
                        }
                    }
                    String callType1 = plcCallRecord.getCallType().toString();
                    String mobile = CALL_IN.contains(callType1) ? plcCallRecord.getAni() : plcCallRecord.getDnis();
                    if (StringUtils.isBlank(mobile)) {
                        log.info("mobile is blank, callType:{}, callId:{}", callType1, qaWorkOrderDTO.getCallId());
                        return;
                    }
                    plcWorkOrder.setMobile(mobile);
                    plcWorkOrder.setContactTime(plcCallRecord.getCallTime());
                    plcWorkOrder.setBpmNo(bpmNo);
                    plcWorkOrder.setSessionType(qaWorkOrderDTO.getSessionType());
                    plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.NULL.getCode());
                    plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT.getCode());
                    plcWorkOrder.setCreatedBy(SYSTEM);
                    plcWorkOrder.setSource(WorkOrderSource.QUALITY.getCode());
                    plcWorkOrder.setCreatedAt(now);
                    plcWorkOrder.setUpdatedAt(now);
                    plcWorkOrder.setReminderTime(DateUtils.addMinutes(now, workOrderReminderDTO.getInterval()));
                    plcWorkOrder.setCallId(qaWorkOrderDTO.getCallId());
                    plcWorkOrderMapper.save(plcWorkOrder);
                    // 发送消息
                    this.saveMsgNotice(plcWorkOrder);
                }
            } catch (Exception e) {
                log.error("新增质检工单异常：", e);
            } finally {
                distributedLock.unlock(key);
            }
        }
    }

    /**
     * 校验质检工单
     *
     * @param qaWorkOrderDTO qaWorkOrderDTO
     * @return boolean
     */
    private boolean checkWorkOrderDTO(QAWorkOrderDTO qaWorkOrderDTO) {
        if (Objects.isNull(qaWorkOrderDTO) || StringUtils.isEmpty(qaWorkOrderDTO.getCallId())) {
            log.info("callId or qaWorkOrderDTO is null,qaWorkOrderDTO: {}", qaWorkOrderDTO);
            return true;
        }
        String callId = qaWorkOrderDTO.getCallId();
        try {
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
            if (Objects.isNull(plcCallRecord)) {
                log.info("cannot find call record by callId: {}", callId);
                return true;
            }
            String caseNumber = plcCallRecord.getCaseNumber();
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
            if (Objects.isNull(caseInfo)) {
                return false;
            }
            //判断案件是否停催
            String stopCollectionStatus = caseInfo.getStopCollectionStatus();
            if (StringUtils.isNotEmpty(stopCollectionStatus) && StringUtils.equals(stopCollectionStatus, "YES")) {
                log.info("工单前置校验，该工单已停催，bpmNo:{}, caseNumber:{}", qaWorkOrderDTO.getSourceId(), caseNumber);
                return true;
            }
            // 是否停催审批中
            int count = plcCaseApplyRecordMapper.countByParam(caseNumber, ApplyCategory.CASE_STOP.name(), ApplyStatus.PENDING.name());
            if (count > 0) {
                log.info("case stop apply pending,bpmNo:{}, caseNumber:{}", qaWorkOrderDTO.getSourceId(), caseNumber);
                return true;
            }
            //案件如果没停催，看号码是否停催
            Long contId = plcCallRecord.getContId();
            if (contId == null) {
                return false;
            }
            PersonalContact personalContact = personalContactMapper.selectByPrimaryKey(contId);
            String pausePhone = personalContact.getPausePhone();
            if (StringUtils.isNotEmpty(pausePhone) && StringUtils.equals(pausePhone, "YES")) {
                log.info("工单前置校验，该号码已停催，bpmNo:{}, contId:{}", qaWorkOrderDTO.getSourceId(), contId);
                return true;
            }
        } catch (Exception e) {
            log.error("工单前置校验异常：", e);
            return false;
        }
        return false;
    }

    /**
     * 工单发送待办消息
     *
     * @param plcWorkOrder 工单
     */
    private void saveMsgNotice(PlcWorkOrder plcWorkOrder) {
        Long operatorId = plcWorkOrder.getOperatorId();
        if (operatorId == null) {
            log.info("work order not distribute,bpmNo:{}", plcWorkOrder.getBpmNo());
            return;
        }
        PlcMsgNotice msgNotice = new PlcMsgNotice();
        msgNotice.setUid(plcWorkOrder.getUid());
        msgNotice.setCaseNumber(plcWorkOrder.getCustNo());
        msgNotice.setMsgName("COMPLAINT_APPEASEMENT");
        //{工单类型}-{工单编号}-{工单创建时间}，请及时处理
        String orderType = plcWorkOrder.getOrderType();
        WorkOrderType byCode = WorkOrderType.getByCode(orderType);
        msgNotice.setMsgContent(String.format(FMORT, byCode.getValue(), plcWorkOrder.getBpmNo(),
                cn.caijiajia.aresplus.application.utils.DateUtils.convert2Str(plcWorkOrder.getCreatedAt(), cn.caijiajia.aresplus.application.utils.DateUtils.YMDHMS2)));
        msgNotice.setUserId(operatorId);
        msgNotice.setMsgType(NoticeMsgType.WORKORDER_PROCESSING.name());
        msgNotice.setCreatedAt(plcWorkOrder.getCreatedAt());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS.name());
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD.name());
        msgNotice.setUpdatedAt(plcWorkOrder.getCreatedAt());
        msgNotice.setIsDelete(0);
        msgNotice.setNoticeTime(plcWorkOrder.getCreatedAt());
        plcMsgNoticeMapper.save(msgNotice);
    }
}
