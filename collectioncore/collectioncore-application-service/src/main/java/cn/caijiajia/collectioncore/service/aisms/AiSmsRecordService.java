package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.resp.aisms.vo.AiSmsSessionDetailVo;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsRecordStructMapper;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsRecordBORepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 交互式短信流水服务
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 17:38
 */

@Service
public class AiSmsRecordService {

    @Autowired
    private AiSmsRecordBORepository aiSmsRecordBORepository;

    @Autowired
    private AiSmsRecordStructMapper aiSmsRecordStructMapper;


    /**
     * 交互式短信分页查询
     * @param condition condition
     * @return 详细信息
     */
    public PageBean<AiSmsRecordListResp> getAiSmsRecord(AiSmsRecordQueryRequest condition) {
        PageBean<AiSmsRecordListResp> aiSmsRecord = aiSmsRecordBORepository.queryAiSmsRecord(condition);
        return aiSmsRecord;
    }

    /**
     * 交互式短信详细信息
     * @param id id
     * @return 详细信息
     */
    public AiSmsRecordDetailResp getAiSmsRecordDetail(Long id) {
        AiSmsRecordDetailResp aiSmsRecordDetail = aiSmsRecordBORepository.queryAiSmsRecordDetail(id);// 短信流水
        if(Objects.isNull(aiSmsRecordDetail) || StringUtils.isEmpty(aiSmsRecordDetail.getSessionId())){
            return null;
        }
        // 会话上下文内容
        List<AiSmsSessionDetailVo> sessionDetailVos = aiSmsRecordBORepository.queryAiSmsSessionDetail(aiSmsRecordDetail.getSessionId());
        aiSmsRecordDetail.setAiSmsSessionDetailVoList(sessionDetailVos);
        return aiSmsRecordDetail;
    }
}
