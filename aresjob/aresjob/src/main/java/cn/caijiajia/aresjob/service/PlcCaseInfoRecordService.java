package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.model.CaseInfoRecordCountDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PlcCaseInfoRecordService {

    @Autowired
    PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    public CaseInfoRecordCountDTO findCountAndAmount(String ruleCode, Long handleId, Long overdueDays) {
        return plcCaseInfoRecordMapper.findCountAndAmount(ruleCode, handleId, overdueDays);
    }

    public Integer findCount(String ruleCode, Long handleId) {
        return plcCaseInfoRecordMapper.findCount(ruleCode, handleId);
    }
}
