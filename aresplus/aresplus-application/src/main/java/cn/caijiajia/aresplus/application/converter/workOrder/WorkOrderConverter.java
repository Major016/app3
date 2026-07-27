package cn.caijiajia.aresplus.application.converter.workOrder;

import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderHandleRecordResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.ComplaintDealVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderComplaintDeal;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderComplaintFileUpload;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;

/**
 * WorkOrderConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkOrderConverter {

    /**
     * toWorkOrderListVO
     *
     * @param plcWorkOrder plcWorkOrder
     * @return WorkOrderListVO
     */
    @Mapping(target = "caseNumber", source = "custNo")
    @Mapping(target = "handleTime", source = "updatedAt")
    @Mapping(target = "userName", source = "name")
    @Mapping(target = "userTag", source = "label")
    WorkOrderListVO toWorkOrderListVO(PlcWorkOrder plcWorkOrder);

    /**
     * toWorkOrderListVoAfter
     *
     * @param plcWorkOrder    plcWorkOrder
     * @param workOrderListVO workOrderListVO
     */
    @AfterMapping
    default void toWorkOrderListVoAfter(PlcWorkOrder plcWorkOrder, @MappingTarget WorkOrderListVO workOrderListVO) {
        // 工单来源
        String workOrderSource = WorkOrderSource.findType(plcWorkOrder.getSource());
        if (StringUtils.isNotBlank(workOrderSource)) {
            workOrderListVO.setSourceDesc(workOrderSource);
        }
        // 工单类型
        WorkOrderType workOrderType = WorkOrderType.getByCode(plcWorkOrder.getOrderType());
        if (Objects.nonNull(workOrderType)) {
            workOrderListVO.setOrderTypeDesc(workOrderType.getValue());
        }
        // 工单紧急程度
        WorkOrderIsUrgent workOrderIsUrgent = WorkOrderIsUrgent.getByCode(plcWorkOrder.getIsUrgent());
        if (Objects.nonNull(workOrderIsUrgent)) {
            workOrderListVO.setIsUrgentDesc(workOrderIsUrgent.getDesc());
        }
        // 工单状态
        String workOrderStatus = WorkOrderStatus.fingValue(plcWorkOrder.getOrderStatus());
        if (StringUtils.isNotBlank(workOrderStatus)) {
            workOrderListVO.setOrderStatusDesc(workOrderStatus);
        }
        // 审批状态
        String workOrderAuditStatus = WorkOrderAuditStatus.findType(plcWorkOrder.getAuditStatus());
        if (StringUtils.isNotBlank(workOrderAuditStatus)) {
            workOrderListVO.setAuditStatusDesc(workOrderAuditStatus);
        }
        // 与客户关系
        WorkOrderContactRelation workOrderContactRelation = WorkOrderContactRelation.getByCode(plcWorkOrder.getContactRelation());
        if (Objects.nonNull(workOrderContactRelation)) {
            workOrderListVO.setContactRelationDesc(workOrderContactRelation.getDesc());
        }
    }

    /**
     * toWorkOrderDetailVO
     *
     * @param plcWorkOrder plcWorkOrder
     * @return WorkOrderListVO
     */
    @Mapping(target = "caseNumber", source = "custNo")
    @Mapping(target = "handleTime", source = "updatedAt")
    @Mapping(target = "userName", source = "name")
    @Mapping(target = "userTag", source = "label")
    WorkOrderDetailVO toWorkOrderDetailVO(PlcWorkOrder plcWorkOrder);

    /**
     * toWorkOrderDetailVoAfter
     *
     * @param plcWorkOrder      plcWorkOrder
     * @param workOrderDetailVO workOrderDetailVO
     */
    @AfterMapping
    default void toWorkOrderDetailVoAfter(PlcWorkOrder plcWorkOrder, @MappingTarget WorkOrderDetailVO workOrderDetailVO) {
        // 工单来源
        String workOrderSource = WorkOrderSource.findType(plcWorkOrder.getSource());
        if (StringUtils.isNotBlank(workOrderSource)) {
            workOrderDetailVO.setSourceDesc(workOrderSource);
        }
        // 工单类型
        WorkOrderType workOrderType = WorkOrderType.getByCode(plcWorkOrder.getOrderType());
        if (Objects.nonNull(workOrderType)) {
            workOrderDetailVO.setOrderTypeDesc(workOrderType.getValue());
        }
        // 工单紧急程度
        WorkOrderIsUrgent workOrderIsUrgent = WorkOrderIsUrgent.getByCode(plcWorkOrder.getIsUrgent());
        if (Objects.nonNull(workOrderIsUrgent)) {
            workOrderDetailVO.setIsUrgentDesc(workOrderIsUrgent.getDesc());
        }
        // 工单状态
        String workOrderStatus = WorkOrderStatus.fingValue(plcWorkOrder.getOrderStatus());
        if (StringUtils.isNotBlank(workOrderStatus)) {
            workOrderDetailVO.setOrderStatusDesc(workOrderStatus);
        }
        // 审批状态
        String workOrderAuditStatus = WorkOrderAuditStatus.findType(plcWorkOrder.getAuditStatus());
        if (StringUtils.isNotBlank(workOrderAuditStatus)) {
            workOrderDetailVO.setAuditStatusDesc(workOrderAuditStatus);
        }
        // 与客户关系
        WorkOrderContactRelation workOrderContactRelation = WorkOrderContactRelation.getByCode(plcWorkOrder.getContactRelation());
        if (Objects.nonNull(workOrderContactRelation)) {
            workOrderDetailVO.setContactRelationDesc(workOrderContactRelation.getDesc());
        }
    }

    /**
     * handleRecord2WorkOrderHandleRecordVO
     *
     * @param plcWorkOrderHandleRecord plcWorkOrderHandleRecord
     * @return WorkOrderHandleRecordVO
     */
    @Mapping(target = "handleTime", source = "createdAt")
    WorkOrderHandleRecordVO handleRecord2WorkOrderHandleRecordVO(PlcWorkOrderHandleRecord plcWorkOrderHandleRecord);

    /**
     * handleRecord2WorkOrderHandleRecordVOAfter
     *
     * @param plcWorkOrderHandleRecord plcWorkOrderHandleRecord
     * @param workOrderHandleRecordVO  workOrderHandleRecordVO
     */
    @AfterMapping
    default void handleRecord2WorkOrderHandleRecordVOAfter(PlcWorkOrderHandleRecord plcWorkOrderHandleRecord,
                                                           @MappingTarget WorkOrderHandleRecordVO workOrderHandleRecordVO) {
        // 处理类型
        String workOrderHandleType = WorkOrderHandleType.findType(workOrderHandleRecordVO.getHandleType());
        if (StringUtils.isNotBlank(workOrderHandleType)) {
            workOrderHandleRecordVO.setHandleTypeDesc(workOrderHandleType);
        }
    }

    /**
     * toPlcWorkOrder
     *
     * @param req req
     * @return PlcWorkOrder
     */
    @Mapping(target = "createdBy", source = "promoter")
    @Mapping(target = "isUrgent", ignore = true)
    PlcWorkOrder toPlcWorkOrder(WorkOrderCreateReq req);

    /**
     * toPlcWorkOrderComplaintDeal
     *
     * @param req req
     * @return PlcWorkOrderComplaintDeal
     */
    @Mapping(target = "collectionStage", source = "caseAttributionType")
    PlcWorkOrderComplaintDeal toPlcWorkOrderComplaintDeal(WorkOrderCreateReq req);

    /**
     * toPlcWorkOrderComplaintDeal
     *
     * @param req req
     * @return PlcWorkOrderComplaintDeal
     */
    PlcWorkOrderComplaintDeal toPlcWorkOrderComplaintDeal(WorkOrderHandleReq req);

    /**
     * toPlcWorkOrderComplaintFileUpload
     *
     * @param req req
     * @return PlcWorkOrderComplaintFileUpload
     */
    PlcWorkOrderComplaintFileUpload toPlcWorkOrderComplaintFileUpload(WorkOrderCreateReq req);

    /**
     * toComplaintDealVO
     * @param  plcWorkOrderComplaintDeal plcWorkOrderComplaintDeal
     * @return ComplaintDealVO
     */
    ComplaintDealVO toComplaintDealVO(PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal);

    /**
     * toPlancWorkOrderResp
     * @param workOrderDetailVO WorkOrderDetailVO
     * @return WorkOrderQueryWorkOrderResp
     */
    @Mapping(target = "custNo", source = "caseNumber")
    @Mapping(target = "orderStatus", source = "orderStatusDesc")
    @Mapping(target = "auditResult", source = "auditStatusDesc")
    @Mapping(target = "orderType", ignore = true)
    @Mapping(target = "auditStatus", ignore = true)
    @Mapping(target = "stopType", ignore = true)
    WorkOrderQueryWorkOrderResp toPlancWorkOrderResp(WorkOrderDetailVO workOrderDetailVO);

    /**
     * toPlancWorkOrderRespAfter
     * @param workOrderDetailVO workOrderDetailVO
     * @param resp resp
     */
    @AfterMapping
    default void toPlancWorkOrderRespAfter(WorkOrderDetailVO workOrderDetailVO,
                                                           @MappingTarget WorkOrderQueryWorkOrderResp resp) {
        // 处理类型
        String orderType = workOrderDetailVO.getOrderType();
        if (StringUtils.isNotBlank(orderType)) {
            WorkOrderType workOrderType = WorkOrderType.getByCode(orderType);
            if (Objects.nonNull(workOrderType)) {
                resp.setOrderType(workOrderType);
            }
        }
        String auditStatus = workOrderDetailVO.getAuditStatus();
        if (StringUtils.isNotBlank(auditStatus)) {
            WorkOrderAuditStatus workOrderAuditStatus = WorkOrderAuditStatus.getByCode(auditStatus);
            if (Objects.nonNull(workOrderAuditStatus)) {
                resp.setAuditStatus(workOrderAuditStatus);
            }
        }
        String stopType = workOrderDetailVO.getStopType();
        if (StringUtils.isNotBlank(stopType)) {
            WorkOrderStopType workOrderStopType = WorkOrderStopType.findType(stopType);
            if (Objects.nonNull(workOrderStopType)) {
                resp.setStopType(workOrderStopType);
            }
        }
    }

    /**
     * toWorkOrderHandleRecordResp
     * @param workOrderHandleRecordVOList workOrderHandleRecordVOList
     * @return List<WorkOrderHandleRecordResp>
     */
    @Mapping(target = "handleTypeName", source = "handleTypeDesc")
    @Mapping(target = "handleType", ignore = true)
    List<WorkOrderHandleRecordResp> toWorkOrderHandleRecordResp(List<WorkOrderHandleRecordVO> workOrderHandleRecordVOList);

    /**
     * toPlancWorkOrderRespAfter
     * @param vo vo
     * @param resp resp
     */
    @AfterMapping
    default void toPlancWorkOrderRespAfter(WorkOrderHandleRecordVO vo,
                                           @MappingTarget WorkOrderHandleRecordResp resp) {
        // 处理类型
        String handleType = vo.getHandleType();
        if (StringUtils.isNotBlank(handleType)) {
            WorkOrderHandleType workOrderType = WorkOrderHandleType.getByCode(handleType);
            if (Objects.nonNull(workOrderType)) {
                resp.setHandleType(workOrderType);
            }
        }
    }
}
