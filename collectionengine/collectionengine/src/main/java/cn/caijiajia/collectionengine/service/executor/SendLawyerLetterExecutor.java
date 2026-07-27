package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.SendLawyerLetterBo;
import cn.caijiajia.collectionengine.domain.collection.ElectronicLawyerLetterLogExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.feign.CollectionFeignClient;
import cn.caijiajia.collectionengine.mapper.collection.ElectronicLawyerLetterLogMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.req.SendELayerLetterReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/11/15
 */
@Service
@Slf4j
public class SendLawyerLetterExecutor extends BatchExecutor<CollectionCaseInfo, SendLawyerLetterBo> {
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;

    @Autowired
    private CollectionFeignClient collectionFeignClient;

    @Autowired
    private ElectronicLawyerLetterLogMapper electronicLawyerLetterLogMapper;

    @Override
    public BatchData<CollectionCaseInfo, SendLawyerLetterBo> getBatchData(BatchData<CollectionCaseInfo, SendLawyerLetterBo> data) {
        SendLawyerLetterBo param = data.getParam();
        CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
        collectionCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(param.getBatchNo())
                .andUidIsNotNull()
                .andUidNotEqualTo("")
                .andLawyerLetterCodeIsNotNull()
                .andLawyerLetterCodeNotEqualTo("")
                .andIdGreaterThan(getLastItem(data)!=null?getLastItem(data).getId():0);
        collectionCaseInfoExample.setOrderByClause("id asc limit " + param.getPageSize());
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(collectionCaseInfoExample);
        data.setData(collectionCaseInfos);
        return data;
    }

    @Override
    public void execute(BatchData<CollectionCaseInfo, SendLawyerLetterBo> data) {
        List<CollectionCaseInfo> collectionCaseInfos = data.getData();
        SendLawyerLetterBo param = data.getParam();
        int successCount = param.getSuccessCount();
        int needSendCount = param.getNeedSendCount();

        if(CollectionUtils.isNotEmpty(collectionCaseInfos)){
            for (CollectionCaseInfo collectionCaseInfo : collectionCaseInfos) {
                String reqSerial = collectionCaseInfo.getCaseId();
                ElectronicLawyerLetterLogExample electronicLawyerLetterLogExample = new ElectronicLawyerLetterLogExample();
                electronicLawyerLetterLogExample.createCriteria()
                        .andReqSerialEqualTo(reqSerial);
                int count = electronicLawyerLetterLogMapper.countByExample(electronicLawyerLetterLogExample);
                if(count != 0){
                    continue;
                }
                needSendCount++;
                if(sendLawyerLetter(collectionCaseInfo)){
                    successCount++;
                }
            }
        }
        param.setNeedSendCount(needSendCount);
        param.setSuccessCount(successCount);

    }

    private boolean sendLawyerLetter(CollectionCaseInfo collectionCaseInfo){


        SendELayerLetterReq req = SendELayerLetterReq.builder()
                .reqSerial(collectionCaseInfo.getCaseId())
                .lawyerLetterCode(collectionCaseInfo.getLawyerLetterCode())
                .uid(collectionCaseInfo.getUid())
                .operator("sys")
                .build();
        try{
            collectionFeignClient.sendELawyerLetter(req);
        }catch (Exception e){
            log.error("调用sendELawyerLetter接口异常",e);
            return false;
        }
        return true;
    }
}
