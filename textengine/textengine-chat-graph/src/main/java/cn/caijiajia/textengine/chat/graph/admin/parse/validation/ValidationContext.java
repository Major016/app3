package cn.caijiajia.textengine.chat.graph.admin.parse.validation;

import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 校验上下文。
 * <p>
 * 在校验过程中跨节点共享状态，包括节点编码集合、边目标集合、
 * start节点计数等信息。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
public class ValidationContext {

    /** 当前路径（如 nodes[0]、nodes[1].edges[2]） */
    private String currentPath;

    /** 当前节点索引 */
    private int nodeIndex;

    /** 已收集的节点编码集合（用于唯一性校验） */
    private final Set<String> nodeCodes = new LinkedHashSet<>();

    /** 已收集的边目标集合（用于目标存在性校验） */
    private final Set<String> edgeTargets = new LinkedHashSet<>();

    /** 边来源路径映射：target -> 边路径列表（如 nodes[0].edges[0].to） */
    private final Map<String, List<String>> edgeSourcePaths = new LinkedHashMap<>();

    /** 随路变量名称集合（用于唯一性校验） */
    private final Set<String> vendorParamNames = new LinkedHashSet<>();

    /** start节点计数 */
    private int startNodeCount = 0;

    /** start节点编码 */
    private String startNodeCode;

    /**
     * 添加节点编码（检测重复）。
     *
     * @param code 节点编码
     * @return true-添加成功，false-已存在（编码重复）
     */
    public boolean addNodeCode(String code) {
        return nodeCodes.add(code);
    }

    /**
     * 添加边目标。
     *
     * @param target   目标节点编码
     * @param edgePath 边的完整路径（如 nodes[0].edges[0].to）
     */
    public void addTarget(String target, String edgePath) {
        edgeTargets.add(target);
        edgeSourcePaths.computeIfAbsent(target, k -> new ArrayList<>()).add(edgePath);
    }

    /**
     * 获取指定目标节点的边来源路径列表。
     *
     * @param target 目标节点编码
     * @return 边路径列表，不存在时返回空列表
     */
    public List<String> getEdgeSourcePaths(String target) {
        return edgeSourcePaths.getOrDefault(target, Collections.emptyList());
    }

    /**
     * 增加start节点计数。
     */
    public void incrementStartNodeCount() {
        startNodeCount++;
    }

    /**
     * 判断指定节点编码是否为孤立节点（无入边且非start节点）。
     *
     * @param nodeCode 节点编码
     * @return true-孤立节点，false-非孤立节点
     */
    public boolean isOrphanNode(String nodeCode) {
        return !nodeCode.equals(startNodeCode) && !edgeTargets.contains(nodeCode);
    }

    /**
     * 判断指定节点编码是否存在。
     *
     * @param nodeCode 节点编码
     * @return true-存在，false-不存在
     */
    public boolean containsNodeCode(String nodeCode) {
        return nodeCodes.contains(nodeCode);
    }

    /**
     * 重置状态，开始新一轮校验。
     */
    public void reset() {
        currentPath = null;
        nodeIndex = 0;
        nodeCodes.clear();
        edgeTargets.clear();
        edgeSourcePaths.clear();
        vendorParamNames.clear();
        startNodeCount = 0;
        startNodeCode = null;
    }
}
