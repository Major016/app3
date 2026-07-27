package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.report.CaseDetailReport;
import cn.fintecher.fplms.entity.report.QCaseDetailReport;
import cn.fintecher.fplms.service.model.request.CaseStayQueryLogRequest;
import cn.fintecher.fplms.service.model.response.CaseStayQueryLogResponse;
import cn.fintecher.fplms.service.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

/**
 * @Author: yuxiaobo
 * @Date: 2021-02-25 10:46
 * @Description: 外包平台的退案申请审批之后数据同步
 */
@Slf4j
@Service("caseCancelService")
public class CaseCancelService {

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseDetailRepository caseDetailRepository;

    /**
     * 退案申请审批完成后业务处理
     *
     * @return 同步成功标志
     */
    public boolean caseCancelMessageSync(String caseNumber, Date lockTime) {
        try {
//            退案审核审批同意后更新CaseInfo表
            Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNumber));
            CaseInfo caseInfoNew = caseInfoOptional.orElse(new CaseInfo());
            caseInfoNew.setCaseNumber(caseNumber);
            //退案锁定时间
//            caseInfo_new.setLockTime(lockTime);
            log.debug("CaseInfo_new:{}", caseInfoNew);
            caseInfoRepository.saveAndFlush(caseInfoNew);
//            在退案审核后在CaseInfoRecord表的锁定时间
            Optional<CaseInfoRecord> caseInfoRecordRepositoryOne = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));
            CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
            caseInfoRecord.setCaseInfo(caseInfoNew);
            CaseInfoRecord caseInfoRecordNew = caseInfoRecordRepositoryOne.orElse(caseInfoRecord);
            log.debug("caseInfoRecord_new:{}", caseInfoRecordNew);
            caseInfoRecordRepository.saveAndFlush(caseInfoRecordNew);

//            在退案审核后在CaseDetailReport表的锁定时间
            Optional<CaseDetailReport> caseDetailRepositoryOne = caseDetailRepository.findOne(QCaseDetailReport.caseDetailReport.caseNumber.eq(caseNumber));
            CaseDetailReport caseDetailReportNew = caseDetailRepositoryOne.orElse(new CaseDetailReport());
            //案件编号
            caseDetailReportNew.setCaseNumber(caseNumber);
            //案件锁定时间
            caseDetailReportNew.setLockTime(lockTime);
            log.debug("caseDetailReport_new:{}", caseDetailReportNew);
            caseDetailRepository.saveAndFlush(caseDetailReportNew);
            log.info("案件号:{}在退案审核后在CaseDetailReport表的锁定时间:{}", caseDetailReportNew.getCaseNumber(), caseDetailReportNew.getLockTime());
            return true;
        } catch (Exception exception) {
            exception.printStackTrace();
            log.error("退案申请在审核后业务处理异常信息:{},", exception.getMessage());
            return false;
        }
    }

    /**
     * 留案日志查询
     *
     * @param caseStayQueryLogRequest 留案日志查询请求类
     * @param userModel               登录用户类
     * @param pageable                分页类
     * @return 返回类
     */
    public Page<CaseStayQueryLogResponse> getAllCaseStayQueryLog(CaseStayQueryLogRequest caseStayQueryLogRequest, UserModel userModel, Pageable pageable) {

        return null;
    }

}
