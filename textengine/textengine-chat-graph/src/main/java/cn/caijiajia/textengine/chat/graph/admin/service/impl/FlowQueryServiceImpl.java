package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowReferenceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.common.req.api.csflow.FlowGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowListReq;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowListResp;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 流程查询服务实现。
 * <p>
 * 负责所有流程的读操作：列表查询、详情查询。
 * 统一使用 Mapper 直接查询，符合 CQRS 读侧简化原则。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Service
public class FlowQueryServiceImpl implements FlowQueryService {

    @Autowired
    private FlowMapper flowMapper;

    @Autowired
    private FlowReferenceMapper flowReferenceMapper;

    @Override
    public PageResp<FlowListResp> listFlows(FlowListReq req) {
        if (req == null) {
            req = new FlowListReq();
        }

        // 启动分页，直接查询VO
        try (Page<FlowListResp> flowPage = PageHelper.startPage(req.getPage(), req.getPageSize())) {
            List<FlowListResp> flowPageResult = flowMapper.selectFlowListPage(
                    StringUtils.trimToNull(req.getTenantCode()),
                    StringUtils.trimToNull(req.getKeyword()),
                    StringUtils.trimToNull(req.getFlowType()),
                    StringUtils.trimToNull(req.getFlowLevel()),
                    StringUtils.trimToNull(req.getBizDomain()),
                    StringUtils.trimToNull(req.getEnableStatus())
            );

            if (flowPageResult.isEmpty()) {
                return PageResp.<FlowListResp>builder()
                        .total(flowPage.getTotal()).page(req.getPage()).pageSize(req.getPageSize()).items(Collections.emptyList())
                        .build();
            }

            // 查询子流程关联的主流程数
            List<String> subFlowCodes = flowPageResult.stream()
                    .filter(f -> FlowType.isSubFlow(f.getFlowType()))
                    .map(FlowListResp::getFlowCode)
                    .collect(Collectors.toList());
            Map<String, Integer> subFlowRefCountMap = querySubFlowMainRefCounts(subFlowCodes);

            // 补充 relatedMainFlowCount 字段
            List<FlowListResp> items = flowPageResult.stream()
                    .peek(f -> f.setRelatedMainFlowCount(subFlowRefCountMap.getOrDefault(f.getFlowCode(), 0)))
                    .collect(Collectors.toList());

            return PageResp.<FlowListResp>builder()
                    .total(flowPage.getTotal()).page(req.getPage()).pageSize(req.getPageSize()).items(items)
                    .build();
        }
    }

    @Override
    public FlowDetailResp getFlowDetail(FlowGetReq req) {
        // 查询 + 数据异常判断
        Flow flow = flowMapper.selectByFlowCode(req.getFlowCode());
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS);
        }

        // 查询子流程关联的主流程数
        Integer relatedMainFlowCount = 0;
        if (FlowType.isSubFlow(flow.getFlowType())) {
            relatedMainFlowCount = flowReferenceMapper.countByTargetCode(
                    flow.getTenantCode(), FlowReferenceType.SUB_FLOW.getCode(), flow.getFlowCode());
        }

        return FlowDetailResp.builder()
                .tenantCode(flow.getTenantCode())
                .flowCode(flow.getFlowCode())
                .flowName(flow.getFlowName())
                .flowType(flow.getFlowType())
                .flowLevel(flow.getFlowLevel())
                .bizDomain(flow.getBizDomain())
                .description(flow.getDescription())
                .enableStatus(flow.getEnableStatus())
                .effectiveVersion(flow.getEffectiveVersion())
                .createdBy(flow.getCreatedBy())
                .createdAt(flow.getCreatedAt())
                .updatedBy(flow.getUpdatedBy())
                .updatedAt(flow.getUpdatedAt())
                .relatedMainFlowCount(relatedMainFlowCount)
                .build();
    }

    /**
     * 批量查询子流程关联的主流程数量。
     * <p>
     * 通过 flow_reference 表查询，统计每个子流程被主流程引用的次数。
     * </p>
     *
     * @param subFlowCodes 子流程编码列表
     * @return flowCode -> refCount 映射
     */
    private Map<String, Integer> querySubFlowMainRefCounts(List<String> subFlowCodes) {
        if (subFlowCodes == null || subFlowCodes.isEmpty()) {
            return Map.of();
        }
        // 使用 FlowReferenceMapper 统计每个子流程的引用数量
        return subFlowCodes.stream()
                .collect(Collectors.toMap(
                        code -> code,
                        code -> flowReferenceMapper.countByTargetCode(
                                null, FlowReferenceType.SUB_FLOW.getCode(), code),
                        (a, b) -> a
                ));
    }
}
