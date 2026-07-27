package cn.caijiajia.aresplus.application.service.workOrder;

import cn.caijiajia.aresplus.application.repository.workorder.WorkOrderRepository;
import cn.caijiajia.aresplus.application.service.workOrder.impl.CollectionTransferWorkOrderHandler;
import cn.caijiajia.aresplus.application.service.workOrder.impl.ComplaintAppeasementWorkOrderHandler;
import cn.caijiajia.aresplus.application.service.workOrder.impl.ComplaintDealWorkOrderHandler;
import cn.caijiajia.aresplus.application.service.workOrder.impl.ComplaintFileUploadHandler;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderDistributeResultBo;
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderHandleResultMsg;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.aresplus.dto.enums.WorkOrderAuditStatus;
import cn.caijiajia.aresplus.dto.enums.WorkOrderHandleType;
import cn.caijiajia.aresplus.dto.enums.WorkOrderStatus;
import cn.caijiajia.aresplus.dto.enums.WorkOrderType;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCallRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderHandleRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * AbstractWorkOrderHandler
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractWorkOrderHandler {
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    protected PlcWorkOrderHandleRecordMapper plcWorkOrderHandleRecordMapper;
    @Resource
    protected WorkOrderRepository workOrderRepository;

    /**
     * 工单分配
     *
     * @param req          req
     * @param plcWorkOrder 工单
     * @param caseInfo     案件
     * @return WorkOrderDistributeResultBo
     */
    public abstract WorkOrderDistributeResultBo distributeWorkOrder(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo);

    /**
     * 保存额外信息
     *
     * @param req          req
     * @param plcWorkOrder plcWorkOrder
     */
    public void saveExtra(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder) {
    }

    /**
     * 工单处理-校验
     *
     * @param req req
     */
    public abstract void checkBeforeHandleOrder(WorkOrderHandleReq req);

    /**
     * 工单处理
     *
     * @param req          req
     * @param plcWorkOrder plcWorkOrder
     */
    public abstract void handleOrder(WorkOrderHandleReq req, PlcWorkOrder plcWorkOrder);

    /**
     * 发送工单处理结果
     *
     * @param plcWorkOrder 工单
     */
    public void sendWorkOrderResultMq(PlcWorkOrder plcWorkOrder) {
        String bpmNo = plcWorkOrder.getBpmNo();
        Integer orderStatus = plcWorkOrder.getOrderStatus();
        // 是否完成
        boolean isCanSend = WorkOrderStatus.DONE.getCode().equals(orderStatus)
                || WorkOrderStatus.EXPIRE.getCode().equals(orderStatus)
                || WorkOrderStatus.CANCEL.getCode().equals(orderStatus);
        if (!isCanSend) {
            log.warn("work order not the end,cannot send result,bpmNo:{}", bpmNo);
            return;
        }
        WorkOrderHandleResultMsg msg = new WorkOrderHandleResultMsg();
        // 工单编号
        msg.setBpmNo(bpmNo);
        // “4-处理完成”/“3-超时过期”/“6-已作废”
        msg.setResult(orderStatus);
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = workOrderRepository.selectLatestWorkOrderHandleRecordByHandleOrder(bpmNo);
        if (plcWorkOrderHandleRecord != null) {
            // 处理意见
            msg.setHandleResult(plcWorkOrderHandleRecord.getHandleResult());
        }
        this.assembleWorkOrderResultExtra(msg, plcWorkOrder);
        // routingKey
        String orderType = plcWorkOrder.getOrderType();
        String routingKey = orderType + Constants.POINT + orderStatus;
        rabbitTemplate.convertAndSend(RabbitConstants.ARES_WORK_ORDER_HANDLE_RESULT, routingKey, msg);
        log.info("work order send result suc,bpmNo:{},msg:{}", bpmNo, JsonUtil.writeValueAsString(msg));
    }

    /**
     * 获取额外信息
     *
     * @param workOrderDetailVO workOrderDetailVO
     * @param workOrderId       workOrderId
     */
    public void getExtra(WorkOrderDetailVO workOrderDetailVO, Long workOrderId) {
    }

    /**
     * 构建工单结果扩展字段
     *
     * @param msg          消息
     * @param plcWorkOrder 工单
     */
    protected void assembleWorkOrderResultExtra(WorkOrderHandleResultMsg msg, PlcWorkOrder plcWorkOrder) {
    }

    /**
     * 组装处理流水-工单处理
     *
     * @param req                 req
     * @param workOrderHandleType 处理类型
     * @param userId              处理人
     * @return PlcWorkOrderHandleRecord
     */
    protected PlcWorkOrderHandleRecord assembleHandleRecord(WorkOrderHandleReq req, WorkOrderHandleType workOrderHandleType, Long userId) {
        PlcWorkOrderHandleRecord handelRecord = new PlcWorkOrderHandleRecord();
        handelRecord.setBpmNo(req.getBpmNo());
        handelRecord.setOperatorId(userId);
        handelRecord.setCreatedBy(userId);
        handelRecord.setUpdatedBy(userId);
        handelRecord.setHandleType(WorkOrderHandleType.HANDLE_ORDER.getCode());
        handelRecord.setHandleResult(req.getHandleResult());
        // 沟通结果
        handelRecord.setContactResult(workOrderHandleType.getContractResult());
        // 外呼
        String callId = req.getCallId();
        // 联络号码
        String contactPhone = req.getContactPhone();
        // 优先客户填写的号码
        handelRecord.setContactMobile(contactPhone);
        if (StringUtils.isNotBlank(callId)) {
            handelRecord.setCallId(callId);
            // 其次查询呼叫记录-外呼号码
            if (StringUtils.isBlank(contactPhone)) {
                handelRecord.setContactMobile(plcCallRecordMapper.selectDnisByCallId(callId));
            }
        }
        return handelRecord;
    }

    /**
     * 组装处理流水-工单发起审批
     *
     * @param bpmNo   工单编号
     * @param userId  处理人
     * @param applyNo 审批号
     * @return PlcWorkOrderHandleRecord
     */
    protected PlcWorkOrderHandleRecord assembleApplyCreateHandleRecord(String bpmNo, Long userId, String applyNo) {
        PlcWorkOrderHandleRecord applyCreateHandelRecord = new PlcWorkOrderHandleRecord();
        applyCreateHandelRecord.setBpmNo(bpmNo);
        applyCreateHandelRecord.setApplyNo(applyNo);
        applyCreateHandelRecord.setCreatedBy(userId);
        applyCreateHandelRecord.setUpdatedBy(userId);
        applyCreateHandelRecord.setHandleType(WorkOrderHandleType.APPROVAL_ORDER.getCode());
        applyCreateHandelRecord.setContactResult(WorkOrderAuditStatus.PENDING.getValue());
        return applyCreateHandelRecord;
    }

    /**
     * 组装处理流水-审批通过
     *
     * @param bpmNo   工单编号
     * @param userId  处理人
     * @param applyNo 审批号
     * @return PlcWorkOrderHandleRecord
     */
    protected PlcWorkOrderHandleRecord assembleApplyPassHandleRecord(String bpmNo, Long userId, String applyNo) {
        PlcWorkOrderHandleRecord applyPassHandelRecord = new PlcWorkOrderHandleRecord();
        applyPassHandelRecord.setBpmNo(bpmNo);
        applyPassHandelRecord.setApplyNo(applyNo);
        applyPassHandelRecord.setOperatorId(userId);
        applyPassHandelRecord.setCreatedBy(userId);
        applyPassHandelRecord.setUpdatedBy(userId);
        applyPassHandelRecord.setHandleType(WorkOrderHandleType.APPROVAL_ORDER.getCode());
        applyPassHandelRecord.setContactResult(WorkOrderAuditStatus.PASS.getValue());
        return applyPassHandelRecord;
    }

    /**
     * 实现映射
     */
    @Getter
    enum WorkOrderType2Strategy {
        /**
         * 催收转办
         */
        COLLECTION_TRANSFER(WorkOrderType.COLLECTION_TRANSFER, CollectionTransferWorkOrderHandler.class),
        /**
         * 投诉安抚
         */
        COMPLAINT_APPEASEMENT(WorkOrderType.COMPLAINT_APPEASEMENT, ComplaintAppeasementWorkOrderHandler.class),
        /**
         * 投诉处理
         */
        COMPLAINT_DEAL(WorkOrderType.COMPLAINT_DEAL, ComplaintDealWorkOrderHandler.class),
        /**
         * 投诉材料上传
         */
        COMPLAINT_FILE_UPLOAD(WorkOrderType.COMPLAINT_FILE_UPLOAD, ComplaintFileUploadHandler.class),
        ;

        private final WorkOrderType workOrderType;
        private final Class<? extends AbstractWorkOrderHandler> clazz;

        WorkOrderType2Strategy(WorkOrderType workOrderType, Class<? extends AbstractWorkOrderHandler> clazz) {
            this.workOrderType = workOrderType;
            this.clazz = clazz;
        }

        /**
         * 根据code获取枚举
         *
         * @param workOrderType workOrderType
         * @return WorkOrderType2Strategy
         */
        public static WorkOrderType2Strategy get(String workOrderType) {
            for (WorkOrderType2Strategy item : WorkOrderType2Strategy.values()) {
                if (item.getWorkOrderType().getCode().equals(workOrderType)) {
                    return item;
                }
            }
            return null;
        }
    }

}