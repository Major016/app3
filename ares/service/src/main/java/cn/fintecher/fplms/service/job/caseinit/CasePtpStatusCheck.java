package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCasePtpCheckRecordRepository;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.DayJobLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class CasePtpStatusCheck {

    @Autowired
    private PlcCasePtpCheckRecordRepository casePtpCheckRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private DayJobLogService dayJobLogService;
    @Autowired
    private CaseStopService caseStopService;

    /**
     * 更新BP状态
     */
    public void bpStatusCheck() {
        DayJobLog dayJobLog = new DayJobLog();
        dayJobLog = dayJobLogService.saveJobLog(dayJobLog);

        List<CasePtpCheckRecord> byBpStatusIsNull = casePtpCheckRecordRepository.findByBpStatusIsNull();
        // 当前时间
        Date nowDate = new Date();
        // 停呼案件
        List<String> caseNumberList = new ArrayList<>();

        Long[] arr = new Long[2];
        long count = 0L;

        if (!byBpStatusIsNull.isEmpty()) {
            for (CasePtpCheckRecord ptpCheckRecord : byBpStatusIsNull) {
                try {
                    // 查询当天还款金额
                    CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(ptpCheckRecord.getCaseNumber());
                    BigDecimal todayMoney = BigDecimal.ZERO;
                    if (null != byCaseNumber && null != byCaseNumber.getTodayMoney()) {
                        todayMoney = byCaseNumber.getTodayMoney();
                    }
                    if (null == ptpCheckRecord.getTotalRepayAmount()) {
                        ptpCheckRecord.setTotalRepayAmount(BigDecimal.ZERO);
                    }
                    if (null == ptpCheckRecord.getCheckAmount()) {
                        ptpCheckRecord.setCheckAmount(BigDecimal.ZERO);
                    }

                    // 累计还款金额 = 更新前的累计还款金额+当天推送的还款金额
                    BigDecimal totalRepayAmount = ptpCheckRecord.getTotalRepayAmount().add(todayMoney);
                    ptpCheckRecord.setTotalRepayAmount(totalRepayAmount);

                    if (nowDate.before(ptpCheckRecord.getCheckAt())) {
                        // 系统时间 < 复核时间 且 「累计还款金额」>= 复核金额
                        if (totalRepayAmount.compareTo(ptpCheckRecord.getCheckAmount()) >= 0) {
                            ptpCheckRecord.setBpStatus("N");
                            caseNumberList.add(ptpCheckRecord.getCaseNumber());
                        }
                    } else {
                        // 系统时间 > 复核时间 且 「累计还款金额」< 复核金额
                        if (totalRepayAmount.compareTo(ptpCheckRecord.getCheckAmount()) < 0) {
                            ptpCheckRecord.setBpStatus("Y");
                        } else {
                            ptpCheckRecord.setBpStatus("N");
                            caseNumberList.add(ptpCheckRecord.getCaseNumber());
                        }
                    }

                    ptpCheckRecord.setUpdatedAt(new Date());
                    casePtpCheckRecordRepository.save(ptpCheckRecord);
                } catch (Exception e) {
                    log.error("预测外呼状态更新失败", e);
                    count++;
                }
            }
        }

        arr[0] = (long) byBpStatusIsNull.size() - count;
        arr[1] = count;

        ResourceClearConstant.resourceMap.put(ResourceClearConstant.PTP_STATUS_UPDATE, arr);
        dayJobLogService.saveJobLog(dayJobLog);

        // 停呼bp状态为N的案件
        caseStopService.caseStop(caseNumberList, null, "STOP_BY_PROMISE");
    }
}
