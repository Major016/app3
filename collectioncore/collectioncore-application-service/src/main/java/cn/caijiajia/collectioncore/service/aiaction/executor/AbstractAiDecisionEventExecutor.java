package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.common.req.aidecision.EventDecisionReq;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.convert.aiaction.AiDecisionActionConvert;
import cn.caijiajia.collectioncore.domain.enums.aiaction.EventExecuteStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.collectioncore.repository.aidecision.EventExecuteRepository;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionOnEventService;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * AI决策事件执行器抽象基类
 *
 * @author yaosongbing
 **/
@Slf4j
public abstract class AbstractAiDecisionEventExecutor implements AiDecisionEventExecutor {

    @Autowired
    protected AiDecisionOnEventService aiDecisionOnEventService;

    @Resource
    private CustomerFeignClient customerFeignClient;

    @Autowired
    protected Configs configs;

    @Resource
    private EventExecuteRepository eventExecuteRepository;

    @Autowired
    private BizCaseRepository bizCaseRepository;


    private static final String BATCH_NO_SUFFIX = "001";



    /**
     * 执行事件：统一做空值检查、日志记录和执行结果更新。
     *
     * @param eventMessage 事件执行记录
     */
    @Override
    public final void execute(EventMessage eventMessage) {
        if (Objects.isNull(eventMessage)) {
            log.warn("[{}][execute] eventMessage is null", getExecutorName());
            return;
        }
        log.info("[{}][execute] eventMessage = {}", getExecutorName(), JSON.toJSONString(eventMessage));

        //外呼结果事件 需要过滤一下，是大小脑拨打的才落
        EventExecuteRecord eventExecuteRecord = AiDecisionActionConvert.convertEventRecord(eventMessage);

        //不通过
        if (!filter(eventExecuteRecord)) {
            log.info("[{}][execute] eventMessage is invalid", getExecutorName());
            return;
        }

        String customerNo;
        try {
            List<String> callbackEvents = Optional.ofNullable(configs.getAiDecisionActionConfig().getCallbackEvents()).orElse(Collections.emptyList());
            //这是因为 动作回调事件也需要在事件中心订阅 这个时候的uid不一定是uid，可能是流水号
            if (callbackEvents.contains(eventExecuteRecord.getEventType())) {
                CustomerMainDto customerMainDto = getCustomerMainDto(eventExecuteRecord.getUid());
                customerNo = customerMainDto.getCustomerNo();
                eventExecuteRecord.setCustomerNo(customerNo);

                String todayBatchNo = buildTodayBatchNo();
                boolean existed = bizCaseRepository.existsByCaseIdAndUidAndBatchNo(eventExecuteRecord.getCustomerNo(), eventExecuteRecord.getUid(), todayBatchNo);
                if (!existed) {
                    log.info("[AbstractAiDecisionEventExecutor][execute] case not exists customerNo = {}, uid = {}, todayBatchNo = {}",
                            eventExecuteRecord.getCustomerNo(), eventExecuteRecord.getUid(), todayBatchNo);
                    return;
                }
            }

            eventExecuteRepository.insert(eventExecuteRecord);
            doExecute(eventExecuteRecord);
        } catch (CjjServerException | CjjClientException e) {
            log.warn("[{}][execute] CjjException. eventExecuteRecord = {} ", getExecutorName(), JSON.toJSONString(eventExecuteRecord), e);
            aiDecisionOnEventService.handleExecuteEventFail(eventExecuteRecord, e.getMessage());
        } catch (Exception ex) {
            log.error("[{}][execute] Exception. eventExecuteRecord = {} ", getExecutorName(), JSON.toJSONString(eventExecuteRecord), ex);
            aiDecisionOnEventService.handleExecuteEventFail(eventExecuteRecord, "ai事件触发异常");
        }
    }

    /**
     * 过滤条件
     *
     * @param eventExecuteRecord 事件消息
     * @return true通过
     */
    protected boolean filter(EventExecuteRecord eventExecuteRecord) {
        return true;
    }


    /**
     * 批次号
     *
     * @return String
     */
    private String buildTodayBatchNo() {
        return new SimpleDateFormat("yyyyMMdd").format(new Date()) + BATCH_NO_SUFFIX;
    }



    /**
     * 子类具体执行逻辑。
     *
     * @param eventExecuteRecord 事件执行记录
     * @return 执行详情
     */
    protected abstract void doExecute(EventExecuteRecord eventExecuteRecord);

    /**
     * 获取执行器名称。
     *
     * @return 执行器名称
     */
    protected String getExecutorName() {
        return getClass().getSimpleName();
    }


    /**
     * getCustomerMainDto
     *
     * @param uid uid
     * @return CustomerMainDto
     */
    protected CustomerMainDto getCustomerMainDto(String uid) {
        ResponseData<CustomerMainDto> response = customerFeignClient.queryMainInfo(uid);
        if (Objects.isNull(response) || Objects.isNull(response.getData())) {
            throw new CjjServerException(10001, "用户信息为空");
        }
        return response.getData();
    }


    /**
     * 动作结果事件更新失败的事件
     *
     * @param eventExecuteRecord  eventExecuteRecord
     * @param actionExecuteRecord actionExecuteRecord
     * @param failReason          failReason
     */
    protected void updateFailEventRecord(EventExecuteRecord eventExecuteRecord, ActionExecuteRecord actionExecuteRecord, String failReason) {

        //更新动作表并且使用动作TYPE 去调用 on_event
        EventDecisionReq eventDecisionReq = aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, "ai外呼记录不存在");

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .executeStatus(EventExecuteStatus.FAILED.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
    }


    /**
     * 动作结果事件更新成功的事件
     *
     * @param eventExecuteRecord  eventExecuteRecord
     * @param actionExecuteRecord actionExecuteRecord
     * @param detail              detail
     */
    protected void updateSuccessEventRecord(EventExecuteRecord eventExecuteRecord, ActionExecuteRecord actionExecuteRecord, Object detail) {

        //更新动作表并且使用动作TYPE 去调用 on_event
        EventDecisionReq eventDecisionReq = aiDecisionOnEventService.handleExecuteActionSuccess(actionExecuteRecord, detail);


        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .executeStatus(EventExecuteStatus.SUCCESS.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
    }



}
