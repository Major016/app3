package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.FlowGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowListReq;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowListResp;

/**
 * 流程查询服务接口。
 * <p>
 * 负责所有流程的读操作：列表查询、详情查询。
 * 无事务，仅执行查询操作，性能优化版。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowQueryService {

    /**
     * 分页查询流程列表。
     *
     * @param req 查询条件（关键字、流程类型、级别、业务域、启停状态）
     * @return 分页结果
     */
    PageResp<FlowListResp> listFlows(FlowListReq req);

    /**
     * 查询流程详情。
     *
     * @param req 查询请求
     * @return 流程详情
     */
    FlowDetailResp getFlowDetail(FlowGetReq req);
}
