package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.resp.DataDict;
import cn.caijiajia.textengine.common.resp.EnumOptionResp;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 流程常量服务接口。
 * <p>
 * 提供流程相关的枚举、字典数据查询服务。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowConstantService {

    /**
     * 获取流程级别列表。
     *
     * @return 流程级别列表
     */
    List<DataDict> getFlowLevels();

    /**
     * 获取业务域列表。
     * <p>
     * 从配置中心获取业务域配置列表。
     *
     * @return 业务域列表
     */
    List<DataDict> getBizDomains();

    /**
     * 获取结束原因列表。
     *
     * @return 结束原因列表
     */
    List<DataDict> getEndReasons();

    /**
     * 获取节点类型列表。
     *
     * @return 节点类型列表
     */
    List<DataDict> getNodeTypes();

    /**
     * 获取枚举常量配置。
     * <p>
     * 从配置中心获取枚举常量配置。type 为空时返回所有枚举，有值时返回指定类型的枚举选项。
     *
     * @param types 枚举类型列表，为空则返回全部
     * @return 枚举常量映射（key 为枚举类型，value 为选项列表）
     */
    Map<String, List<EnumOptionResp>> getEnumConstants(Set<String> types);
}
