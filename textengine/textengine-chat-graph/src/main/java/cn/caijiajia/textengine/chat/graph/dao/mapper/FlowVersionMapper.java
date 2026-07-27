package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionListResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 流程版本 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface FlowVersionMapper extends BaseMapper<FlowVersion> {

    /**
     * 根据流程编码和版本号查询。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     * @return 流程版本
     */
    FlowVersion selectByFlowCodeAndVersion(@Param("flowCode") String flowCode, @Param("version") Integer version);

    /**
     * 查询流程最新生效版本。
     *
     * @param flowCode 流程编码
     * @return 最新生效版本
     */
    FlowVersion selectLatestEffectiveVersion(@Param("flowCode") String flowCode);

    /**
     * 查询流程所有生效版本。
     *
     * @param flowCode 流程编码
     * @return 生效版本列表
     */
    List<FlowVersion> selectEffectiveVersionsByFlowCode(@Param("flowCode") String flowCode);

    /**
     * 联表查询流程生效版本及采样配置。
     * <p>
     * 一次查询返回 flow_version 与 flow_sampling_config 的 LEFT JOIN 结果，
     * 由 Service 层按版本分组组装 Model。
     *
     * @param flowCode 流程编码
     * @return 版本及采样配置的 Map 列表
     */
    List<Map<String, Object>> selectEffectiveVersionsWithSampling(@Param("flowCode") String flowCode);

    /**
     * 分页查询版本列表（直接返回VO）。
     *
     * @param flowCode   流程编码
     * @return 版本列表VO
     */
    List<VersionListResp> selectVersionListPage(@Param("flowCode") String flowCode);

    /**
     * 查询空跑中且已过期的版本列表。
     * <p>
     * 关联 flow_sampling_config 表，查找状态为 DRY_RUN 且最新空跑配置的 endAt 早于指定时间的版本。
     *
     * @param now 当前时间
     * @return 过期的空跑版本列表
     */
    List<FlowVersion> selectExpiredDryRunVersions(@Param("now") Date now);

    /**
     * 获取流程的最大版本号。
     *
     * @param flowCode 流程编码
     * @return 最大版本号，不存在返回 null
     */
    Integer selectMaxVersionByFlowCode(@Param("flowCode") String flowCode);

}
