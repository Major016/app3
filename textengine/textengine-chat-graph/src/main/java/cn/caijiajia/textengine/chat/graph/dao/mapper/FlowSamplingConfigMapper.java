package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程版本采样配置 Mapper。
 *
 * @author AI
 * @date 2026-05-09
 */
@Mapper
public interface FlowSamplingConfigMapper extends BaseMapper<FlowSamplingConfig> {

    /**
     * 根据流程编码、版本号和配置类型查询采样配置。
     * <p>
     * configType 为空时查询所有配置，有值时按类型过滤。
     *
     * @param flowCode   流程编码
     * @param version    版本号
     * @param configType 配置类型（可为空）
     * @return 采样配置列表
     */
    List<FlowSamplingConfig> selectByFlowCodeAndVersionAndConfigType(
            @Param("flowCode") String flowCode,
            @Param("version") Integer version,
            @Param("configType") String configType);
}
