package cn.caijiajia.aresplus.application.repository.stopcollection;

import cn.caijiajia.aresplus.application.feignclient.CollectionCoreFeignClient;
import cn.caijiajia.aresplus.application.feignclient.CollectionCallFeignClient;
import cn.caijiajia.aresplus.application.producer.CaseStopProducer;
import cn.caijiajia.aresplus.domain.bo.CaseStopMsg;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.req.AIStopCallRequest;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectioncore.common.req.PredictStopCallReq;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.*;

/**
 * 停催操作
 * @author liuyafei
 */
@Slf4j
@Repository
public class StopCollectionRepository {

    @Resource
    private PlcStopCollectionMapper plcStopCollectionMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcStopCollectionRecordMapper plcStopCollectionRecordMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private CaseStopProducer caseStopProducer;

    @Resource
    private CollectionCallFeignClient collectionCallFeignClient;

    @Resource
    private CollectionCoreFeignClient collectionCoreFeignClient;
    /**
     * 判断是否可以停催
     * @param caseNumber 客户号
     * @return true 可以停催 false 不可以停催
     */
    public boolean checkStopCollection(String caseNumber){
        List<String> stopStatus = Arrays.asList(StopStatusEnum.STOPPING.getStatus(),StopStatusEnum.STOP_APPROVING.getStatus());
        PlcStopCollectionExample plcStopCollectionExample = new PlcStopCollectionExample();
        plcStopCollectionExample.createCriteria().andCaseNumberEqualTo(caseNumber)
                .andStopStatusIn(stopStatus)
                .andStopTypeEqualTo(StopTypeEnum.CASE.getType())
                .andStopEndDateGreaterThan(new Date());

        return plcStopCollectionMapper.countByExample(plcStopCollectionExample)==0?true:false;
    }

    /**
     * 停催
     * @param stopReason 停催的原因。
     * @param caseNumber 案例编号。
     * @param expireDate 收集信息的截止日期。
     * @param userId 用户的ID。
     * 此函数无返回值。
     */
    public void stopCollection(String stopReason,String caseNumber,Date expireDate,Long userId){
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        //更新case_info表停催字段
        updateCaseInfoByStop(caseInfo,expireDate);
        // 主催和协催案件流
        dealTurnRecord(caseInfo);
        // 清空案件分配表催收员信息字段
        clearCollector(caseInfo);
        // 记录停催管理表记录
        saveStopCollection(caseInfo,expireDate,stopReason,userId);
        //删除水平越权权限
        stringRedisTemplate.delete(caseNumber);
        //发停催消息
        caseStopProducer.sendMsg(CaseStopMsg.builder().caseNumber(caseInfo.getCaseNumber()).build());
        //AI停催
        collectionCallFeignClient.stopCallByCaseNumber(AIStopCallRequest.builder().caseNumber(caseInfo.getCaseNumber()).build());
        //预测停催
        PredictStopCallReq predictStopCallReq = new PredictStopCallReq();
        predictStopCallReq.setUid(caseInfo.getUid());
        predictStopCallReq.setType("STOP_BY_CUST");
        List<PredictStopCallReq> list = new ArrayList<>();
        list.add(predictStopCallReq);
        collectionCoreFeignClient.stopCall(list);

    }

    /**
     * 实施人工智能分析并预测停止呼叫。
     * 对给定的案例编号进行分析，利用人工智能算法预测是否应该停止呼叫。
     *
     * @param caseNumber 案例编号，用于标识特定的案例。
     */
    public void aiAndPredictStopCAll(String caseNumber){
        try{
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);

            //AI停催
            collectionCallFeignClient.stopCallByCaseNumber(AIStopCallRequest.builder().caseNumber(caseInfo.getCaseNumber()).build());
            //预测停催
            PredictStopCallReq predictStopCallReq = new PredictStopCallReq();
            predictStopCallReq.setUid(caseInfo.getUid());
            predictStopCallReq.setType("STOP_BY_CUST");
            List<PredictStopCallReq> list = new ArrayList<>();
            list.add(predictStopCallReq);
            collectionCoreFeignClient.stopCall(list);
        }catch (Exception e){
            log.error("aiAndPredictStopCAll:{}",caseNumber,e);
        }

    }

    /**
     * 根据停止时间更新案件信息。
     * @param caseInfo 案件信息对象，包含需要更新的案件详情。
     * @param expireDate 案件的终止时间，用于更新案件的相关时间信息。
     */
    public void updateCaseInfoByStop(CaseInfo caseInfo,Date expireDate){
        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setStopExpireDate(DateUtil.beginOfDay(expireDate).toJdkDate());
        caseInfo.setUpdatedAt(new Date());
        plcCaseInfoMapper.updateByPrimaryKey(caseInfo);
    }
    /**
     * 处理轮转记录。
     * 该方法用于根据提供的案件信息，执行特定的轮转记录处理逻辑。
     *
     * @param caseInfo 案件信息，包含案件的详细情况，用于处理轮转记录。
     */
    public void dealTurnRecord(CaseInfo caseInfo){
        CaseInfoRecord caseInfoRecord =plcCaseInfoRecordMapper.findByCaseNumber(caseInfo.getCaseNumber());
        if(caseInfoRecord==null){
            return;
        }
        Date now = new Date();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.CASE_STOP.name());
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT.name());
        //流转属性
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        // 主催
        if (Objects.nonNull(caseInfoRecord.getCurrentCollectorId())) {
            caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.name());
            caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
            //委外取委外到期日
            caseTurnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER.name()) ?
                    caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate());
            setCaseTurnInTime(caseTurnRecord);
            CaseTurnRecord majorTurnRecord = new CaseTurnRecord();
            BeanUtils.copyProperties(caseTurnRecord, majorTurnRecord);
            plcCaseTurnRecordMapper.save(majorTurnRecord);


        }
        // 协催
        if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
            caseTurnRecord.setTurnProperty(TurnProperty.ASSIST.name());
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
            CaseTurnRecord assistTurnRecord = new CaseTurnRecord();
            setCaseTurnInTime(caseTurnRecord);
            BeanUtils.copyProperties(caseTurnRecord, assistTurnRecord);
            plcCaseTurnRecordMapper.save(assistTurnRecord);
        }

    }

    /**
     * 设置案例转交时间记录。
     *
     * @param caseTurnRecord 案例转交记录对象，包含转交的详细信息。
     *                       该参数用于更新数据库中相应案例的转交时间记录。
     */
    public void setCaseTurnInTime(CaseTurnRecord caseTurnRecord) {
        TurnGoal turnGoal = TurnGoal.valueOf(caseTurnRecord.getTurnGoal());
        switch (turnGoal) {
            case SHIFT_TO:
                caseTurnRecord.setCaseTurnInTime(caseTurnRecord.getCreatedAt()!=null?caseTurnRecord.getCreatedAt():new Date());
                break;
            case SHIFT_OUT:
                Date shiftOutCaseTurnInTime = getShiftOutCaseTurnInTime(caseTurnRecord);
                log.info("案件[{}]转出设置转入时间:{}",caseTurnRecord.getCaseNumber(),shiftOutCaseTurnInTime);
                caseTurnRecord.setCaseTurnInTime(shiftOutCaseTurnInTime);
                break;
            default:
                break;
        }
    }


    /**
     * 计算并获取换班出勤案例的交班时间。
     *
     * @param caseTurnRecord 案例转交记录，包含换班的相关信息。
     * @return 返回计算得到的交班时间，类型为Date。
     */
    private Date getShiftOutCaseTurnInTime(CaseTurnRecord caseTurnRecord) {
        String caseNumber = caseTurnRecord.getCaseNumber();
        String turnProperty = caseTurnRecord.getTurnProperty();
        String ruleCode = caseTurnRecord.getRuleCode();
        Long currentCollectorId = caseTurnRecord.getCurrentCollectorId();
        Long deptId = caseTurnRecord.getDeptId();
        if(currentCollectorId != null){
            return plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty);
        }else if(deptId != null){
            return plcCaseTurnRecordMapper.queryLatestCreatedTimeByDept(caseNumber, ruleCode, turnProperty);
        }
        return null;
    }

    /**
     * 清除收集器中的信息。
     * 该方法用于根据给定的案件信息，清除相关收集器中的数据。
     *
     * @param caseInfo 案件信息对象，包含需要清除的案件相关信息。
     */
    public void clearCollector(CaseInfo caseInfo){
        CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseInfo.getCaseNumber());
        if(caseInfoRecord==null){
            return;
        }
        caseInfoRecord.setUpdatedAt(new Date());
        caseInfoRecord.setCurrentCollectorId(null);
        caseInfoRecord.setCurrentCollectorRealName(null);
        caseInfoRecord.setCurrentCollectorCode(null);
        //电催的需要清空机构，例如：委外不需要清空机构和协催
        if (caseInfo.getRuleCategory().equals(RuleCategory.TEL.name())) {
            caseInfoRecord.setCurrentDeptId(null);
            caseInfoRecord.setDeptCode(null);
            caseInfoRecord.setCaseExpireDate(null);
            caseInfoRecord.setAssistCollectorId(null);
            caseInfoRecord.setAssistCollectorRealName(null);
            caseInfoRecord.setAssistDeptCode(null);
            caseInfoRecord.setAssistDeptId(null);
            caseInfoRecord.setAssistCaseExpireDate(null);
        }
        plcCaseInfoRecordMapper.updateByPrimaryKey(caseInfoRecord);
    }

    /**
     * 保存停止收集信息的方法
     * @param caseInfo 案件信息对象，包含案件的详细信息
     * @param expredDate 结束日期，表示停止收集的日期
     * @param stopReason 停止收集的原因
     * @param id 案件的唯一标识符
     */
    public void saveStopCollection(CaseInfo caseInfo,Date expredDate,String stopReason,Long id){
        PlcUser plcUser = plcUserMapper.findById(id);
        Date now = new Date();
        Date stopEndDate = DateUtil.beginOfDay(expredDate).toJdkDate();
        PlcStopCollection stopCollection = new PlcStopCollection();
        stopCollection.setCaseNumber(caseInfo.getCaseNumber());
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(now);
        stopCollection.setStopEndDate(stopEndDate);
        stopCollection.setApplyUserName(plcUser.getUserName());
        stopCollection.setApplyRealName(plcUser.getRealName());
        stopCollection.setApplyFromSystem("aresplus");
        stopCollection.setStopReason(stopReason);
        stopCollection.setStopRemark("");
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(now);
        stopCollection.setUpdatedAt(now);
        plcStopCollectionMapper.insert(stopCollection);

        PlcStopCollectionRecord record = new PlcStopCollectionRecord();
        record.setBizNo("");
        record.setCaseNumber(caseInfo.getCaseNumber());
        record.setStopCollectionId(stopCollection.getId());
        record.setStopType(StopTypeEnum.CASE.getType());
        record.setStopAction(StopActionEnum.STOP.getAction());
        record.setStopBizDate(now);
        record.setStopEndDate(stopEndDate);
        record.setApplyNo("");
        record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        record.setApplyTime(now);
        record.setApplyUserId(null);
        record.setApplyUserName(plcUser.getUserName());
        record.setApplyRealName(plcUser.getRealName());
        record.setFromSystem("aresplus");
        record.setReason(stopReason);
        record.setRemark("");
        record.setApproveUserId(null);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        plcStopCollectionRecordMapper.insert(record);
    }
}
