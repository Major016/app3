package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.WorkOrderReminderDTO;
import cn.fintecher.fplms.service.repository.PlcWorkOrderRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@JobInfo
@Service
public class SendWorkOrderMessageJob extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(SendWorkOrderMessageJob.class);

    @Autowired
    private PlcWorkOrderRepository plcWorkOrderRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private Configs configs;

    private static final String tousuFormat = "%s-%s-%s，已%s分钟未处理，请尽快处理！";
    private static final String cuishouFormat = "%s-%s-%s，已%s小时未处理，请尽快处理！";

    @Override
    public JobResult execute(String externalData) {
        log.info("SendWorkOrderMessageJob begin externalData:{}", externalData);
        try {
            WorkOrderType workOrderType = WorkOrderType.valueOf(externalData);
            sendMessage(workOrderType);//发送消息
        }catch (Exception e){
            log.info("SendWorkOrderMessageJob Exception:" ,e);
        }
        log.info("SendWorkOrderMessageJob end");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void sendMessage(WorkOrderType orderType){

        Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = configs.getAresWorkOrderReminder();
        WorkOrderReminderDTO workOrderReminderDTO = aresWorkOrderReminder.get(orderType.getCode());
        //2分钟误差
        List<PlcWorkOrder> orders = plcWorkOrderRepository.findWorkOrderByReminderTime(orderType.getCode(), 2, workOrderReminderDTO.getDuration(), workOrderReminderDTO.getStatus());
        log.info("{}工单提醒：{}", orderType.getValue(),orders.size());
        if(CollectionUtils.isNotEmpty(orders)){
           Date now = new Date();
           for (PlcWorkOrder order : orders) {
               MsgNotice msgNotice = new MsgNotice();
               msgNotice.setUid(order.getUid());
               msgNotice.setCaseNumber(order.getCustNo());
               msgNotice.setMsgName(NoticeMsgName.NOT_PROCESSED);//超时未处理完成
               //{工单类型}-{工单编号}-{工单创建时间}+已{X}分未处理	202202070002-2022年2月10日12:59:59，已5分钟未处理，请尽快处理！
               String msgContent;
               if(Objects.equals(order.getOrderType(), WorkOrderType.COMPLAINT_APPEASEMENT)){
                   msgContent = String.format(tousuFormat, order.getOrderType().getValue(), order.getBpmNo(),
                           DateUtils.convert2Str(order.getCreatedAt(), DateUtils.YMDHMS2), DateUtil.between(order.getCreatedAt(), order.getReminderTime(), DateUnit.MINUTE));
               }else {
                   msgContent = String.format(cuishouFormat, order.getOrderType().getValue(), order.getBpmNo(),
                           DateUtils.convert2Str(order.getCreatedAt(), DateUtils.YMDHMS2), DateUtil.between(order.getCreatedAt(), order.getReminderTime(), DateUnit.HOUR));
               }
               msgNotice.setMsgContent(msgContent);
               msgNotice.setUserId(order.getOperatorId());
               msgNotice.setMsgType(NoticeMsgType.WORKORDER_PROCESSING);//工单处理
               msgNotice.setCreatedAt(now);
               msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
               msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
               msgNotice.setUpdatedAt(now);
               msgNotice.setCreatedAt(now);
               msgNotice.setIsDelete(0);
               msgNotice.setNoticeTime(now);
               msgNoticeService.saveMsgNotice(msgNotice);
           }
           List<Long> ids = orders.stream().map(PlcWorkOrder::getId).collect(Collectors.toList());
           plcWorkOrderRepository.updateReminderTimeByIds(ids, workOrderReminderDTO.getInterval());
       }
    }
}
