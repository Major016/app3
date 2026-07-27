package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.VersionGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionListReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionSamplingGetReq;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionListResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionSamplingGetResp;

/**
 * 流程版本查询服务接口。
 * <p>
 * 负责所有版本的读操作：列表查询、详情查询、采样配置查询。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowVersionQueryService {

    /**
     * 分页查询版本列表。
     *
     * @param req 查询条件（流程编码）
     * @return 版本分页列表
     */
    PageResp<VersionListResp> listVersions(VersionListReq req);

    /**
     * 获取版本详情。
     *
     * @param req 查询条件（流程编码、版本号）
     * @return 版本详情
     */
    VersionGetResp getVersion(VersionGetReq req);

    /**
     * 查询采样配置。
     *
     * @param req 查询采样配置请求
     * @return 采样配置
     */
    VersionSamplingGetResp getSamplingConfig(VersionSamplingGetReq req);
}
