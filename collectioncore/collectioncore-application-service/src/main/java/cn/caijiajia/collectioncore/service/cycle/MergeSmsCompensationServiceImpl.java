package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.*;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Slf4j
@Service
public class MergeSmsCompensationServiceImpl extends AbstractXunHuanCompensationService {
    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;

    @Autowired
    private Configs configs;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        String param = data.getParam();
        CompensationMergeSmsParam compensationMergeSmsParam = JSON.parseObject(param, CompensationMergeSmsParam.class);
        SmsChatRecordMain smsChatRecordMain = compensationMergeSmsParam.getSmsChatRecordMain();
        List<PcPhoneMsg> pcPhoneMsgs = compensationMergeSmsParam.getPcPhoneMsgs();
        Integer definedNum = configs.getMergeRepeatNum() == null ? 3 : configs.getMergeRepeatNum();
        Integer repeatNum = 0;
        boolean addResult = false;
        return invokeAddSmsInfo(smsChatRecordMain, addResult, pcPhoneMsgs, repeatNum, definedNum);
    }

    private boolean invokeAddSmsInfo(SmsChatRecordMain smsChatRecordMain, boolean addResult, List<PcPhoneMsg> value,
                                     Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                log.info("repeatNum:[{}],mergeSmsCompensationServiceImpl add smsMain:[{}]", repeatNum, JSON.toJSONString(smsChatRecordMain));
                addResult = smsChatRecordDetailBORepository.addSmsInfo(smsChatRecordMain, value);
                log.info("repeatNum:[{}],mergeSmsCompensationServiceImpl add smsInfo response:[{}]", repeatNum, addResult);
                while (repeatNum <= definedNum && !addResult) {
                    repeatNum++;
                    addResult = smsChatRecordDetailBORepository.addSmsInfo(smsChatRecordMain, value);
                    log.info("repeatNum:[{}],mergeSmsCompensationServiceImpl add smsInfo response:[{}]", repeatNum, addResult);
                }
                if (addResult) {
                    smsChatRecordDetailBORepository.sendTextMq(smsChatRecordMain);
                }
                return addResult;
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], mergeSmsCompensationServiceImpl add smsInfo error", repeatNum, e);
            return invokeAddSmsInfo(smsChatRecordMain, addResult, value, repeatNum, definedNum);
        }
    }
}
