package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowVersionQueryService;
import cn.caijiajia.textengine.chat.graph.admin.service.assembler.VersionAssembler;
import cn.caijiajia.textengine.chat.graph.common.constant.SamplingConfigType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowSamplingConfigMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.common.req.api.csflow.VersionGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionListReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionSamplingGetReq;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionListResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionSamplingGetResp;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 流程版本查询服务实现。
 * <p>
 * 负责所有版本的读操作：列表查询、详情查询、采样配置查询。
 * 统一使用 Mapper 直接查询，符合 CQRS 读侧简化原则。
 * 复杂的组装逻辑委托给 Assembler 处理。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Slf4j
@Service
public class FlowVersionQueryServiceImpl implements FlowVersionQueryService {

    @Autowired
    private FlowVersionMapper flowVersionMapper;

    @Autowired
    private FlowSamplingConfigMapper flowSamplingConfigMapper;

    @Autowired
    private VersionAssembler versionAssembler;

    @Override
    public PageResp<VersionListResp> listVersions(VersionListReq req) {


        // 启动分页，直接查询VO
        try (Page<VersionListResp> page = PageHelper.startPage(req.getPage(), req.getPageSize())) {
            flowVersionMapper.selectVersionListPage(req.getFlowCode());

            return PageResp.<VersionListResp>builder()
                    .total(page.getTotal()).page(page.getPageNum()).pageSize(page.getPageSize())
                    .items(page.isEmpty() ? Collections.emptyList() : page.getResult())
                    .build();
        }
    }

    @Override
    public VersionGetResp getVersion(VersionGetReq req) {

        // 查询版本
        FlowVersion version = findVersion(req.getFlowCode(), req.getVersion());
        if (version == null) {
            throw new CsFlowBizException(CsFlowErrorCode.VERSION_NOT_FOUND.getCode(),
                    "版本不存在: " + req.getFlowCode() + " v" + req.getVersion());
        }

        // 委托 Assembler 组装响应
        return versionAssembler.assemble(version);
    }

    @Override
    public VersionSamplingGetResp getSamplingConfig(VersionSamplingGetReq req) {

        VersionSamplingGetResp.VersionSamplingGetRespBuilder builder = VersionSamplingGetResp.builder()
                .flowCode(req.getFlowCode())
                .version(req.getVersion());

        String configType = req.getSamplingConfigType();

        // 按需查询：type 有值只查对应类型，无值查所有
        List<FlowSamplingConfig> configs = flowSamplingConfigMapper.selectByFlowCodeAndVersionAndConfigType(
                req.getFlowCode(), req.getVersion(), configType);

        // 按 configType 分组
        Map<String, FlowSamplingConfig> configMap = configs.stream()
                .collect(Collectors.toMap(FlowSamplingConfig::getConfigType, c -> c, (a, b) -> a));

        // 根据请求参数决定填充哪些配置
        if (StringUtils.isBlank(configType) || SamplingConfigType.DRY_RUN.getCode().equals(configType)) {
            FlowSamplingConfig dryRunConfig = configMap.get(SamplingConfigType.DRY_RUN.getCode());
            builder.dryRunConfig(toSamplingConfigDTO(dryRunConfig, true));
        }

        if (StringUtils.isBlank(configType) || SamplingConfigType.GRAY.getCode().equals(configType)) {
            FlowSamplingConfig grayConfig = configMap.get(SamplingConfigType.GRAY.getCode());
            builder.grayConfig(toSamplingConfigDTO(grayConfig, false));
        }

        return builder.build();
    }

    // ==================== 私有方法 ====================

    /**
     * 转换采样配置实体为 DTO。
     *
     * @param config             采样配置实体
     * @param includeDurationDays 是否包含空跑时长字段
     * @return 采样配置 DTO，config 为 null 时返回 null
     */
    private VersionSamplingGetResp.SamplingConfigDTO toSamplingConfigDTO(FlowSamplingConfig config, boolean includeDurationDays) {
        if (config == null) {
            return null;
        }
        VersionSamplingGetResp.SamplingConfigDTO.SamplingConfigDTOBuilder dtoBuilder =
                VersionSamplingGetResp.SamplingConfigDTO.builder()
                        .samplingType(config.getSamplingType())
                        .samplingValue(config.getSamplingValue())
                        .startAt(config.getStartAt())
                        .endAt(config.getEndAt());
        if (includeDurationDays) {
            dtoBuilder.durationDays(config.getDurationDays());
        }
        return dtoBuilder.build();
    }

    /**
     * 根据流程编码和版本号查询版本。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     * @return 版本实体，不存在返回 null
     */
    private FlowVersion findVersion(String flowCode, Integer version) {
        if (StringUtils.isBlank(flowCode) || version == null) {
            return null;
        }
        return flowVersionMapper.selectByFlowCodeAndVersion(flowCode, version);
    }
}
