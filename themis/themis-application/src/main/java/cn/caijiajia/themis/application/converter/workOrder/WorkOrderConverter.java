package cn.caijiajia.themis.application.converter.workOrder;

import cn.caijiajia.themis.dto.req.workOrder.*;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderSensitiveDetailVO;
import org.mapstruct.*;

import java.util.List;

/**
 * WorkOrderConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkOrderConverter {

    /**
     * toWorkOrderListReq
     *
     * @param req req
     * @return WorkOrderListReq
     */
    @Mapping(target = "size", source = "pageSize")
    @Mapping(target = "page", source = "pageNum")
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderListReq toWorkOrderListReq(WorkOrderListReq req);

    /**
     * toWorkOrderListVO
     *
     * @param workOrderListVOList workOrderListVOList
     * @return List<WorkOrderListVO>
     */
    List<WorkOrderListVO> toWorkOrderListVO(List<cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO> workOrderListVOList);


    /**
     * toWorkOrderListVO
     * @param workOrderListVOList workOrderListVOList
     * @return WorkOrderListVO
     */
    WorkOrderListVO voToWorkOrderListVO(cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO workOrderListVOList);
    /**
     * toWorkOrderListVOAfter
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toWorkOrderListVOAfter(cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO source, @MappingTarget WorkOrderListVO target) {
        target.setView(source.isView());
    }

    /**
     * toWorkOrderDetailReq
     *
     * @param req req
     * @return WorkOrderDetailReq
     */
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderDetailReq toWorkOrderDetailReq(WorkOrderDetailReq req);

    /**
     * toWorkOrderDetailVO
     *
     * @param workOrderDetailVO workOrderDetailVO
     * @return WorkOrderDetailVO
     */
    WorkOrderDetailVO toWorkOrderDetailVO(cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO workOrderDetailVO);

    /**
     * toWorkOrderSensitiveDetailReq
     *
     * @param req req
     * @return WorkOrderSensitiveDetailReq
     */
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderSensitiveDetailReq toWorkOrderSensitiveDetailReq(WorkOrderSensitiveDetailReq req);

    /**
     * toWorkOrderSensitiveDetailVO
     *
     * @param workOrderSensitiveDetailVO workOrderSensitiveDetailVO
     * @return WorkOrderSensitiveDetailVO
     */
    WorkOrderSensitiveDetailVO toWorkOrderSensitiveDetailVO(cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderSensitiveDetailVO workOrderSensitiveDetailVO);

    /**
     * toWorkOrderUpdaterUidReq
     *
     * @param req req
     * @return WorkOrderUpdaterUidReq
     */
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderUpdaterUidReq toWorkOrderUpdaterUidReq(WorkOrderUpdateUidReq req);

    /**
     * toWorkOrderHandleReq
     *
     * @param req req
     * @return WorkOrderHandleReq
     */
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq toWorkOrderHandleReq(WorkOrderHandleReq req);

    /**
     * toWorkOrderHandleListReq
     *
     * @param req req
     * @return WorkOrderHandleListReq
     */
    @Mapping(target = "size", source = "pageSize")
    @Mapping(target = "page", source = "pageNum")
    cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleListReq toWorkOrderHandleListReq(WorkOrderHandleListReq req);

    /**
     * toWorkOrderHandleRecordVO
     *
     * @param workOrderHandleRecordVOList workOrderHandleRecordVOList
     * @return List<WorkOrderHandleRecordVO>
     */
    List<WorkOrderHandleRecordVO> toWorkOrderHandleRecordVO(List<cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO> workOrderHandleRecordVOList);
}
