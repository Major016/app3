package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.collectionmeasure.domain.enums.BpmStatus;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BpmLogInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BpmLogInfo;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 流程日志
 * @author caijiajia
 */
@Service
@Slf4j
public class BpmLogInfoService {

    @Resource
    private BpmLogInfoDAO bpmLogInfoDAO;

    /**
     * 保存流程日志
     * @param businessCode businessCode
     * @param instanceResp ProcessInstanceResp
     */
    public void saveBpmLogInfo(String businessCode, ProcessInstanceResp instanceResp){
        BpmLogInfo bpmLogInfo =new BpmLogInfo();
        bpmLogInfo.setBusinessCode(businessCode);
        bpmLogInfo.setBpmCode(instanceResp.getOrderNo());
        bpmLogInfo.setCommitTime(new Date());
        bpmLogInfo.setStatus(BpmStatus.INIT.getCode());
        bpmLogInfo.setBpmId(instanceResp.getId());
        bpmLogInfoDAO.insertSelective(bpmLogInfo);
    }
}
