package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedContactInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContactInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedContactInfoDAO
 */
public interface MedContactInfoDAO extends MedContactInfoMapper {

    void batchInsert(@Param("list") List<MedContactInfo> list);


    void batchUpdateSelective(@Param("list") List<MedContactInfo> list);

    List<MedContactInfo> selectOssInfoByRuleCode(@Param("batchNo")String batchNo, @Param("channel")String channel, @Param("ruleCode") String ruleCode);
}
