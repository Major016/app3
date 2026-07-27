package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.CompensationMergeWechatParam;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.MergeWechatBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcFriendMessage;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordDetailBORepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
@Slf4j
@Service
public class MergeWechatCompensationServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private WechatChatRecordDetailBORepository wechatChatRecordDetailBORepository;

    @Autowired
    private Configs configs;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        String param = data.getParam();
        CompensationMergeWechatParam compensationMergeWechatParam = JSON.parseObject(param, CompensationMergeWechatParam.class);
        WechatChatRecordMain wechatChatRecordMain = compensationMergeWechatParam.getWechatChatRecordMain();
        MergeWechatBo mergeWechatBo = compensationMergeWechatParam.getMergeWechatBo();
        Integer definedNum = configs.getMergeRepeatNum() == null ? 3 : configs.getMergeRepeatNum();
        Integer repeatNum = 0;
        boolean addResult = false;
        return invokeAddWechatInfo(wechatChatRecordMain, addResult, mergeWechatBo, repeatNum, definedNum);
    }

    private boolean invokeAddWechatInfo(WechatChatRecordMain wechatChatRecordMain, boolean addResult, MergeWechatBo mergeWechatBo,
                                        Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                log.info("repeatNum:[{}],mergeWechatCompensationServiceImpl add weChatMain:[{}]", repeatNum, JSON.toJSONString(wechatChatRecordMain));
                addResult = wechatChatRecordDetailBORepository.addWechatInfo(wechatChatRecordMain, mergeWechatBo.getWeChatDetailBoList());
                log.info("repeatNum:[{}],mergeWechatCompensationServiceImpl add weChatInfo response:[{}]", repeatNum, addResult);
                while (repeatNum <= definedNum && !addResult) {
                    repeatNum++;
                    addResult = wechatChatRecordDetailBORepository.addWechatInfo(wechatChatRecordMain, mergeWechatBo.getWeChatDetailBoList());
                    log.info("repeatNum:[{}],mergeWechatCompensationServiceImpl add weChatInfo response:[{}]", repeatNum, addResult);
                }
                if (addResult) {
                    wechatChatRecordDetailBORepository.sendTextMq(wechatChatRecordMain);
                }
                return addResult;
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], mergeWechatCompensationServiceImpl add weChatInfo error", repeatNum, e);
            return invokeAddWechatInfo(wechatChatRecordMain, addResult, mergeWechatBo, repeatNum, definedNum);
        }
    }
}
