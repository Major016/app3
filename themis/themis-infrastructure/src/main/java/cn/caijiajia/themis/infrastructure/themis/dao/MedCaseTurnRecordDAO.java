package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseTurnRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedCaseTurnRecordDAO
 * @author qiumingli
 * @create 2024-07-31 16:04
 */
public interface MedCaseTurnRecordDAO extends MedCaseTurnRecordMapper {

    /**
     * 批量插入
     *
     * @param list the list
     */
    void batchInsertSelective(@Param("list") List<MedCaseTurnRecord> list);



    /**
     * Batch insert int.
     *
     * @param caseTurnRecords the case turn records
     * @return the int
     */
    void batchInsert(@Param("caseTurnRecords") List<MedCaseTurnRecord> caseTurnRecords);
}
