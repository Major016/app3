package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 交互式短信策略模板DML操作
 * @author pengfeng
 * @description 交互式短信策略模板DML操作
 * @version 1.0
 * @date 2024/04/22
 */
public interface AiSmsStrategyTemplateMapper extends BaseMapper<AiSmsStrategyTemplate> {

    /**
     * deleteTest
     * @param id id
     * @return 1 or 0
     */
    int deleteTest(@Param("id") Long id);

    /**
     * selectName
     * @param tenent 租户
     * @return 租户列表
     */
    @Select("SELECT distinct strategy_template_name from ai_sms_strategy_template where tenent = #{tenent}  order by updated_at desc")
    List<String> selectName(@Param("tenent") String tenent);
}