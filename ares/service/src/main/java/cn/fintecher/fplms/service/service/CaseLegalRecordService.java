package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.LegalStage;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.CaseLegalRecordAddRequest;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordFileResponse;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordListResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseLegalRecordFileRepository;
import cn.fintecher.fplms.service.repository.CaseLegalRecordRepository;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 17:06 2021/2/27
 */
@Service("caseLegalRecordService")
public class CaseLegalRecordService {

    @Autowired
    private CaseLegalRecordRepository caseLegalRecordRepository;

    @Autowired
    private CaseLegalRecordFileRepository caseLegalRecordFileRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public Long addCaseLegalRecord(CaseLegalRecordAddRequest caseLegalRecordAddRequest, UserModel userModel) {
        CaseInfo caseInfo = null;
        Long result = null;
        Long caseId = caseLegalRecordAddRequest.getCaseId();
        Optional<CaseInfo> caseInfoRecordOptional = caseInfoRepository.findById(caseId);
        if(caseInfoRecordOptional.isPresent()){
            caseInfo = caseInfoRecordOptional.get();
        }
        if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.REGISTER)){
            CaseLegalRecord caseLegalRecord = new CaseLegalRecord();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecord);
            caseLegalRecord.setCaseInfo(caseInfo);
            caseLegalRecord.setIsRegister(CommonFlag.YES);
            caseLegalRecord.setIsOpen(CommonFlag.NO);
            caseLegalRecord.setIsExecute(CommonFlag.NO);
            caseLegalRecord.setIsClose(CommonFlag.NO);
            caseLegalRecord.setCreateTime(new Date());
            caseLegalRecord.setOperatorId(userModel.getUserId());
            caseLegalRecord.setOperatorCode(userModel.getUserCode());
            caseLegalRecord.setOperatorRealName(userModel.getRealName());
            caseLegalRecord.setTimeCreated(new Date());
            caseLegalRecordRepository.save(caseLegalRecord);
        }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.OPEN)){
            CaseLegalRecord caseLegalRecord = new CaseLegalRecord();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecord);
            caseLegalRecord.setCaseInfo(caseInfo);
            caseLegalRecord.setIsRegister(CommonFlag.NO);
            caseLegalRecord.setIsOpen(CommonFlag.YES);
            caseLegalRecord.setIsExecute(CommonFlag.NO);
            caseLegalRecord.setIsClose(CommonFlag.NO);
            caseLegalRecord.setCreateTime(new Date());
            caseLegalRecord.setOperatorId(userModel.getUserId());
            caseLegalRecord.setOperatorCode(userModel.getUserCode());
            caseLegalRecord.setOperatorRealName(userModel.getRealName());
            caseLegalRecord.setTimeCreated(new Date());
            caseLegalRecordRepository.save(caseLegalRecord);
        }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.EXECUTE)){
            CaseLegalRecord caseLegalRecord = new CaseLegalRecord();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecord);
            caseLegalRecord.setCaseInfo(caseInfo);
            caseLegalRecord.setIsRegister(CommonFlag.NO);
            caseLegalRecord.setIsOpen(CommonFlag.NO);
            caseLegalRecord.setIsExecute(CommonFlag.YES);
            caseLegalRecord.setIsClose(CommonFlag.NO);
            caseLegalRecord.setCreateTime(new Date());
            caseLegalRecord.setOperatorId(userModel.getUserId());
            caseLegalRecord.setOperatorCode(userModel.getUserCode());
            caseLegalRecord.setOperatorRealName(userModel.getRealName());
            caseLegalRecord.setTimeCreated(new Date());
            caseLegalRecordRepository.save(caseLegalRecord);
        }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.CLOSE)){
            CaseLegalRecord caseLegalRecord = new CaseLegalRecord();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecord);
            caseLegalRecord.setCaseInfo(caseInfo);
            caseLegalRecord.setIsRegister(CommonFlag.NO);
            caseLegalRecord.setIsOpen(CommonFlag.NO);
            caseLegalRecord.setIsExecute(CommonFlag.NO);
            caseLegalRecord.setIsClose(CommonFlag.YES);
            caseLegalRecord.setCreateTime(new Date());
            caseLegalRecord.setOperatorId(userModel.getUserId());
            caseLegalRecord.setOperatorCode(userModel.getUserCode());
            caseLegalRecord.setOperatorRealName(userModel.getRealName());
            caseLegalRecord.setTimeCreated(new Date());
            caseLegalRecordRepository.save(caseLegalRecord);
            result = caseLegalRecord.getId();
        }else{
            CaseLegalRecordFile caseLegalRecordFile = new CaseLegalRecordFile();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecordFile);
            if(Objects.nonNull(caseLegalRecordAddRequest.getCaseLegalRecordId())){
                Optional<CaseLegalRecord> caseLegalRecordOptional = caseLegalRecordRepository.findById(caseLegalRecordAddRequest.getCaseLegalRecordId());
                Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findById(caseLegalRecordAddRequest.getCaseId());
                if(caseLegalRecordOptional.isPresent()){
                    caseLegalRecordFile.setCaseLegalRecord(caseLegalRecordOptional.get());
                }
                if(caseInfoOptional.isPresent()){
                    caseLegalRecordFile.setCaseInfo(caseInfoOptional.get());
                }
            }
            caseLegalRecordFile.setCreateTime(new Date());
            caseLegalRecordFile.setOperatorId(userModel.getUserId());
            caseLegalRecordFile.setOperatorCode(userModel.getUserCode());
            caseLegalRecordFile.setOperatorRealName(userModel.getRealName());
            caseLegalRecordFile.setTimeCreated(new Date());
            caseLegalRecordFileRepository.save(caseLegalRecordFile);
        }
        return result;

    }

    public void editCaseLegalRecord(CaseLegalRecordAddRequest caseLegalRecordAddRequest, UserModel userModel) {
        if(Objects.nonNull(caseLegalRecordAddRequest.getCaseId())){
            Optional<CaseLegalRecord> caseLegalRecordOptional = caseLegalRecordRepository.findById(caseLegalRecordAddRequest.getCaseId());
            if (!caseLegalRecordOptional.isPresent()){
                return;
            }
            CaseLegalRecord caseLegalRecord = caseLegalRecordOptional.get();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecord);
            if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.REGISTER)){
                caseLegalRecord.setIsRegister(CommonFlag.YES);
                caseLegalRecord.setIsOpen(CommonFlag.NO);
                caseLegalRecord.setIsExecute(CommonFlag.NO);
                caseLegalRecord.setIsClose(CommonFlag.NO);
                caseLegalRecord.setTimeModified(new Date());
                caseLegalRecord.setOperatorId(userModel.getUserId());
                caseLegalRecord.setOperatorCode(userModel.getUserCode());
                caseLegalRecord.setOperatorRealName(userModel.getRealName());
                caseLegalRecordRepository.save(caseLegalRecord);

            }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.OPEN)){
                caseLegalRecord.setIsRegister(CommonFlag.NO);
                caseLegalRecord.setIsOpen(CommonFlag.YES);
                caseLegalRecord.setIsExecute(CommonFlag.NO);
                caseLegalRecord.setIsClose(CommonFlag.NO);
                caseLegalRecord.setTimeModified(new Date());
                caseLegalRecord.setOperatorId(userModel.getUserId());
                caseLegalRecord.setOperatorCode(userModel.getUserCode());
                caseLegalRecord.setOperatorRealName(userModel.getRealName());
                caseLegalRecordRepository.save(caseLegalRecord);
            }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.EXECUTE)){
                caseLegalRecord.setIsRegister(CommonFlag.NO);
                caseLegalRecord.setIsOpen(CommonFlag.NO);
                caseLegalRecord.setIsExecute(CommonFlag.YES);
                caseLegalRecord.setIsClose(CommonFlag.NO);
                caseLegalRecord.setTimeModified(new Date());
                caseLegalRecord.setOperatorId(userModel.getUserId());
                caseLegalRecord.setOperatorCode(userModel.getUserCode());
                caseLegalRecord.setOperatorRealName(userModel.getRealName());
                caseLegalRecordRepository.save(caseLegalRecord);
            }else if(caseLegalRecordAddRequest.getLegalStage().equals(LegalStage.CLOSE)){
                caseLegalRecord.setIsRegister(CommonFlag.NO);
                caseLegalRecord.setIsOpen(CommonFlag.NO);
                caseLegalRecord.setIsExecute(CommonFlag.NO);
                caseLegalRecord.setIsClose(CommonFlag.YES);
                caseLegalRecord.setTimeModified(new Date());
                caseLegalRecord.setOperatorId(userModel.getUserId());
                caseLegalRecord.setOperatorCode(userModel.getUserCode());
                caseLegalRecord.setOperatorRealName(userModel.getRealName());
                caseLegalRecordRepository.save(caseLegalRecord);
            }
        }
        if(Objects.nonNull(caseLegalRecordAddRequest.getCaseLegalRecordId())){
            Optional<CaseLegalRecordFile> caseLegalRecordFileOptional = caseLegalRecordFileRepository.findById(caseLegalRecordAddRequest.getCaseLegalRecordId());
            if (!caseLegalRecordFileOptional.isPresent()){
                return;
            }
            CaseLegalRecordFile caseLegalRecordFile = caseLegalRecordFileOptional.get();
            BeanUtils.copyProperties(caseLegalRecordAddRequest,caseLegalRecordFile);
            caseLegalRecordFile.setTimeModified(new Date());
            caseLegalRecordFile.setOperatorId(userModel.getUserId());
            caseLegalRecordFile.setOperatorCode(userModel.getUserCode());
            caseLegalRecordFile.setOperatorRealName(userModel.getRealName());
            caseLegalRecordFileRepository.save(caseLegalRecordFile);
        }
    }

    public CaseLegalRecordListResponse getCaseLegalRecordById(Long caseLegalRecordId){
        Optional<CaseLegalRecord> optional = caseLegalRecordRepository.findById(caseLegalRecordId);
        if(!optional.isPresent()){
            return null;
        }
        CaseLegalRecordListResponse caseLegalRecordListResponse = new CaseLegalRecordListResponse();
        CaseLegalRecord caseLegalRecord = optional.get();
        BeanUtils.copyProperties(caseLegalRecord,caseLegalRecordListResponse);
        caseLegalRecordListResponse.setCaseId(caseLegalRecord.getCaseInfo().getId());
        return caseLegalRecordListResponse;
    }

    public List<CaseLegalRecordFileResponse> getCaseLegalRecordFileById(Long caseLegalRecordId){
        Iterable<CaseLegalRecordFile> caseLegalRecordFileIterable = caseLegalRecordFileRepository.findAll(QCaseLegalRecordFile.caseLegalRecordFile.caseLegalRecord.id.eq(caseLegalRecordId));
        List<CaseLegalRecordFile> caseLegalRecordFileList = IterableUtils.toList(caseLegalRecordFileIterable);
        if(caseLegalRecordFileList.size()==0){
            return null;
        }
        List<CaseLegalRecordFileResponse> caseLegalRecordFileResponseList = new ArrayList<>();
        for(CaseLegalRecordFile caseLegalRecordFile:caseLegalRecordFileList){
            CaseLegalRecordFileResponse caseLegalRecordFileResponse = new CaseLegalRecordFileResponse();
            BeanUtils.copyProperties(caseLegalRecordFile,caseLegalRecordFileResponse);
            caseLegalRecordFileResponse.setCaseId(caseLegalRecordFile.getCaseInfo().getId());
            caseLegalRecordFileResponse.setCaseLegalRecordId(caseLegalRecordFile.getCaseLegalRecord().getId());
            caseLegalRecordFileResponseList.add(caseLegalRecordFileResponse);
        }

        return caseLegalRecordFileResponseList;
    }
}
