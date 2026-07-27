package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseTurnRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Vinson
 * @version 1.0
 * @description: 案件流转记录服务
 * @date 2024/8/6 21:46
 */

@Slf4j
@Service
public class CaseTurnRecordService {

    @Resource
    private MedCaseTurnRecordDAO medCaseTurnRecordDAO;



    /**
     * 保存案件流转记录
     * @param caseTurnRecord 案件记录
     */
    public void saveCaseTurnRecord(MedCaseTurnRecord caseTurnRecord) {
        medCaseTurnRecordDAO.insertSelective(caseTurnRecord);
    }

    /**
     * 批量保存案件流转记录
     * @param caseTurnRecords 案件记录集合
     */
    public void saveAllCaseTurnRecord(List<MedCaseTurnRecord> caseTurnRecords) {
        if (caseTurnRecords == null || caseTurnRecords.isEmpty()) {
            //没有数据就跳出
            return;
        }
        int batchSize = 300;
        int start = 0;
        int size = batchSize;
        do {
            if (caseTurnRecords.size() - start < size) {
                //不足300数量，重新计算size
                size = caseTurnRecords.size() - start;
            }
            List<MedCaseTurnRecord> subList = caseTurnRecords.subList(start, start + size);
            try {
                medCaseTurnRecordDAO.batchInsert(caseTurnRecords.subList(start, start + size));
            } catch (Exception e) {
                log.error("批量保存调解案件流水失败，开始单个保存:",e);
                subList.stream().forEach(caseTurnRecord -> medCaseTurnRecordDAO.insertSelective(caseTurnRecord));
            }
            start += size;
        } while (start < caseTurnRecords.size());
    }
}
