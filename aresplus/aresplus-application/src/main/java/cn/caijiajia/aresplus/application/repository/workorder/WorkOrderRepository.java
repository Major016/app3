package cn.caijiajia.aresplus.application.repository.workorder;

import cn.caijiajia.aresplus.application.service.workOrder.AbstractWorkOrderHandler;
import cn.caijiajia.aresplus.application.service.workOrder.impl.ComplaintFileUploadHandler;
import cn.caijiajia.aresplus.dto.enums.WorkOrderHandleType;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCollectionFileInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderHandleRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCollectionFileInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * WorkOrderRepository
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WorkOrderRepository {
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private ComplaintFileUploadHandler complaintFileUploadHandler;
    @Resource
    private PlcWorkOrderHandleRecordMapper plcWorkOrderHandleRecordMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

    /**
     * 保存工单
     *
     * @param req                         req
     * @param plcWorkOrder                工单
     * @param plcCollectionFileInfoIdList 文件Id
     * @param mainWorkOrderHandler        工单实现
     * @param complaintFileUpload         投诉材料上传工单
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveWorkOrder(WorkOrderCreateReq req,
                              PlcWorkOrder plcWorkOrder,
                              List<Long> plcCollectionFileInfoIdList,
                              AbstractWorkOrderHandler mainWorkOrderHandler,
                              PlcWorkOrder complaintFileUpload) {
        // 工单
        plcWorkOrderMapper.saveByHints(plcWorkOrder, new Hints<>().ignoreNullValue(true));
        // 查询最新数据
        plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(plcWorkOrder.getBpmNo());
        Long id = plcWorkOrder.getId();
        // 保存扩展信息
        mainWorkOrderHandler.saveExtra(req, plcWorkOrder);
        // 关联文件
        if (CollectionUtils.isNotEmpty(plcCollectionFileInfoIdList)) {
            plcCollectionFileInfoMapper.updateUnionIdByIdList(id, plcCollectionFileInfoIdList);
        }
        // 投诉材料上传工单
        if (complaintFileUpload != null) {
            plcWorkOrderMapper.saveByHints(complaintFileUpload, new Hints<>().ignoreNullValue(true));
            // 查询最新数据
            complaintFileUpload = plcWorkOrderMapper.selectByBpmNo(complaintFileUpload.getBpmNo());
            complaintFileUploadHandler.saveExtra(req, complaintFileUpload);
            //保存文件
            List<PlcCollectionFileInfo> mainFileList  = plcCollectionFileInfoMapper.findByUnionId(id);
            if(CollectionUtils.isNotEmpty(mainFileList)){
                PlcCollectionFileInfo complatintFile=null;
                for (PlcCollectionFileInfo plcCollectionFileInfo : mainFileList) {
                    complatintFile = new PlcCollectionFileInfo();
                    complatintFile.setUnionId(complaintFileUpload.getId());
                    complatintFile.setFileName(plcCollectionFileInfo.getFileName());
                    complatintFile.setFilePath(plcCollectionFileInfo.getFilePath());
                    complatintFile.setCategory(plcCollectionFileInfo.getCategory());
                    complatintFile.setStatus(plcCollectionFileInfo.getStatus());
                    complatintFile.setFileSource(plcCollectionFileInfo.getFileSource());
                    complatintFile.setBucketName(plcCollectionFileInfo.getBucketName());
                    plcCollectionFileInfoMapper.insertSelective(complatintFile);

                }
            }
        }
    }

    /**
     * 查询最后一个工单流水
     *
     * @param bpmNo          bpmNo
     * @param handleType     handleType
     * @param contactResults contactResults
     */
    public PlcWorkOrderHandleRecord selectLatestWorkOrderHandleRecord(String bpmNo, String handleType, List<String> contactResults) {
        if (StringUtils.isAnyEmpty(bpmNo, handleType)) {
            return null;
        }
        if (CollectionUtils.isEmpty(contactResults)) {
            return null;
        }
        // 处理记录
        return plcWorkOrderHandleRecordMapper.selectLatestByParam(bpmNo, handleType, contactResults);
    }

    /**
     * 查询最后一个工单流水
     *
     * @param bpmNo bpmNo
     * @return PlcWorkOrderHandleRecord
     */
    public PlcWorkOrderHandleRecord selectLatestWorkOrderHandleRecordByHandleOrder(String bpmNo) {
        // 处理记录
        List<String> contactResults = Arrays.asList(WorkOrderHandleType.HANDLE_ORDER.getContractResult(),
                WorkOrderHandleType.REPLY_APPLY.getContractResult(),
                WorkOrderHandleType.CANCEL_WORKER_ORDER.getContractResult());
        String handleType = WorkOrderHandleType.HANDLE_ORDER.getCode();
        // 处理记录
        return plcWorkOrderHandleRecordMapper.selectLatestByParam(bpmNo, handleType, contactResults);
    }

}
