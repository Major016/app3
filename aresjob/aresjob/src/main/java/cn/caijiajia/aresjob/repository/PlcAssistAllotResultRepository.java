package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.ares.dao.PlcAssistAllotResultDAO;
import cn.caijiajia.aresjob.ares.domain.PlcAssistAllotResult;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * PlcAssistAllotResultRepository
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class PlcAssistAllotResultRepository {
    @Resource
    private PlcAssistAllotResultDAO plcAssistAllotResultDAO;
    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private Configs configs;

    /**
     * 保存案件分案结果
     *
     * @param updatePlcCaseInfoRecordList    分案结果集合
     * @param insertPlcCaseTurnRecordList    分案流水集合
     * @param insertPlcAssistAllotResultList 协催分案结果
     * @return boolean
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public boolean saveAllotCaseResult(List<PlcCaseInfoRecord> updatePlcCaseInfoRecordList,
                                       List<PlcCaseTurnRecord> insertPlcCaseTurnRecordList,
                                       List<PlcAssistAllotResult> insertPlcAssistAllotResultList) {
        Integer aresJobSqlBatchSize = configs.getAresJobSqlBatchSize();
        // 案件分案记录
        Lists.partition(updatePlcCaseInfoRecordList, aresJobSqlBatchSize)
                .forEach(itemList -> plcCaseInfoRecordMapper.batchUpdateSelective(itemList));
        // 案件流转流水
        Lists.partition(insertPlcCaseTurnRecordList, aresJobSqlBatchSize)
                .forEach(itemList -> plcCaseTurnRecordMapper.batchInsert(itemList));
        // 批量写入
        this.batchInsert(insertPlcAssistAllotResultList);
        return true;
    }

    /**
     * 批量插入
     *
     * @param insertPlcAssistAllotResultList 协催分案结果
     * @return boolean
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public boolean batchInsert(List<PlcAssistAllotResult> insertPlcAssistAllotResultList) {
        Integer aresJobSqlBatchSize = configs.getAresJobSqlBatchSize();
        // 批量写入
        Lists.partition(insertPlcAssistAllotResultList, aresJobSqlBatchSize)
                .forEach(itemList -> plcAssistAllotResultDAO.batchInsertSelective(itemList));
        return true;
    }

}
