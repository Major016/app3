package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExample;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlcCaseInfoService {

    @Autowired
    public PlcCaseInfoMapper plcCaseInfoMapper;

    public List<PlcCaseInfo> queryByCustomerNos(List<String> customerNos){
        PlcCaseInfoExample ex2= new PlcCaseInfoExample();
        ex2.createCriteria().andCaseNumberIn(customerNos);
        List<PlcCaseInfo> caseInfos =plcCaseInfoMapper.selectByExample(ex2);
        return  caseInfos;
    }

    public List<PlcCaseInfo> caseInfosByRuleCodeAndbatchNo(String ruleCode, String batchNo) {
        return plcCaseInfoMapper.caseInfosByRuleCodeAndbatchNo(ruleCode, batchNo);
    }

    /**
     * 批量插入
     * @param plcCaseInfoList plcBatchInsert
     */
    public void plcBatchInsert(List<PlcCaseInfo> plcCaseInfoList){
        plcCaseInfoMapper.plcBatchInsert(plcCaseInfoList);
    }
    /**
     * 批量更新
     * @param plcCaseInfoList plcCaseInfoList
     */
    public void plcBatchUpdate(List<PlcCaseInfo> plcCaseInfoList){
        plcCaseInfoMapper.plcBatchUpdate(plcCaseInfoList);
    }

    /**
     * 插入一条
     * @param plcCaseInfo plcCaseInfo
     */
    public void plcOneInsert(PlcCaseInfo plcCaseInfo){
        plcCaseInfoMapper.plcOneInsert(plcCaseInfo);
    }

    /**
     * 更新一条
     * @param plcCaseInfo plcCaseInfo
     */
    public void plcOneUpdate(PlcCaseInfo plcCaseInfo){
        plcCaseInfoMapper.plcOneUpdate(plcCaseInfo);
    }
}
