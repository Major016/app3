package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryResp;

/**
 * 多轮对话流程管理端查询服务，提供纯配置查询能力。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface ChatGraphAdminQueryService {

    /**
     * 查询指定流程下所有生效中的版本及采样配置。
     * <p>
     * 生效版本指状态为 DRY_RUN、GRAY、PUBLISHED 的版本，一次联表查询返回版本信息
     * 及关联的采样配置（DRY_RUN/GRAY 各一条）。
     *
     * @param req 查询请求，仅需 flowCode
     * @return 生效版本及采样配置列表
     */
    EffectiveFlowQueryResp queryEffectiveFlow(EffectiveFlowQueryReq req);
}
