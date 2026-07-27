package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowListResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程定义 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface FlowMapper extends BaseMapper<Flow> {

    /**
     * 分页查询流程列表（直接返回VO，避免加载完整实体）。
     * <p>
     * 分页由 PageHelper 拦截处理，无需传入 offset/limit。
     *
     * @param tenantCode   租户编码，必填
     * @param keyword      关键字（模糊匹配 flow_code 或 flow_name），可选
     * @param flowType     流程类型，可选
     * @param flowLevel    流程级别，可选
     * @param bizDomain    业务域，可选
     * @param enableStatus 启停状态，可选
     * @return 流程列表VO
     */
    List<FlowListResp> selectFlowListPage(@Param("tenantCode") String tenantCode,
                                          @Param("keyword") String keyword,
                                          @Param("flowType") String flowType,
                                          @Param("flowLevel") String flowLevel,
                                          @Param("bizDomain") String bizDomain,
                                          @Param("enableStatus") String enableStatus);

    /**
     * 根据流程编码查询流程。
     *
     * @param flowCode 流程编码
     * @return 流程实体，不存在返回 null
     */
    Flow selectByFlowCode(@Param("flowCode") String flowCode);
}
