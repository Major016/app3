package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionRule;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcReductionRuleMapper extends BaseMapper<PlcReductionRule> {

    PlcReductionRule selectByStatus(@Param("status") Integer status);
}