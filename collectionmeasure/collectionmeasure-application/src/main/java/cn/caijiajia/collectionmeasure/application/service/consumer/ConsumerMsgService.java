package cn.caijiajia.collectionmeasure.application.service.consumer;

import cn.caijiajia.collectionmeasure.domain.constant.BpmInfoConfConst;
import cn.caijiajia.collectionmeasure.domain.enums.BpmStatus;
import cn.caijiajia.collectionmeasure.domain.enums.StatementAccountStatus;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BpmLogInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BpmLogInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BpmLogInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfoExample;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 消费消息
 */
@Service
@Slf4j
public class ConsumerMsgService {

    @Resource
    private BpmLogInfoDAO bpmLogInfoDAO;
    @Resource
    private StatementAccountDAO statementAccountDAO;

    /**
     * 消息处理
     * @param msg Map<String, Object>
     */
    public void processBpmMsg(Map<String, Object> msg){
        JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(msg));
        if(Objects.isNull(object)){
            log.error("bpm消息数据返回为空");
            return;
        }
        //工单状态
        String bpmStatus = object.getString(BpmInfoConfConst.BPM_STATUS);
        //工单号
        String bpmProcessNo = object.getString(BpmInfoConfConst.BPM_ORDER_NO);

        String remark = object.getString(BpmInfoConfConst.REASON);

        BpmLogInfoExample example =new BpmLogInfoExample();
        example.createCriteria().andBpmCodeEqualTo(bpmProcessNo);
        List<BpmLogInfo> bpmLogInfos = bpmLogInfoDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(bpmLogInfos)){
            bpmLogInfos.forEach(bpmLogInfo -> {
                try {
                    bpmLogInfo.setUpdatedAt(new Date());
                    bpmLogInfo.setRemark(StringUtils.isNotBlank(remark)?remark:null);
                    bpmLogInfo.setStatus("STATUS_APPROVED".equals(bpmStatus)?BpmStatus.APPROVAL_PASS.getCode():BpmStatus.APPROVAL_REFUSE.getCode());
                    bpmLogInfoDAO.updateByPrimaryKeySelective(bpmLogInfo);
                    FeeStatementAccountInfoExample accountInfoExample =new FeeStatementAccountInfoExample();
                    accountInfoExample.createCriteria().andStatementAccountCodeEqualTo(bpmLogInfo.getBusinessCode());
                    List<FeeStatementAccountInfo> statementAccountInfos = statementAccountDAO.selectByExample(accountInfoExample);
                    FeeStatementAccountInfo feeStatementAccountInfo = statementAccountInfos.get(0);
                    feeStatementAccountInfo.setStatus("STATUS_APPROVED".equals(bpmStatus)? StatementAccountStatus.APPROVAL_DONE.getCode():StatementAccountStatus.APPROVAL_REFUSE.getCode());
                    feeStatementAccountInfo.setUpdatedAt(new Date());
                    feeStatementAccountInfo.setStatementApproveTime("STATUS_APPROVED".equals(bpmStatus)?new Date():null);
                    statementAccountDAO.updateByPrimaryKeySelective(feeStatementAccountInfo);
                } catch (Exception e) {
                    log.error("bpm消息处理失败",e);
                }
            });
        }
    }

}
