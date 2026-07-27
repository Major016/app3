package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.themis.domain.enums.ContractStatus;
import cn.caijiajia.themis.domain.enums.MedContractType;
import cn.caijiajia.themis.infrastructure.themis.dao.MedContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedContractInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContractInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContractInfoExample;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 调解协议信息
 * @author qiumingli
 * @date 2024/8/1
 */
@Slf4j
@Service
public class MedContractInfoService {

    @Resource
    private MedContractInfoMapper medContractInfoMapper;

    @Resource
    private MedContractInfoDAO medContractInfoDAO;
    /**
     * 根据调解流水号查询单个调解协议信息
     * @param medSerial 调解流水号
     * @return MedContractInfo
     */
    public MedContractInfo getOneByMedSerial(String medSerial){
        log.info("MedContractInfoService.getOneByMedSerial,medSerial:{}", medSerial);
        if(StringUtils.isEmpty(medSerial)){
            return null;
        }
        List<MedContractInfo> listByMedSerials = getListByMedSerials(Lists.newArrayList(medSerial));
        if(CollectionUtils.isEmpty(listByMedSerials)){
            return null;
        }
        return listByMedSerials.get(0);
    }

    /**
     * 根据调解流水号查询多个调解协议信息
     * @param medSerials 调解流水号列表
     * @return List<MedContractInfo>
     */
    public List<MedContractInfo> getListByMedSerials(List<String> medSerials){
        MedContractInfoExample example = new MedContractInfoExample();
        MedContractInfoExample.Criteria criteria = example.createCriteria();
        criteria.andMedSerialIn(medSerials);
        return medContractInfoMapper.selectByExample(example);
    }

    /**
     * 批量插入调解协议信息
     * @param finalCaseInfos 调解案件信息
     */
    @Async
    public void saveAllmedContractInfo(List<MedCaseInfo> finalCaseInfos){
        List<MedContractInfo> list = Lists.newArrayList();
        finalCaseInfos.forEach(caseInfo -> {
            MedContractInfo medContractInfo = new MedContractInfo();
            medContractInfo = new MedContractInfo();
            medContractInfo.setBatchNo(caseInfo.getBatchNo());
            medContractInfo.setMedSerial(caseInfo.getMedSerial());
            medContractInfo.setContractType(MedContractType.FILING.getCode());
            medContractInfo.setContractStatus(ContractStatus.INIT.getCode());
            list.add(medContractInfo);
        });

        if (org.springframework.util.CollectionUtils.isEmpty(list)){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(list.size() - start < size){
                //不足500数量，重新计算size
                size = list.size()-start;
            }
            List<MedContractInfo> subList = list.subList(start, start + size);
            try {
                medContractInfoDAO.batchInsert(subList);
            } catch (Exception e) {
                log.error("批量更新案件分案明细信息失败，开始单个更新");
                subList.stream().forEach(caseInfo -> medContractInfoMapper.insertSelective(caseInfo));
            }
            start += size;
        } while (start < list.size());
    }
}
