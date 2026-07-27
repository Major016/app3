package cn.caijiajia.collection.service;


import cn.caijiajia.collection.domain.QualityInspectionDtl;
import cn.caijiajia.collection.domain.QualityInspectionMain;
import cn.caijiajia.collection.domain.QualityInspectionMainExample;
import cn.caijiajia.collection.dto.QualityInspectionDtlDTO;
import cn.caijiajia.collection.dto.QualityInspectionMainDTO;
import cn.caijiajia.collection.dto.QualityInspectionReq;
import cn.caijiajia.collection.mapper.QualityInspectionDtlMapper;
import cn.caijiajia.collection.mapper.QualityInspectionMainMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.common.constant.DistributedLockConstant.*;
import static cn.caijiajia.collection.common.constant.ErrorResponseConstants.*;

@Service
@Slf4j
public class QualityInspectionService {

    @Autowired
    private QualityInspectionMainMapper qualityInspectionMainMapper;

    @Autowired
    private QualityInspectionDtlMapper qualityInspectionDtlMapper;

    @Resource
    private DistributedLock distributedLock;


    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0", propagation = Propagation.REQUIRES_NEW)
    public void save(String supplierCode, QualityInspectionReq qualityInspectionReq) {
        distributedLock.lock(QUALITY_INSPECTION_LOCK+supplierCode+qualityInspectionReq.getQualityInspectionMainDTO().getSourceId());
        try {
            // 参数校验
            checkParam(supplierCode,qualityInspectionReq);
            // 密等操作
            QualityInspectionMainDTO qualityInspectionMainDTO = qualityInspectionReq.getQualityInspectionMainDTO();
            QualityInspectionMainExample qualityInspectionMainExample = new QualityInspectionMainExample();
            qualityInspectionMainExample.createCriteria().andSupplierCodeEqualTo(supplierCode).andSourceIdEqualTo(qualityInspectionMainDTO.getSourceId());
            List<QualityInspectionMain> qualityInspectionMainList = qualityInspectionMainMapper.selectByExample(qualityInspectionMainExample);
            if (CollectionUtil.isNotEmpty(qualityInspectionMainList)) {
                log.warn("催记主体信息已存在");
                return;
            }
            // 插入数据库
            QualityInspectionMain qualityInspectionMain = buildQualityInspectionMain(supplierCode, qualityInspectionMainDTO);
            qualityInspectionMainMapper.insertSelective(qualityInspectionMain);
            if(!CollectionUtils.isEmpty(qualityInspectionReq.getQualityInspectionDtlDTOList())){
                List<QualityInspectionDtl> qualityInspectionDtlList = new ArrayList<>();
                for (QualityInspectionDtlDTO qualityInspectionDtlDTO : qualityInspectionReq.getQualityInspectionDtlDTOList()) {
                    QualityInspectionDtl qualityInspectionDtl = new QualityInspectionDtl();
                    qualityInspectionDtl.setQualifiedId(qualityInspectionMain.getId());
                    qualityInspectionDtl.setSourceId(qualityInspectionDtlDTO.getSourceId());
                    qualityInspectionDtl.setEntitiesType(qualityInspectionDtlDTO.getEntitieType());
                    qualityInspectionDtl.setEvidence(qualityInspectionDtlDTO.getEvidence());
                    qualityInspectionDtl.setName(qualityInspectionDtlDTO.getName());
                    qualityInspectionDtl.setScore(qualityInspectionDtlDTO.getScore());
                    qualityInspectionDtl.setScoreTime(DateUtils.getExecuteDate(qualityInspectionDtlDTO.getScoreTime(), DateUtils.YMDHMSS_FORMATTER2));
                    qualityInspectionDtl.setTarget(qualityInspectionDtlDTO.getTarget());
                    qualityInspectionDtl.setType(qualityInspectionDtlDTO.getType());
                    qualityInspectionDtlList.add(qualityInspectionDtl);
                }
                qualityInspectionDtlMapper.batchInsert(qualityInspectionDtlList);
            }
            log.info("催记回传保存成功");
        } finally {
            distributedLock.unlock(QUALITY_INSPECTION_LOCK+supplierCode+qualityInspectionReq.getQualityInspectionMainDTO().getSourceId());
        }
    }


    /**
     * 参数校验
     * @param supplierCode
     * @param qualityInspectionReq
     */
    private void checkParam(String supplierCode, QualityInspectionReq qualityInspectionReq){
        if (StringUtils.isBlank(supplierCode) || qualityInspectionReq == null || qualityInspectionReq.getQualityInspectionMainDTO() == null) {
            log.warn("无效的参数！");
            return;
        }
        if(!CollectionUtils.isEmpty(qualityInspectionReq.getQualityInspectionDtlDTOList())){

            List<String> sourceIds = qualityInspectionReq.getQualityInspectionDtlDTOList()
                    .stream()
                    .map(QualityInspectionDtlDTO::getSourceId)
                    .filter(e->!qualityInspectionReq.getQualityInspectionMainDTO().getSourceId().equals(e))
                    .collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(sourceIds)){
                log.warn("质检结果主体和质检明细列表中的sourceId不一致");
                throw new CjjClientException(QUALITY_INSPECTION_SOURCE_ID_NOT_EQUAL_CODE,QUALITY_INSPECTION_SOURCE_ID_NOT_EQUAL_MSG);
            }
        }
    }

    /**
     * 构建质检主体
     * @param supplierCode
     * @param qualityInspectionMainDTO
     * @return
     */
    private QualityInspectionMain buildQualityInspectionMain(String supplierCode,QualityInspectionMainDTO qualityInspectionMainDTO){
        QualityInspectionMain qualityInspectionMain = new QualityInspectionMain();
        qualityInspectionMain.setSupplierCode(supplierCode);
        qualityInspectionMain.setSourceId(qualityInspectionMainDTO.getSourceId());
        qualityInspectionMain.setLength(qualityInspectionMainDTO.getLength());
        qualityInspectionMain.setStartTime(DateUtils.getExecuteDate(qualityInspectionMainDTO.getStartTime(), DateUtils.YMDHMSS_FORMATTER2));
        qualityInspectionMain.setCusNo(qualityInspectionMainDTO.getCusNo());
        qualityInspectionMain.setNotesText(qualityInspectionMainDTO.getNotesText());
        qualityInspectionMain.setNotesTime(DateUtils.getExecuteDate(qualityInspectionMainDTO.getNotesTime(), DateUtils.YMDHMSS_FORMATTER2));
        qualityInspectionMain.setQualified(String.valueOf(qualityInspectionMainDTO.getQualified()));
        qualityInspectionMain.setScore(qualityInspectionMainDTO.getScore());
        qualityInspectionMain.setStaffId(qualityInspectionMainDTO.getStaffId());
        qualityInspectionMain.setStaffName(qualityInspectionMainDTO.getStaffName());
        qualityInspectionMain.setVerified(String.valueOf(qualityInspectionMainDTO.getVerified()));
        qualityInspectionMain.setVerifiedStaffId(qualityInspectionMainDTO.getVerifiedStaffId());
        qualityInspectionMain.setVerifiedStaffName(qualityInspectionMainDTO.getVerifiedStaffName());
        qualityInspectionMain.setVerifiedTime(DateUtils.getExecuteDate(qualityInspectionMainDTO.getVerifiedtime(), DateUtils.YMDHMSS_FORMATTER2));
        qualityInspectionMain.setVerifiedLink(qualityInspectionMainDTO.getVerifiedLink());
        return qualityInspectionMain;
    }

}