package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.common.utils.StringToLong;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.TurnRecord;
import cn.fintecher.fplms.service.model.response.AllTurnRecordResponse;
import cn.fintecher.fplms.service.model.response.TurnRecordResponse;
import cn.fintecher.fplms.service.model.request.AllTurnRecordRequest;
import cn.fintecher.fplms.service.model.request.TurnRecordRequest;
import cn.fintecher.fplms.service.repository.TurnRecordRepository;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author
 */
@Service("turnRecordService")
@Slf4j
public class TurnRecordService {

    @Autowired
    private TurnRecordRepository turnRecordRepository;

    @Autowired
    private ModelMapper modelMapper;


    /**
     * 保存案件流转记录
     * @param turnRecord
     * @return
     */
    public TurnRecord saveTurnRecord(TurnRecord turnRecord){
        turnRecordRepository.save(turnRecord);
        return turnRecord;
    }

    /**
     * 批量保存案件流转记录
     * @param turnRecordList
     * @return
     */
    public List<TurnRecord> saveTurnRecordList(List<TurnRecord> turnRecordList){
        return turnRecordRepository.saveAll(turnRecordList);
    }

    /**
     * 创建流转对象
     * @param caseInfoRecord    内催任务
     * @param caseType          案件类型
     * @param triggerAction     触发动作
     * @param operationInstruction  操作说明
     * @return
     */
    public TurnRecord makeTurnRecord(CaseInfoRecord caseInfoRecord, CaseType caseType,
                                     TriggerAction triggerAction, String operationInstruction){
        TurnRecord turnRecord = new TurnRecord();
        turnRecord.setId(StringToLong.covertStringToLong(UUID.randomUUID().toString()));
//        turnRecord.setCaseType(caseType==null?CaseType.valueOf(caseInfoRecord.getCollectionType().name()):caseType);
        turnRecord.setTriggerAction(triggerAction);
        CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
        turnRecord.setCaseInfo(caseInfo);
        turnRecord.setCaseNumber(caseInfo.getCaseNumber());
//        if(TriggerAction.BACK_C.equals(triggerAction)){
//            turnRecord.setCaseTurnTime(caseInfoRecord.getBankcDate());
//        }else{
//            turnRecord.setCaseTurnTime(new Date());
//        }
////        turnRecord.setOverduePeriod(caseInfo.getOverduePeriod().toString());
//        turnRecord.setOverdueDays(caseInfo.getOverdueDays());
//        turnRecord.setName(caseInfoRecord.getCurrentCollectorRealName()==null || "".equals(caseInfoRecord.getCurrentCollectorRealName())?
//                (caseInfoRecord.getDeptName()==null ||"".equals(caseInfoRecord.getDeptName()))?
//                        "- -":caseInfoRecord.getDeptName():caseInfoRecord.getCurrentCollectorRealName());
        if(TriggerAction.AUTOMATIC_DISTRIBUTE.equals(triggerAction)|| TriggerAction.AUTOMATIC_RECOVERY.equals(triggerAction)){
            turnRecord.setOperatorRealName("system");
        }else{
//            turnRecord.setOperatorRealName(caseInfoRecord.getOperatorRealName());
        }
        turnRecord.setOperationInstruction(operationInstruction);
        return turnRecord;
    }

    /**
     * 创建流转对象集合
     * @param caseInfoRecordList 内催任务
     * @param caseType          案件类型
     * @param triggerAction     触发动作
     * @param operationInstruction  操作说明
     * @return
     */
    public List<TurnRecord> makeTurnRecordList(List<CaseInfoRecord> caseInfoRecordList, CaseType caseType,
                                               TriggerAction triggerAction, String operationInstruction){
        List<TurnRecord> turnRecordList = new ArrayList<>();
        if(Objects.nonNull(caseInfoRecordList)){
            caseInfoRecordList.forEach(caseInfoRecord -> {turnRecordList.add(this.makeTurnRecord(caseInfoRecord, caseType, triggerAction, operationInstruction));});
//            caseInfoRecordList.stream().forEach(caseInfoRecord -> {
//                turnRecordList.add(this.makeTurnRecord(caseInfoRecord, caseType, triggerAction, operationInstruction));
//            });
        }
        return turnRecordList;
    }

    /**
     * 分页查询案件流转记录
     * @param pageable
     * @param request
     * @return
     */
    public Page<TurnRecordResponse> queryTurnRecordDetailPage(Pageable pageable, TurnRecordRequest request) {
        BooleanBuilder queryBuilder = request.generateQueryBuilder();
        Page<TurnRecord> search = turnRecordRepository.findAll(queryBuilder,pageable);
        Type type = new TypeToken<List<TurnRecordResponse>>() {
        }.getType();
        List<TurnRecordResponse> turnRecordResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(turnRecordResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     * 业务查询-案件流转查询
     * @param pageable
     * @param request
     * @return
     */
    public Page<AllTurnRecordResponse> findAllTurnRecord(Pageable pageable, AllTurnRecordRequest request) {
        BooleanBuilder queryBuilder = request.generateQueryBuilder();
        log.info("queryBuilder--{}", queryBuilder);
        Page<TurnRecord> search = turnRecordRepository.findAll(queryBuilder,pageable);
        Type type = new TypeToken<List<AllTurnRecordResponse>>() {
        }.getType();
        List<AllTurnRecordResponse> turnRecordResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(turnRecordResponses, search.getPageable(), search.getTotalElements());
    }

}
