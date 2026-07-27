package cn.caijiajia.collectioncore.repository;


import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.QualityBpmStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.QualityOrderStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderFlowRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderFlowRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @description: 质检违规项仓储
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-03-07 17:21
 **/
@Slf4j
@Repository
public class QualityOrderFlowBoRepository {

    @Resource
    private QualityOrderFlowRecordMapper qualityOrderFlowRecordMapper;
    @Resource
    private QualityOrderInfoMapper qualityOrderInfoMapper;
    @Autowired
    private Configs configs;


    public void saveBpmQualityOrderFlowInfo(ProcessInstanceResp instanceResp, QualityOrderInfo dbOrderInfo) {
        String orderNo = dbOrderInfo.getQualityOrderNo();
        // 是否已存在流程实例
        Condition<QualityOrderFlowRecord> flowCondition = new Condition<>(QualityOrderFlowRecord.class);
        flowCondition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, orderNo);
        QualityOrderFlowRecord flowRecordDb = qualityOrderFlowRecordMapper.findOne(flowCondition);
        if (flowRecordDb != null){
            log.warn("保存质检单[{}]的流程信息时已存在BPM实例:{}", orderNo, JSON.toJSONString(flowRecordDb));
        }
        // 保存流程实例信息
        QualityOrderFlowRecord flowRecord = QualityOrderFlowRecord.builder()
                .bpmApproveStatus(QualityBpmStatusEnum.APPROVING.name())
                .bpmOrderNo(instanceResp.getOrderNo())
                .qualityOrderNo(orderNo)
                .bpmProcessName(instanceResp.getName())
                .bpmInstanceNo(instanceResp.getId())
                .bpmStaffIds(instanceResp.getStartUserId())
//                .bpmStaffNames()
                .qualityDetailUrl(configs.getQualityOrderDetailUrlPrefix() + orderNo)
                .build();
        int flows = qualityOrderFlowRecordMapper.save(flowRecord);
        QualityOrderInfo updateOrderInfo = QualityOrderInfo.builder()
                .bpmOrderNo(instanceResp.getOrderNo())
                .qualityOrderStatus(QualityOrderStatus.PROCESSING.name())
                .build();
        Condition<QualityOrderInfo> ordCondition = new Condition<>(QualityOrderInfo.class);
        ordCondition.and().andEqual(QualityOrderInfo::getQualityOrderNo, orderNo);
        if (flows > 0) {
            qualityOrderInfoMapper.update(updateOrderInfo, ordCondition);
        }
    }
}
