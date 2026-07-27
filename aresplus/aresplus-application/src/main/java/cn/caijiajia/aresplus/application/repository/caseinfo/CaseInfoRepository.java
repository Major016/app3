package cn.caijiajia.aresplus.application.repository.caseinfo;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * CaseInfoRepository
 */
@Slf4j
@Repository
public class CaseInfoRepository {

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;


    /**
     * 根据案件编号查找案件信息。
     *
     * @param caseNo 案件的编号，用于查询特定案件的信息。
     * @return CaseInfo 返回匹配的案件信息对象，如果没有找到匹配的案件，则返回null。
     */
    public CaseInfo findByCaseNumber(String caseNo){
        Condition<CaseInfo> graphCondition = new Condition<>(CaseInfo.class);
        graphCondition.and().andEqual(CaseInfo::getCaseNumber, caseNo);
        return plcCaseInfoMapper.findOne(graphCondition);
    }


    /**
     * 根据案例信息的唯一标识符uid查找并返回案例信息。
     *
     * @param uid 案例信息的唯一标识符，用于在数据库或存储系统中定位特定的案例信息。
     * @return 返回匹配给定uid的案例信息对象。如果没有找到匹配的案例信息，则返回null。
     */
    public CaseInfo findByCaseInfo(String uid){
        Condition<CaseInfo> graphCondition = new Condition<>(CaseInfo.class);
        graphCondition.and().andEqual(CaseInfo::getUid, uid);
        return plcCaseInfoMapper.findOne(graphCondition);
    }

    /**
     * 批量更新案件分配状态。
     *
     * @param caseInfoList 案件信息列表，包含需要更新状态的案件。
     * @return 更新成功案件的数量。
     */
    public int batchUpdateAllotStatus(List<CaseInfo> caseInfoList) {
        // 如果集合为空，则直接返回
        if (caseInfoList == null || caseInfoList.isEmpty()){
            return 0;
        }
        return plcCaseInfoMapper.batchUpdateAllotStatus(caseInfoList);
    }
}
