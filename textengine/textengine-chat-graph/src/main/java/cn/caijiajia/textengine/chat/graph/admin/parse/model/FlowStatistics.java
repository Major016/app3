package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowStatisticType;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowStatistic;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 流程统计聚合类。
 * <p>
 * 包含五种统计类型的完整数据：
 * <ul>
 *   <li>STRUCTURE: 结构统计（节点数、连线数、API数）</li>
 *   <li>VENDOR_PARAM: 随路参数定义列表</li>
 *   <li>SLOT_VAR: 会话变量定义列表</li>
 *   <li>API_DATA: API数据定义列表</li>
 *   <li>VAR_REF: 变量引用关系列表</li>
 * </ul>
 * <p>
 * 提供与 FlowStatistic 实体的双向转换方法。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowStatistics {

    /**
     * 结构统计。
     */
    private StructureStatistics structure;

    /**
     * 随路参数定义列表。
     */
    private List<VendorParamDefinition> vendorParams;

    /**
     * 会话变量定义列表。
     */
    private List<SlotVarDefinition> slotVars;

    /**
     * API数据定义列表。
     */
    private List<ApiDataDefinition> apiDataList;

    /**
     * 变量引用关系列表。
     */
    private List<VarReference> varReferences;

    // ==================== 转换方法 ====================

    /**
     * 转换为 FlowStatistic 实体列表（用于持久化）。
     * <p>
     * 将四种统计类型分别转换为 FlowStatistic 实体，
     * statData 字段为 JSON 字符串格式。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码
     * @param version    版本号
     * @param operator   操作人
     * @return FlowStatistic 实体列表
     */
    public List<FlowStatistic> toFlowStatistics(String tenantCode, String flowCode,
                                                Integer version, String operator) {
        List<FlowStatistic> result = new ArrayList<>();
        Date now = new Date();

        // STRUCTURE
        if (structure != null) {
            FlowStatistic stat = FlowStatistic.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .version(version)
                    .statType(FlowStatisticType.STRUCTURE.getCode())
                    .statData(JSON.toJSONString(structure))
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            result.add(stat);
        }

        // VENDOR_PARAM
        if (CollectionUtils.isNotEmpty(vendorParams)) {
            FlowStatistic stat = FlowStatistic.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .version(version)
                    .statType(FlowStatisticType.VENDOR_PARAM.getCode())
                    .statData(JSON.toJSONString(vendorParams))
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            result.add(stat);
        }

        // SLOT_VAR
        if (CollectionUtils.isNotEmpty(slotVars)) {
            FlowStatistic stat = FlowStatistic.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .version(version)
                    .statType(FlowStatisticType.SLOT_VAR.getCode())
                    .statData(JSON.toJSONString(slotVars))
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            result.add(stat);
        }

        // API_DATA
        if (CollectionUtils.isNotEmpty(apiDataList)) {
            FlowStatistic stat = FlowStatistic.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .version(version)
                    .statType(FlowStatisticType.API_DATA.getCode())
                    .statData(JSON.toJSONString(apiDataList))
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            result.add(stat);
        }

        // VAR_REF
        if (CollectionUtils.isNotEmpty(varReferences)) {
            FlowStatistic stat = FlowStatistic.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .version(version)
                    .statType(FlowStatisticType.VAR_REF.getCode())
                    .statData(JSON.toJSONString(varReferences))
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            result.add(stat);
        }

        return result;
    }

    /**
     * 从 FlowStatistic 实体列表解析。
     * <p>
     * 根据 statType 字段将 statData JSON 字符串解析为对应的类型化对象。
     *
     * @param stats FlowStatistic 实体列表
     * @return FlowStatistics 聚合对象
     */
    public static FlowStatistics fromFlowStatistics(List<FlowStatistic> stats) {
        if (CollectionUtils.isEmpty(stats)) {
            return FlowStatistics.builder().build();
        }

        FlowStatisticsBuilder builder = FlowStatistics.builder();

        for (FlowStatistic stat : stats) {
            String statType = stat.getStatType();
            String statData = stat.getStatData();

            if (StringUtils.isBlank(statData)) {
                continue;
            }

            switch (statType) {
                case "STRUCTURE":
                    builder.structure(JSON.parseObject(statData, StructureStatistics.class));
                    break;
                case "VENDOR_PARAM":
                    builder.vendorParams(JSON.parseArray(statData, VendorParamDefinition.class));
                    break;
                case "SLOT_VAR":
                    builder.slotVars(JSON.parseArray(statData, SlotVarDefinition.class));
                    break;
                case "API_DATA":
                    builder.apiDataList(JSON.parseArray(statData, ApiDataDefinition.class));
                    break;
                case "VAR_REF":
                    builder.varReferences(JSON.parseArray(statData, VarReference.class));
                    break;
                default:
                    break;
            }
        }

        return builder.build();
    }

    /**
     * 获取结构统计，不存在则返回空对象。
     *
     * @return 结构统计
     */
    public StructureStatistics getStructureOrDefault() {
        return structure != null ? structure : StructureStatistics.builder()
                .nodeCount(0)
                .edgeCount(0)
                .apiCount(0)
                .build();
    }
}
