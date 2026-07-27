package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedCustInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCustInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MedCustInfoDAO extends MedCustInfoMapper {

    MedCustInfo getMedCustInfoByMedSerial(@Param("medSerial") String medSerial);

    /**
     * Batch insert selective.
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<MedCustInfo> list);


    /**
     * 批量更新
     * @param list
     */
    void batchUpdateSelective(@Param("list") List<MedCustInfo> list);

    List<MedCustInfo> selectOssInfoByRuleCode(@Param("batchNo")String batchNo, @Param("channel")String channel, @Param("ruleCode") String ruleCode);


}
