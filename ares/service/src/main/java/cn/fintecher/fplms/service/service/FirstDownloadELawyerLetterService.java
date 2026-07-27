package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.FirstDownloadELawyerLetterDto;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * 第一次下载电子律师函
 */
@Slf4j
@Service
public class FirstDownloadELawyerLetterService {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    /**
     * mqSendNotice
     * @param dto FirstDownloadELawyerLetterDto
     */
    public void mqSendNotice(FirstDownloadELawyerLetterDto dto){
        log.info("FirstDownloadELawyerLetterService start. dto:{}", dto);
        try{
            //先判断uid是否存在，不存在跳过
            String uid = dto.getUid();
            if(StringUtils.isEmpty(uid)){
                log.info("FirstDownloadELawyerLetterService uid is empty. dto:{}", dto);
                return;
            }
            //根据uid查询案件表中是否有对应的数据，存在获取caseNumber， 不存在跳过
            CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
            if(Objects.isNull(caseInfo)){
                log.info("FirstDownloadELawyerLetterService caseInfo is empty. dto:{}", dto);
                return;
            }
            String caseNumber = caseInfo.getCaseNumber();
            if(StringUtils.isEmpty(caseNumber)){
                log.info("FirstDownloadELawyerLetterService caseNumber is empty. dto:{}", dto);
                return;
            }
            //根据caseNumber查询分案表中是否有对应的数据，有获取主催id，不存在跳过
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(caseNumber);
            if(Objects.isNull(caseInfoRecord)){
                log.info("FirstDownloadELawyerLetterService caseInfoRecord is empty. dto:{}", dto);
                return;
            }
            Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
            if(Objects.isNull(currentCollectorId) || currentCollectorId <= 0){
                log.info("FirstDownloadELawyerLetterService currentCollectorId is empty. dto:{}", dto);
                return;
            }
            //给主催人发送站内信
            MsgNotice msgNotice = new MsgNotice();
            msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
            msgNotice.setMsgType(NoticeMsgType.STRATEGY_RECOMMERD);
            msgNotice.setMsgName(NoticeMsgName.FIRST_DOWNLOAD_ELAWYER_LETTER);
            msgNotice.setMsgContent("案件{" + caseNumber + "}有电子律师函被点击，请及时查看并跟进！");
            msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
            msgNotice.setNoticeTime(new Date());
            msgNotice.setUserId(currentCollectorId);
            msgNotice.setUid(uid);
            msgNotice.setCaseNumber(caseNumber);
            msgNotice.setCustomerName(caseInfo.getCustomerName());
            msgNoticeService.saveMsgNotice(msgNotice);
        }catch (Exception e){
            log.warn("mqSendNotice error,FirstDownloadELawyerLetterDto:{}",dto,e);
        }
    }
}
