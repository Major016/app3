package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcHandle;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PlcHandleMapper extends BaseMapper<PlcHandle> {

    /**
     * 根据用户Id查询规则码
     *
     * @param userId userId
     * @return String
     */
    @Select({
            "select",
            "prc.rule_code",
            "from `plc_rule_code` prc",
            "where prc.id in (",
            "select ph.rule_id from plc_handle ph where ph.user_id = #{userId,jdbcType=BIGINT}",
            ")",
            "and prc.status = 'ENABLED'",
            "limit 0, 1"
    })
    String selectRuleCodeByUserId(@Param("userId") Long userId);

    /**
     * 根据用户Id查询规则码
     *
     * @param userId userId
     * @return List<String>
     */
    List<String> selectAllRuleCodeByUserId(@Param("userId") Long userId);

}