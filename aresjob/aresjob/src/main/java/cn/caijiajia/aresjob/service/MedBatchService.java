package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * The type Med batch service.
 */
@Service
@Slf4j
public class MedBatchService {

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Autowired
    private MedCaseInfoMapper medCaseInfoMapper;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Autowired
    private PlcPersonalContactMapper plcPersonalContactMapper;

    /**
     * Batch insert case info.
     *
     * @param plcCaseInfoBatchInsertList    the plc case info batch insert list
     * @param plcCaseInfoExtBatchInsertList the plc case info ext batch insert list
     * @param medCaseInfoBatchInsertList    the med case info batch insert list
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchInsertCaseInfo(List<PlcCaseInfo> plcCaseInfoBatchInsertList, List<PlcCaseInfoExt> plcCaseInfoExtBatchInsertList, List<MedCaseInfo> medCaseInfoBatchInsertList){
        if(!CollectionUtils.isEmpty(plcCaseInfoBatchInsertList)){
            plcCaseInfoMapper.medBatchInsert(plcCaseInfoBatchInsertList);
        }
        if(!CollectionUtils.isEmpty(plcCaseInfoExtBatchInsertList)){
            plcCaseInfoExtMapper.medBatchInsert(plcCaseInfoExtBatchInsertList);
        }
        if(!CollectionUtils.isEmpty(medCaseInfoBatchInsertList)){
            medCaseInfoMapper.medBatchInsert(medCaseInfoBatchInsertList);
        }

    }

    /**
     * Batch update case info.
     *
     * @param plcCaseInfoBatchUpdateList the plc case info batch update list
     */
    public void batchUpdateCaseInfo(List<PlcCaseInfo> plcCaseInfoBatchUpdateList){
        if(!CollectionUtils.isEmpty(plcCaseInfoBatchUpdateList)){
            plcCaseInfoMapper.medBatchUpdate(plcCaseInfoBatchUpdateList);
        }

    }

    /**
     * Batch insert case info record.
     *
     * @param plcCaseInfoRecordBatchInsertList the plc case info record batch insert list
     * @param plcCaseTurnRecordBatchInsertList the plc case turn record batch insert list
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchInsertCaseInfoRecord(List<PlcCaseInfoRecord> plcCaseInfoRecordBatchInsertList,List<PlcCaseTurnRecord> plcCaseTurnRecordBatchInsertList){
        if(!CollectionUtils.isEmpty(plcCaseInfoRecordBatchInsertList)){
            plcCaseInfoRecordMapper.medBatchInsert(plcCaseInfoRecordBatchInsertList);
        }
        if(!CollectionUtils.isEmpty(plcCaseTurnRecordBatchInsertList)){
            plcCaseTurnRecordMapper.batchInsert(plcCaseTurnRecordBatchInsertList);
        }
    }

    /**
     * Batch update case info record.
     *
     * @param plcCaseInfoRecordBatchUpdateList the plc case info record batch update list
     */
    public void batchUpdateCaseInfoRecord(List<PlcCaseInfoRecord> plcCaseInfoRecordBatchUpdateList){
        if(!CollectionUtils.isEmpty(plcCaseInfoRecordBatchUpdateList)){
            plcCaseInfoRecordMapper.medBatchUpdate(plcCaseInfoRecordBatchUpdateList);
        }

    }

    /**
     * Batch insert loan info.
     *
     * @param plcLoanInfoBatchInsertList the plc loan info batch insert list
     */
    public void batchInsertLoanInfo(List<PlcLoanInfo> plcLoanInfoBatchInsertList){
        if(!CollectionUtils.isEmpty(plcLoanInfoBatchInsertList)){
            plcLoanInfoMapper.medBatchInsert(plcLoanInfoBatchInsertList);
        }
    }

    /**
     * Batch update loan info.
     *
     * @param plcLoanInfoBatchUpdateList the plc loan info batch update list
     */
    public void batchUpdateLoanInfo(List<PlcLoanInfo> plcLoanInfoBatchUpdateList){
        if(!CollectionUtils.isEmpty(plcLoanInfoBatchUpdateList)){
            plcLoanInfoMapper.medBatchUpdate(plcLoanInfoBatchUpdateList);
        }
    }

    /**
     * Batch insert personal contact.
     *
     * @param plcPersonalContactBatchInsertList the plc personal contact batch insert list
     */
    public void batchInsertPersonalContact(List<PlcPersonalContact> plcPersonalContactBatchInsertList){
        if(!CollectionUtils.isEmpty(plcPersonalContactBatchInsertList)){
            plcPersonalContactMapper.medBatchInsert(plcPersonalContactBatchInsertList);
        }

    }

    /**
     * Batch update personal contact.
     *
     * @param plcPersonalContactBatchUpdateList the plc personal contact batch update list
     */
    public void batchUpdatePersonalContact(List<PlcPersonalContact> plcPersonalContactBatchUpdateList){
        if(!CollectionUtils.isEmpty(plcPersonalContactBatchUpdateList)){
            plcPersonalContactMapper.medBatchUpdate(plcPersonalContactBatchUpdateList);
        }
    }

}
