package cn.caijiajia.aresjob.service;


import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.enums.TurnGoal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

/**
 * @author: qijigui
 * @Date: 2018-11-01 14:39
 * @Description:
 */
@Service("caesTurnRecordService")
@Slf4j
public class CaseTurnRecordService {

    @Autowired
    private PlcCaseTurnRecordExtMapper plcCaseTurnRecordExtMapper;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Resource(name = "clearDayTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 转入/转出案件流转设置转入时间
     *
     * @param caseTurnRecord
     */
    public void setCaseTurnInTime(PlcCaseTurnRecord caseTurnRecord) {
        TurnGoal turnGoal = TurnGoal.SHIFT_OUT;
        for (TurnGoal value : TurnGoal.values()) {
            if (Objects.equals(value.name(), caseTurnRecord.getTurnGoal())) {
                turnGoal = value;
            }
        }
        switch (turnGoal) {
            case SHIFT_TO:
                caseTurnRecord.setCaseTurnInTime(caseTurnRecord.getCreatedAt() != null ? caseTurnRecord.getCreatedAt() : new Date());
                break;
            case SHIFT_OUT:
                String caseNumber = caseTurnRecord.getCaseNumber();
                String turnProperty = caseTurnRecord.getTurnProperty();
                String ruleCode = caseTurnRecord.getRuleCode();
                Long currentCollectorId = caseTurnRecord.getCurrentCollectorId();
                //经办转出
                if (Objects.nonNull(caseTurnRecord.getCurrentCollectorId())) {
                    Date date = plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty);
                    caseTurnRecord.setCaseTurnInTime(date);
                }else {
                    //委外机构转出
                    PlcCaseTurnRecord record = plcCaseTurnRecordMapper.findTurnInCompanyRecord(caseNumber, ruleCode, turnProperty);
                    if (Objects.nonNull(record)) {
                        caseTurnRecord.setCaseTurnInTime(record.getCaseTurnInTime());
                        caseTurnRecord.setDeptId(record.getDeptId());
                        caseTurnRecord.setDeptName(record.getDeptName());
                        log.info("案件[{}]转出设置转入时间:{}", caseTurnRecord.getCaseNumber(), record.getCaseTurnInTime());
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * 案件转出获取案件转入时间
     *
     * @param caseTurnRecord
     * @return
     */
    private Date getShiftOutCaseTurnInTime(PlcCaseTurnRecord caseTurnRecord) {
        String caseNumber = caseTurnRecord.getCaseNumber();
        String turnProperty = caseTurnRecord.getTurnProperty();
        String ruleCode = caseTurnRecord.getRuleCode();
        Long currentCollectorId = caseTurnRecord.getCurrentCollectorId();
        Long deptId = caseTurnRecord.getDeptId();
        if (currentCollectorId != null) {
            return plcCaseTurnRecordExtMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty);
        } else if (deptId != null) {
            return plcCaseTurnRecordExtMapper.queryLatestCreatedTimeByDept(caseNumber, ruleCode, turnProperty);
        }
        return null;
    }


    /**
     * 设置案件流转时间
     * @param turnRecords
     */
    public void setCaseTurnInTimes(List<PlcCaseTurnRecord> turnRecords){
        if(CollectionUtils.isEmpty(turnRecords)){
            return;
        }
        log.info("案件设置转入时间开始");
        CountDownLatch latch = new CountDownLatch(turnRecords.size());
        turnRecords.forEach(caseTurnRecord -> {
            threadPoolTaskExecutor.execute(() -> {
                try{
                    setCaseTurnInTime(caseTurnRecord);
                } catch (Exception e) {
                    log.warn("setCaseTurnInTimes:", e);
                }finally {
                    latch.countDown();
                }
            });
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("设置呼叫辅助对象字段error", e);
        }
        log.info("案件设置转入时间结束");
    }

}
