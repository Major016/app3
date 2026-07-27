package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcHeccAccountLog;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.PlcHeccAccountLogRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * The type Case info save service.
 *
 * @Author: qijigui
 * @Date: 2018 -09-13 10:40
 * @Description:
 */
@Service("caseInfoSaveService")
public class CaseInfoSaveService {
    private final Logger logger = LoggerFactory.getLogger(CaseInfoSaveService.class);

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Autowired
    private UserRepository userRepository;
    @Resource
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Resource
    private CaseInfoRepository caseInfoRepository;

    /**
     * Get agent info by case number map.
     *
     * @param caseNumber the case number
     * @return the map
     */
    public Map<String,String> getAgentInfoByCaseNumber(String caseNumber){
        // 根据案件编号查询案件信息
        Map<String,String> map = new HashMap<>();
        map.put("agentId","");
        map.put("agentId1","");
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add(caseNumber);
        List<CaseInfoRecord> infoRecordList = caseInfoRecordRepository.findAllByCaseNumber(caseNumbers);
        if(CollectionUtils.isEmpty(infoRecordList)){
            return map;
        }
        CaseInfoRecord caseInfoRecord = infoRecordList.get(0);
        if(caseInfoRecord.getCurrentCollectorId()==null){
            return map;
        }
        // 根据案件编号查询案件信息
        PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordRepository.findByUserId(caseInfoRecord.getCurrentCollectorId());
        if(plcUserAgentRecord!=null){
            map.put("agentId",plcUserAgentRecord.getAgentId());
        }
        Long deptId = userRepository.findDeptByUser(caseInfoRecord.getCurrentCollectorId());
        if(deptId==null){
            return map;
        }
        //根据主催ID查上级
        List<User> adminList = userRepository.findByDeptIdAndIDAdming(deptId, 1);
        if(CollectionUtils.isNotEmpty(adminList)){
            Long userId = adminList.get(0).getId();
            PlcUserAgentRecord agentRecord = plcUserAgentRecordRepository.findByUserId(userId);
            if(agentRecord!=null){
                map.put("agentId1",agentRecord.getAgentId());
            }
            return map;

        }
        // 根据部门查上级
        User user = userRepository.findDeptOwnerBydeptId(deptId);
        if(user!=null){
            PlcUserAgentRecord agentRecord = plcUserAgentRecordRepository.findByUserId(user.getId());
            if(agentRecord!=null){
                map.put("agentId1",agentRecord.getAgentId());
            }
            return map;
        }
        return map;
    }

    /**
     * Get hecc agent info by case number string.
     *
     * @param caseNumber the case number
     * @return the string
     */
    public String getHeccAgentInfoByCaseNumber(String caseNumber){
        // 根据案件编号查询案件信息
       String agentId=null;
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add(caseNumber);
        List<CaseInfoRecord> infoRecordList = caseInfoRecordRepository.findAllByCaseNumber(caseNumbers);
        if(CollectionUtils.isEmpty(infoRecordList)){
            return agentId;
        }
        CaseInfoRecord caseInfoRecord = infoRecordList.get(0);
        if(caseInfoRecord.getCurrentCollectorId()==null){
            return agentId;
        }
        // 根据案件编号查询案件信息
        PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogRepository.findByUserId(caseInfoRecord.getCurrentCollectorId());
        if(plcHeccAccountLog!=null){
            agentId=plcHeccAccountLog.getAgentId();
        }
        return agentId;
    }


    /**
     * getUidByCaseNumber
     *
     * @param caseNumber the case number
     * @return the string
     */
    public String getUidByCaseNumber(String caseNumber){
        // 根据案件编号查询案件信息
        return caseInfoRepository.findUidByCaseNumber(caseNumber);


    }
}


