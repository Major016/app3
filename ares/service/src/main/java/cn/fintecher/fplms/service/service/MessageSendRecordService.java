package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author
 */
@Service
public class MessageSendRecordService {
    private static final Logger logger = LoggerFactory.getLogger(MessageSendRecordService.class);

    private static final String CASE_IS_NOT_EXIST = "账户不存在";

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    /**
     * @return cn.fintecher.fplms.entity.domain.CaseInfo
     * @Author fan.cheng
     * 功能描述: <br>
     * <获取CaseInfo对象>
     * @Date 2019/8/19 17:05
     * @Param [taskId]
     **/
    public CaseInfo getCaseInfo(Long taskId) {
        //案件管理-待分配案件传的是案件id,其他页面传的是任务id
        Optional<CaseInfoRecord> caseInfoRecordSearch = caseInfoRecordRepository.findById(taskId);
        if (caseInfoRecordSearch.isPresent()) {
            logger.info("request to CaseInfoRecordId");
            // 获取案件对象
            return caseInfoRecordSearch.get().getCaseInfo();
        } else {
            logger.info("request to CaseInfoId");
            // 获取案件对象
            return caseInfoRepository.findById(taskId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, CASE_IS_NOT_EXIST));
        }
    }
}
