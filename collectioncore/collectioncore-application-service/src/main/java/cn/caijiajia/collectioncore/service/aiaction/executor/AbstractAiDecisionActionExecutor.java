package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ActionContactInfo;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ActionTarget;
import cn.caijiajia.collectioncore.domain.bo.aiaction.GateResult;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionExecuteStatus;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionGateType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionActionFactory;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionOnEventService;
import cn.caijiajia.collectioncore.service.aiaction.gate.AiDecisionActionGate;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerContactFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * AI决策动作执行器抽象基类
 *
 * @author yaosongbing
 **/
@Slf4j
public abstract class AbstractAiDecisionActionExecutor implements AiDecisionActionExecutor {

    private static final String INTERNAL_STAFF_NAME_KEY = "name";
    private static final String INTERNAL_STAFF_DX_NAME_KEY = "DXkhname";
    private static final String INTERNAL_STAFF_SELF_MOBILE_KEY = "brMobile";
    private static final String INTERNAL_STAFF_THIRD_MOBILE_KEY = "sfMobile";


    @Resource
    protected Configs configs;

    @Autowired
    protected AiDecisionOnEventService aiDecisionOnEventService;

    @Autowired
    private CustomerContactFeignClient customerContactFeignClient;

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private ActionExecuteRepository actionExecuteRepository;

    @Autowired
    private AiDecisionActionFactory aiDecisionActionFactory;


    /**
     * 执行动作：统一做空值检查和日志记录，具体逻辑交给子类。
     *
     * @param actionExecuteRecord 动作执行记录
     */
    @Override
    public final void execute(ActionExecuteRecord actionExecuteRecord) {
        if (Objects.isNull(actionExecuteRecord)) {
            log.warn("[{}][execute] actionExecuteRecord is null", getExecutorName());
            return;
        }
        log.info("[{}][execute] actionExecuteRecord = {}", getExecutorName(), JSON.toJSONString(actionExecuteRecord));
        try {
            actionExecuteRepository.updateExecuteStatusById(ActionExecuteStatus.EXECUTING.name(), actionExecuteRecord.getId());

            //获取准入网关执行器 写死 bizFlow
            AiDecisionActionGate aiDecisionActionGate = aiDecisionActionFactory.getAiDecisionActionGate(ActionGateType.BIZ_FLOW.name());

            //执行准入校验网关
            GateResult gateResult = aiDecisionActionGate.handle(actionExecuteRecord);

            //更新准入网关信息
            this.updateGateResult(actionExecuteRecord, gateResult);

            doExecute(actionExecuteRecord);
        } catch (CjjServerException | CjjClientException e) {
            log.warn("[{}][execute] CjjException. actionExecuteRecord = {} ", getExecutorName(), JSON.toJSONString(actionExecuteRecord), e);
            aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, e.getMessage());
        } catch (Exception e) {
            log.error("[{}][execute] Exception actionExecuteRecord = {}  Exception", getExecutorName(), JSON.toJSONString(actionExecuteRecord),e);
            aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, "ai动作触发异常");
        }
    }

    /**
     * 子类具体执行逻辑。
     *
     * @param actionExecuteRecord 动作执行记录
     */
    protected abstract void doExecute(ActionExecuteRecord actionExecuteRecord);


    /**
     * 获取执行器名称。
     *
     * @return 执行器名称
     */
    protected String getExecutorName() {
        return getClass().getSimpleName();
    }

    /**
     * 查询动作联系人信息。target.contactId 为 self 时查询本人信息，否则按 target.relation 中文关系查询三方联系人。
     *
     * @param uid    用户ID
     * @param target 动作目标
     * @return 联系人信息
     */
    protected ActionContactInfo queryActionContactInfo(String uid, ActionTarget target) {
        if (Objects.isNull(target) || StringUtils.isBlank(target.getContactId())
                || StringUtils.isBlank(target.getRelation())) {
            return null;
        }

        ActionContactInfo actionContactInfo = querySelfContactInfo(uid);

        if (StringUtils.equalsIgnoreCase("self", target.getContactId())) {
            return actionContactInfo;
        }
        return queryThirdContactInfo(uid, target.getRelation(), actionContactInfo.getName());
    }


    /**
     * 更新准入网关执行结果
     *
     * @param actionExecuteRecord 执行记录
     * @param gateResult          准入网关结果
     */
    private void updateGateResult(ActionExecuteRecord actionExecuteRecord, GateResult gateResult) {
        if (Objects.isNull(actionExecuteRecord) || Objects.isNull(actionExecuteRecord.getId())) {
            return;
        }

        ActionExecuteRecord updateGateResult = ActionExecuteRecord.builder()
                .id(actionExecuteRecord.getId())
                .gateResult(gateResult.getResult())
                .gateLatencyMs(gateResult.getGateLatencyMs().intValue())
                .build();
        actionExecuteRepository.updateById(updateGateResult);

        //不通过直接抛异常中断
        if (!isGatePass(gateResult)) {
            throw new CjjServerException(10001, "准入网关校验不通过");
        }

    }


    /**
     * 准入是否通过
     *
     * @param gateResult 准入网关结果
     * @return true-通过
     */
    private boolean isGatePass(GateResult gateResult) {
        return Objects.nonNull(gateResult)
                && StringUtils.equals(cn.caijiajia.collectioncore.domain.enums.aiaction.GateResult.PASS.name(), gateResult.getResult());
    }




    /**
     * 查询本人联系人信息。
     *
     * @param uid 用户ID
     * @return 本人联系人信息
     */
    private ActionContactInfo querySelfContactInfo(String uid) {

        Map<String, String> internalStaffVariate = getInternalStaffVariate(uid);
        if (Objects.nonNull(internalStaffVariate)) {
            String name = getInternalStaffName(internalStaffVariate);
            return ActionContactInfo.builder()
                    .uid(uid)
                    .name(name)
                    .contactName(name)
                    .relation(ContactRelationEnum.USER_RELATION_SELF.getDesc())
                    .mobile(internalStaffVariate.get(INTERNAL_STAFF_SELF_MOBILE_KEY))
                    .build();
        }


        ResponseData<CustomerMainDto> response = customerFeignClient.queryMainInfo(uid);
        log.info("[{}][querySelfContactInfo] uid = {}, response = {}", getExecutorName(), uid, JSON.toJSONString(response));
        return Optional.ofNullable(response).map(ResponseData::getData)
                .map(customerMainDto -> ActionContactInfo.builder()
                        .uid(uid)
                        .name(customerMainDto.getName())
                        .contactName(customerMainDto.getName())
                        .relation(ContactRelationEnum.USER_RELATION_SELF.getDesc())
                        .mobile(customerMainDto.getLatestMobile())
                        .build())
                .orElse(null);

    }

    /**
     * 查询三方联系人信息。
     *
     * @param uid      用户ID
     * @param relation 联系人中文关系
     * @return 三方联系人信息
     */
    private ActionContactInfo queryThirdContactInfo(String uid, String relation, String selfName) {

        Map<String, String> internalStaffVariate = getInternalStaffVariate(uid);
        if (Objects.nonNull(internalStaffVariate)) {
            String name = getInternalStaffName(internalStaffVariate);
            return ActionContactInfo.builder()
                    .uid(uid)
                    .name(name)
                    .contactName(name)
                    .relation(relation)
                    .mobile(internalStaffVariate.get(INTERNAL_STAFF_THIRD_MOBILE_KEY))
                    .build();
        }

        ResponseData<List<CustomerContactDto>> response = customerContactFeignClient.queryContactInfo(uid, null, false);
        log.info("[{}][queryThirdContactInfo] uid = {}, relation = {}, response = {}",
                getExecutorName(), uid, relation, JSON.toJSONString(response));

        List<CustomerContactDto> matchedContacts = Optional.ofNullable(response).map(ResponseData::getData)
                .orElse(Collections.emptyList())
                .stream()
                .filter(contact -> Objects.nonNull(contact) && Objects.nonNull(contact.getContactRelation())
                        && StringUtils.equals(relation, contact.getContactRelation().getDesc()))
                .collect(Collectors.toList());
        if (matchedContacts.isEmpty()) {
            return null;
        }
        CustomerContactDto customerContactDto = matchedContacts.get(ThreadLocalRandom.current().nextInt(matchedContacts.size()));
        return ActionContactInfo.builder()
                .uid(uid)
                .name(selfName)
                .contactName(customerContactDto.getContactName())
                .relation(relation)
                .mobile(customerContactDto.getContactMobile())
                .build();
    }

    /**
     * 获取内部员工测试变量。
     *
     * @param uid 用户ID
     * @return 内部员工测试变量
     */
    private Map<String, String> getInternalStaffVariate(String uid) {
        if (StringUtils.isBlank(uid)) {
            return null;
        }
        return Optional.ofNullable(configs.getAiInternalStaffVariate())
                .map(aiInternalStaffVariate -> aiInternalStaffVariate.get(uid))
                .orElse(null);
    }

    /**
     * 获取内部员工测试姓名。
     *
     * @param internalStaffVariate 内部员工测试变量
     * @return 姓名
     */
    private String getInternalStaffName(Map<String, String> internalStaffVariate) {
        return StringUtils.defaultIfBlank(internalStaffVariate.get(INTERNAL_STAFF_DX_NAME_KEY),
                internalStaffVariate.get(INTERNAL_STAFF_NAME_KEY));
    }


    /**
     * 更新下游流水号
     *
     * @param actionExecuteRecord actionExecuteRecord
     */
    protected void updateActionBizSerial(ActionExecuteRecord actionExecuteRecord) {
        actionExecuteRepository.updateById(ActionExecuteRecord.builder()
                .id(actionExecuteRecord.getId())
                .bizSerial(actionExecuteRecord.getBizSerial())
                .build());
    }
}
