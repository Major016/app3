package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.converter.CaseTurnRecordConverter;
import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.synthesize.CaseTurnRecordVo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.TurnGoal;
import cn.caijiajia.aresplus.dto.enums.TurnProperty;
import cn.caijiajia.aresplus.dto.enums.TurnType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseTurnHistoryRequest;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedCaseChangeListRequest;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseTurnHistoryResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CaseTurnRecordService {
    @Resource
    private PlcCaseTurnRecordHistoryMapper plcCaseTurnRecordHistoryMapper;
    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Resource
    private ConstantConfigService constantConfigService;
    @Resource
    private CaseTurnRecordConverter caseTurnRecordConverter;

    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private MedCaseInfoMapper medCaseInfoMapper;

    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;

    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    public PageResponse<CaseTurnHistoryResponse> getCaseTurnHistory(CaseTurnHistoryRequest request, UserModel userModel) {
        Date createdAtMin = request.getCreatedAtMin();
        Date createdAtMax = request.getCreatedAtMax();
        String caseNumber = request.getCaseNumber();
        String turnProperty = request.getTurnProperty();
        // 案件详情下历史记录，案件号必填
        if (StringUtils.isBlank(caseNumber)) {
            return PageResponse.empty();
        }
        Page<PlcCaseTurnRecordHistory> page;
        List<CaseTurnRecordVo> caseTurnRecordHistoryList = null;
        Date partitionDate = DateUtils.addDays(DateUtils.currentDay(),-100);
        page = PageHelper.startPage(request.getPage(), request.getSize());
        if(Objects.nonNull(createdAtMin) && createdAtMin.before(partitionDate)){
            //查询历史数据  plcCaseTurnRecordHistory
            caseTurnRecordHistoryList = plcCaseTurnRecordHistoryMapper.getTurnHistoryByCase(caseNumber, turnProperty, createdAtMin, createdAtMax, partitionDate);
        }else {
            //查询plcCaseTurnRecord
            caseTurnRecordHistoryList = plcCaseTurnRecordMapper.getCaseTurnHistory(caseNumber, turnProperty, createdAtMin, createdAtMax, partitionDate);
        }
        if (CollectionUtils.isEmpty(caseTurnRecordHistoryList)) {
            return PageResponse.empty();
        }
        // 转换为响应集合
        List<CaseTurnHistoryResponse> caseTurnHistoryResponse = caseTurnRecordConverter.toCaseTurnHistoryResponseList(caseTurnRecordHistoryList);
        caseTurnHistoryResponse.forEach(res -> {
            Optional<QueueRuleCodeVo> queueName = constantConfigService.getQueueRuleCodeByRule(res.getRuleCode());
            if (queueName.isPresent()) {
                res.setQueueName(queueName.get().getQueueName());
            }
        });
        return PageResponse.of(caseTurnHistoryResponse, page.getTotal(), page.getPages());
    }

    /**
     * 批量案件发生换手
     * @param request request
     */
    @Transactional(rollbackFor = Exception.class)
    public void medCaseChange(MedCaseChangeListRequest request) {
        //先判断request是否为空或者request中的list是否为空
        if (Objects.isNull(request) || CollectionUtils.isEmpty(request.getReqList())) {
            log.info("批量案件发生换手请求参数为空。");
            return;
        }

        //需要修改或者新增的数据
        List<CaseInfo> caseInfoList = new ArrayList<>();
        List<MedCaseInfo> medCaseInfoList = new ArrayList<>();
        List<CaseInfoRecord> insertCaseInfoRecordList = new ArrayList<>();
        List<CaseInfoRecord> updateCaseInfoRecordList = new ArrayList<>();
        List<CaseTurnRecord> caseTurnRecordList = new ArrayList<>();

        //把req中的medNo全部取出变成list
        List<String> medNoList = request.getReqList().stream().map(MedCaseChangeListRequest.MedCaseChangeReq::getMedNo).collect(Collectors.toList());

        List<MedCaseInfo> medCaseInfos1 = medCaseInfoMapper.selectCaseNumberAndIdByMedNos(medNoList);
        //把medCaseInfos1转换成medNo为key，caseNUmber为value的map
        Map<String, String> medNoCaseNumberMap = medCaseInfos1.stream().collect(Collectors.toMap(MedCaseInfo::getMedNo, MedCaseInfo::getCaseNumber));

        //遍历request中的list
        for (MedCaseChangeListRequest.MedCaseChangeReq req : request.getReqList()) {
            //先根据ruleCode获取规则码全部信息
            String ruleCode = req.getRuleCode();
            List<PlcRuleCode> byRuleCodeList = plcRuleCodeMapper.findByRuleCodeList(Collections.singletonList(ruleCode));
            if (CollectionUtils.isEmpty(byRuleCodeList)) {
                log.info("批量案件发生换手请求参数中的ruleCode获取不到对应的规则码。req:{}", req);
                continue;
            }
            //根据caseNumber获取caseInfo
            String caseNumber = medNoCaseNumberMap.get(req.getMedNo());
            if (StringUtils.isBlank(caseNumber)) {
                log.info("批量案件发生换手请求参数中的medNo获取不到对应的caseNumber。req:{}", req);
                continue;
            }
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (Objects.isNull(caseInfo)) {
                log.info("批量案件发生换手请求参数中的caseNumber获取不到对应的案件信息。req:{}", req);
                continue;
            }
            //根据caseNUmber获取medCaseInfo表中数据
            List<MedCaseInfo> medCaseInfos = medCaseInfoMapper.selectCaseNumberAndIdByMedNos(Collections.singletonList(req.getMedNo()));
            if (CollectionUtils.isEmpty(medCaseInfos)) {
                log.info("批量案件发生换手请求参数中的caseNumber获取不到对应的med案件信息。req:{}", req);
                continue;
            }
            MedCaseInfo medCaseInfo = medCaseInfos.get(0);
            PlcRuleCode plcRuleCode = byRuleCodeList.get(0);
            //有了规则码信息，构建案件信息
            buildCaseInfo(caseInfo, req.getAllotStatus());
            caseInfoList.add(caseInfo);
            //构建medcase的数据
            buildMedCaseInfo(medCaseInfo, req);
            medCaseInfoList.add(medCaseInfo);
            //构建caseInfoRecord数据
            CaseInfoRecord caseInfoRecord = buildCaseInfoRecord(caseInfo, plcRuleCode, req);
            //判断是否存在CaseInfoRecord，存在就修改，不在就新增
            if (Objects.nonNull(plcCaseInfoRecordMapper.findByCaseNumber(caseInfo.getCaseNumber()))) {
                updateCaseInfoRecordList.add(caseInfoRecord);
            } else {
                insertCaseInfoRecordList.add(caseInfoRecord);
            }
            //然后再构建流水，判断是转出还是转入
            if(Objects.nonNull(req.getOldMedOperatorId())){
                //说明是需要转出
                caseTurnRecordList.add(shiftOutCaseTurnRecord(caseInfoRecord, req));
            }
            //转入逻辑
           caseTurnRecordList.add(buildCaseTurnRecord(caseInfoRecord, req));
        }
        //先判断caseInfoList是否有数据
        if (caseInfoList.isEmpty()) {
            log.info("该次请求没有符合的数据 data{}。", request);
            return;
        }
        //全部构建后，批量保存
        log.info("批量案件发生换手开始保存数据。 caseInfoList:{}", caseInfoList);
        plcCaseInfoMapper.batchUpdateAllotStatus(caseInfoList);
        log.info("批量案件发生换手开始保存数据。 medCaseInfoList:{}", medCaseInfoList);
        medCaseInfoMapper.batchUpdateMedOperatorIdWithId(medCaseInfoList);
        if(!updateCaseInfoRecordList.isEmpty()){
            log.info("批量案件发生换手开始保存数据。 updateCaseInfoRecordList:{}", updateCaseInfoRecordList);
            plcCaseInfoRecordMapper.batchUpdateMajor(updateCaseInfoRecordList);
        }
        if(!insertCaseInfoRecordList.isEmpty()){
            log.info("批量案件发生换手开始保存数据。 insertCaseInfoRecordList:{}", insertCaseInfoRecordList);
            plcCaseInfoRecordMapper.saveAll(insertCaseInfoRecordList);
        }
        log.info("批量案件发生换手开始保存数据。 caseTurnRecordList:{}", caseTurnRecordList);
        plcCaseTurnRecordMapper.saveAll(caseTurnRecordList);
    }

    /**
     * 转入案件
     * @param caseInfoRecord caseInfoRecord
     * @param req           req
     * @return              CaseTurnRecord
     */
    private CaseTurnRecord buildCaseTurnRecord(CaseInfoRecord caseInfoRecord, MedCaseChangeListRequest.MedCaseChangeReq req) {
        Date now = new Date();
        String ruleCode = caseInfoRecord.getRuleCode();
        String caseNumber = caseInfoRecord.getCaseNumber();
        Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
        String turnProperty = TurnProperty.MAJOR.toString();
        // 分案记录
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseNumber);
        //流转动作
        caseTurnRecord.setTurnType(TurnType.MANUAL.toString());
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO.toString());
        //流转属性
        caseTurnRecord.setTurnProperty(turnProperty);
        caseTurnRecord.setOperatorRealName(req.getOperatorName());
        caseTurnRecord.setOperatorId(req.getOperatorId());
        caseTurnRecord.setDeptId(req.getNewDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(currentCollectorId);
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setRuleCode(ruleCode);
        caseTurnRecord.setLeaveDueDate(req.getExpiryDate());
        caseTurnRecord.setCaseTurnInTime(now);
        return caseTurnRecord;
    }

    /**
     * 构建案件转案记录数据
     * @param caseInfo          caseInfo
     * @param plcRuleCode       plcRuleCode
     * @param req               req
     * @return CaseInfoRecord
     */
    private CaseInfoRecord buildCaseInfoRecord(CaseInfo caseInfo, PlcRuleCode plcRuleCode, MedCaseChangeListRequest.MedCaseChangeReq req) {
        //获取组织数据
        Department department = plcDepartmentMapper.findByPrimaryKey(req.getNewDeptId());

        // 分案记录
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseInfoRecord.setCurrentCollectorId(req.getNewMedOperatorId());
        caseInfoRecord.setCurrentCollectorRealName(req.getNewMedOperatorName());
        caseInfoRecord.setCurrentCollectorCode(req.getHandCode());
        caseInfoRecord.setCurrentDeptId(req.getNewDeptId());
        if(Objects.nonNull(department)){
            caseInfoRecord.setDeptCode(department.getDeptCode());
            caseInfoRecord.setDeptName(department.getDeptName());
        }
        caseInfoRecord.setOperatorId(req.getOperatorId());
        caseInfoRecord.setOperatorRealName(req.getOperatorName());
        caseInfoRecord.setRuleCategory(plcRuleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(plcRuleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(req.getExpiryDate());
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        caseInfoRecord.setDistributeTime(new Date());
        return caseInfoRecord;
    }

    /**
     * 构建medcase数据
     * @param medCaseInfo   medCaseInfo
     * @param req           req
     */
    private void buildMedCaseInfo(MedCaseInfo medCaseInfo, MedCaseChangeListRequest.MedCaseChangeReq req) {
        medCaseInfo.setMedOperatorId(req.getNewMedOperatorId());
        medCaseInfo.setMedOperatorName(req.getNewMedOperatorName());
    }

    /**
     * 构建案件信息
     * @param caseInfo          caseInfo
     * @param allotStatus       allotStatus
     */
    private void buildCaseInfo(CaseInfo caseInfo, String allotStatus) {
        caseInfo.setAllocatedStatus(allotStatus);
    }

    /**
     * 转出案件流水
     * @param caseInfoRecord        caseInfoRecord
     * @param req                   req
     * @return                      CaseTurnRecord
     */
    public CaseTurnRecord shiftOutCaseTurnRecord(CaseInfoRecord caseInfoRecord, MedCaseChangeListRequest.MedCaseChangeReq req) {
        String caseNumber = caseInfoRecord.getCaseNumber();
        String ruleCode = caseInfoRecord.getRuleCode();
        Long oldMedOperatorId = req.getOldMedOperatorId();
        //获取组织数据
        Department department = plcDepartmentMapper.findByPrimaryKey(req.getOldDeptId());
        Date now = new Date();
        // 分案流水
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseNumber);
        caseTurnRecord.setTurnType(TurnType.MANUAL.toString());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT.toString());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.toString());
        caseTurnRecord.setOperatorRealName(req.getOperatorName());
        caseTurnRecord.setOperatorId(req.getOperatorId());
        caseTurnRecord.setLeaveDueDate(req.getExpiryDate());
        caseTurnRecord.setDeptId(req.getOldDeptId());
        if(Objects.nonNull( department)){
            caseTurnRecord.setDeptName(department.getDeptName());
        }
        caseTurnRecord.setCurrentCollectorId(oldMedOperatorId);
        caseTurnRecord.setCurrentCollectorName(req.getOldMedOperatorName());
        caseTurnRecord.setRuleCode(ruleCode);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        Date date = plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, oldMedOperatorId, TurnProperty.MAJOR.toString());
        caseTurnRecord.setCaseTurnInTime(date);
        return caseTurnRecord;
    }
}
