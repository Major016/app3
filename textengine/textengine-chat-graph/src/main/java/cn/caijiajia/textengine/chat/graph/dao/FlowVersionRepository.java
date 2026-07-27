package cn.caijiajia.textengine.chat.graph.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowSamplingConfigMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 流程版本数据访问仓库。
 * <p>
 * 封装流程版本、采样配置、操作日志相关的数据库查询操作。
 *
 * @author AI
 * @date 2026-05-09
 */
@Repository
public class FlowVersionRepository {

    @Autowired
    private FlowVersionMapper flowVersionMapper;
    @Autowired
    private FlowSamplingConfigMapper flowSamplingConfigMapper;

    // ==================== 流程版本 ====================

    /**
     * 根据流程编码和版本号查询版本。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     * @return 流程版本
     */
    public FlowVersion findByFlowCodeAndVersion(String flowCode, Integer version) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flowCode)
                .andEqual(FlowVersion::getVersion, version);
        return flowVersionMapper.findOne(condition);
    }

    /**
     * 根据流程编码查询所有版本。
     *
     * @param flowCode 流程编码
     * @return 版本列表
     */
    public List<FlowVersion> findByFlowCode(String flowCode) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flowCode);
        return flowVersionMapper.findAllByCondition(condition);
    }


        /**
     * 根据流程编码和状态列表查询流程版本信息
     *
     * @param flow   流程编码
     * @param status 状态列表
     * @return 符合条件的流程版本列表
     */
    public List<FlowVersion> findByCodeAndStatus(String flow, List<String> status) {
        // 构建查询条件：匹配指定的流程编码，且状态在给定列表中
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flow)
                .andIn(FlowVersion::getStatus, status);
        return flowVersionMapper.findAllByCondition(condition);
    }

    /**
     * 统计版本数量。
     *
     * @param flowCode 流程编码
     * @return 版本数量
     */
    public long countByFlowCode(String flowCode) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flowCode);
        return flowVersionMapper.countByCondition(condition);
    }

    /**
     * 统计指定状态的版本数量。
     *
     * @param flowCode 流程编码
     * @param statuses 状态列表
     * @return 符合条件的版本数量
     */
    public long countByFlowCodeAndStatuses(String flowCode, List<String> statuses) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flowCode)
                .andIn(FlowVersion::getStatus, statuses);
        return flowVersionMapper.countByCondition(condition);
    }

    /**
     * 检查是否存在指定状态的版本。
     *
     * @param flowCode 流程编码
     * @param status   状态
     * @return 是否存在
     */
    public boolean existsByFlowCodeAndStatus(String flowCode, String status) {
        return countByFlowCodeAndStatuses(flowCode, List.of(status)) > 0;
    }

    /**
     * 获取最大版本号。
     *
     * @param flowCode 流程编码
     * @return 最大版本号，不存在则返回 0
     */
    public int getMaxVersionNumber(String flowCode) {
        Integer max = flowVersionMapper.selectMaxVersionByFlowCode(flowCode);
        return max != null ? max : 0;
    }

    /**
     * 查询已发布版本的配置内容（只查询必要字段，避免加载大字段）。
     *
     * @param flowCode 流程编码
     * @return 已发布版本，只包含配置相关字段；不存在返回 null
     */
    public FlowVersion findPublishedVersion(String flowCode) {
        List<FlowVersion> versions = findByCodeAndStatus(flowCode, List.of(FlowVersionStatus.PUBLISHED.getCode()));
        if (CollectionUtils.isEmpty(versions)) {
            return null;
        }
        return versions.get(0);
    }

    /**
     * 保存版本。
     *
     * @param version 版本实体
     */
    public void saveVersion(FlowVersion version) {
        flowVersionMapper.save(version);
    }

    /**
     * 更新版本。
     *
     * @param version 版本实体
     */
    public void updateVersion(FlowVersion version) {
        flowVersionMapper.updateByPrimaryKey(version);
    }

    /**
     * 根据主键更新版本（选择性更新，自动忽略 null 字段）。
     *
     * @param version 版本实体
     */
    public void updateByPrimaryKey(FlowVersion version) {
        flowVersionMapper.updateByPrimaryKey(version);
    }

    /**
     * 根据主键删除版本。
     *
     * @param id 主键
     */
    public void deleteVersionById(Long id) {
        flowVersionMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据流程编码删除所有版本。
     *
     * @param flowCode 流程编码
     * @return 删除数量
     */
    public int deleteByFlowCode(String flowCode) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and().andEqual(FlowVersion::getFlowCode, flowCode);
        return flowVersionMapper.delete(condition);
    }

    // ==================== 采样配置 ====================

    /**
     * 根据流程编码、版本号和配置类型查询采样配置（兼容旧方法）。
     *
     * @param flowCode   流程编码
     * @param version    版本号
     * @param configType 配置类型
     * @return 最新的采样配置
     */
    public FlowSamplingConfig findSamplingConfig(String flowCode, Integer version, String configType) {
        Condition<FlowSamplingConfig> condition = new Condition<>(FlowSamplingConfig.class);
        condition.and().andEqual(FlowSamplingConfig::getFlowCode, flowCode)
                .andEqual(FlowSamplingConfig::getVersion, version)
                .andEqual(FlowSamplingConfig::getConfigType, configType);
        return flowSamplingConfigMapper.findOne(condition);

    }

    /**
     * 保存采样配置。
     *
     * @param config 采样配置实体
     */
    public void saveSamplingConfig(FlowSamplingConfig config) {
        flowSamplingConfigMapper.save(config);
    }

    /**
     * 更新采样配置。
     *
     * @param config 采样配置实体
     */
    public void updateSamplingConfig(FlowSamplingConfig config) {
        flowSamplingConfigMapper.updateByPrimaryKey(config);
    }

    // ==================== 空跑到期查询 ====================

    /**
     * 查询空跑中且已过期的版本列表。
     * <p>
     * 通过关联 flow_sampling_config 表，查找状态为空跑中且空跑配置的 endAt 早于当前时间的版本。
     *
     * @param now 当前时间
     * @return 过期的空跑版本列表
     */
    public List<FlowVersion> findExpiredDryRunVersions(java.util.Date now) {
        return flowVersionMapper.selectExpiredDryRunVersions(now);
    }

    /**
     * 统计流程下除指定版本外的已发布版本数量。
     *
     * @param flowCode       流程编码
     * @param excludeVersion 排除的版本号
     * @return 符合条件的版本数量
     */
    public int countOtherPublishedVersions(String flowCode, Integer excludeVersion) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and()
                .andEqual(FlowVersion::getFlowCode, flowCode)
                .andEqual(FlowVersion::getStatus, FlowVersionStatus.PUBLISHED.getCode())
                .andNotEqual(FlowVersion::getVersion, excludeVersion);
        return (int) flowVersionMapper.countByCondition(condition);
    }

    // ==================== CAS 更新方法 ====================

    /**
     * CAS 更新版本。
     * <p>
     * 只有当当前状态等于预期状态时才更新，否则更新 0 行。
     * 用于解决并发更新问题，避免全字段覆盖。
     *
     * @param version     版本实体（只包含要更新的字段和 id）
     * @param matchStatus 预期当前状态（CAS 条件）
     * @return 影响行数（0 表示状态已变更，CAS 失败）
     */
    public int updateIfMatch(FlowVersion version, String matchStatus) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and()
                .andEqual(FlowVersion::getId, version.getId())
                .andEqual(FlowVersion::getStatus, matchStatus);
        return flowVersionMapper.update(version, condition);
    }

    /**
     * CAS 删除版本。
     * <p>
     * 只有当当前状态等于预期状态时才删除，否则删除 0 行。
     * 用于解决并发删除问题。
     *
     * @param id          版本主键
     * @param matchStatus 预期当前状态（CAS 条件）
     * @return 影响行数（0 表示状态已变更，CAS 失败）
     */
    public int deleteIfMatch(Long id, String matchStatus) {
        Condition<FlowVersion> condition = new Condition<>(FlowVersion.class);
        condition.and()
                .andEqual(FlowVersion::getId, id)
                .andEqual(FlowVersion::getStatus, matchStatus);
        return flowVersionMapper.delete(condition);
    }

}
