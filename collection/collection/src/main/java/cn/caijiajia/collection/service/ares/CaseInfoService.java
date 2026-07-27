package cn.caijiajia.collection.service.ares;

import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CaseInfoService {

    @Autowired
    private PlcCaseInfoMapper caseInfoMapper;


    public String getCaseUid(String caseNumber){
        return caseInfoMapper.getCaseUid(caseNumber);
    }


}
