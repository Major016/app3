package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedAllotResultDetailMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedAllotResultDetail;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Vinson
 * @version 1.0
 * @description: 案件分配明细实现服务
 * @date 2024/8/6 21:58
 */

@Slf4j
@Service
public class MedAllotResultDetailService {

    @Resource
    private MedAllotResultDetailMapper medAllotResultDetailMapper;

    /**
     * 批量保存分配明细信息（异步执行）
     * @param caseInfoList  已分配案件记录
     */
    @Async
    public void saveAllotResultDetails(List<MedCaseInfo> caseInfoList){
        List<MedAllotResultDetail> allotResultDetails = new ArrayList<>();
        caseInfoList.forEach(caseInfoRecord -> {
            MedAllotResultDetail allotResultDetail = new MedAllotResultDetail();
            allotResultDetail.setBatchNo(caseInfoRecord.getBatchNo());
            allotResultDetail.setMedSerial(caseInfoRecord.getMedSerial());
            allotResultDetail.setRuleCode(caseInfoRecord.getRuleCode());
            allotResultDetail.setDeptId(caseInfoRecord.getDeptId());
            allotResultDetail.setOperatorId(caseInfoRecord.getMedOperatorId());
            allotResultDetails.add(allotResultDetail);
        });
        saveAllotResultDetail(allotResultDetails);
    }

    /**
     * 保存分案结果明细数据
     *
     * @param allotResultDetails 明细数据
     */
    public void saveAllotResultDetail(List<MedAllotResultDetail> allotResultDetails){
        if (CollectionUtils.isEmpty(allotResultDetails)){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(allotResultDetails.size() - start < size){
                //不足500数量，重新计算size
                size = allotResultDetails.size()-start;
            }
            List<MedAllotResultDetail> subList = allotResultDetails.subList(start, start + size);
            try {
                medAllotResultDetailMapper.batchInsert(subList);
            } catch (Exception e) {
                log.error("批量更新案件分案明细信息失败，开始单个更新");
                subList.stream().forEach(caseInfo -> medAllotResultDetailMapper.insertSelective(caseInfo));
            }
            start += size;
        } while (start < allotResultDetails.size());
    }
}
