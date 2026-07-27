package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.config.configbean.EnumOptionConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.FlowBizDomain;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowConstantService;
import cn.caijiajia.textengine.common.enums.csflow.FinishReason;
import cn.caijiajia.textengine.common.enums.csflow.FlowLevel;
import cn.caijiajia.textengine.common.enums.csflow.NodeType;
import cn.caijiajia.textengine.common.resp.DataDict;
import cn.caijiajia.textengine.common.resp.EnumOptionResp;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程常量服务实现。
 * <p>
 * 提供流程相关的枚举、字典数据查询服务。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Service
public class FlowConstantServiceImpl implements FlowConstantService {

    @Autowired
    private FlowConfigs flowConfigs;

    @Override
    public List<DataDict> getFlowLevels() {
        return Arrays.stream(FlowLevel.values())
                .map(e -> new DataDict(e.getCode(), e.getDesc()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DataDict> getBizDomains() {
        List<FlowBizDomain> bizDomains = flowConfigs.getBizDomain();
        if (CollectionUtils.isEmpty(bizDomains)) {
            return Collections.emptyList();
        }
        return bizDomains.stream()
                .map(e -> new DataDict(e.getCode(), e.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DataDict> getEndReasons() {
        return Arrays.stream(FinishReason.values())
                .map(e -> new DataDict(e.getCode(), e.getDesc()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DataDict> getNodeTypes() {
        return Arrays.stream(NodeType.values())
                .map(e -> new DataDict(e.getCode(), e.getDesc()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, List<EnumOptionResp>> getEnumConstants(Set<String> types) {
        Map<String, List<EnumOptionConfig>> enumConstants = flowConfigs.getEnumConstants();

        if (enumConstants == null) {
            return Collections.emptyMap();
        }

        if (CollectionUtils.isEmpty(types)) {
            return enumConstants.entrySet().stream()
                    .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), convertToResp(e.getValue())))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        } else {
            Map<String, List<EnumOptionResp>> result = new HashMap<>();

            for (String type : types) {
                List<EnumOptionConfig> enumOptionConfigs = enumConstants.get(type);
                if (enumOptionConfigs == null) {
                    continue;
                }
                result.put(type, convertToResp(enumOptionConfigs));
            }
            return result;
        }

    }

    /**
     * 将配置项转换为响应对象。
     *
     * @param configs 配置项列表
     * @return 响应对象列表
     */
    private List<EnumOptionResp> convertToResp(List<EnumOptionConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return Collections.emptyList();
        }
        return configs.stream()
                .map(c -> EnumOptionResp.builder()
                        .value(c.getValue())
                        .label(c.getLabel())
                        .color(c.getColor())
                        .bg(c.getBg())
                        .iconColor(c.getIconColor())
                        .dashed(c.getDashed())
                        .dashPattern(c.getDashPattern())
                        .hitColor(c.getHitColor())
                        .build())
                .collect(Collectors.toList());
    }
}
