package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.VersionCreateReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDeleteReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDryRunEndReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDryRunStartReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionGraySamplingReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionGrayStartReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionPublishReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionRollbackReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionUpdateReq;
import cn.caijiajia.textengine.common.resp.ResultResp;

/**
 * 流程版本命令服务接口。
 * <p>
 * 负责所有版本的写操作：创建、删除、更新、状态变更（空跑/灰度/发布/回滚）。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowVersionCommandService {

    /**
     * 新建版本。
     *
     * @param req 新建版本请求
     */
    void createVersion(VersionCreateReq req);

    /**
     * 删除版本（仅草稿状态）。
     *
     * @param req 删除版本请求
     */
    void deleteVersion(VersionDeleteReq req);

    /**
     * 更新版本YAML配置（仅草稿状态）。
     *
     * @param req 更新版本请求
     * @return
     */
    ResultResp<Void> updateVersion(VersionUpdateReq req);

    /**
     * 开始空跑（草稿→空跑中）。
     *
     * @param req 开始空跑请求
     */
    void startDryRun(VersionDryRunStartReq req);

    /**
     * 结束空跑（空跑中→空跑结束）。
     *
     * @param req 结束空跑请求
     */
    void endDryRun(VersionDryRunEndReq req);

    /**
     * 开始灰度（空跑结束→灰度中，需有已发布版本）。
     *
     * @param req 开始灰度请求
     */
    void startGray(VersionGrayStartReq req);

    /**
     * 调整灰度采样（状态不变）。
     *
     * @param req 调整灰度采样请求
     */
    void adjustGraySampling(VersionGraySamplingReq req);

    /**
     * 发布版本（空跑结束/灰度中→已发布）。
     *
     * @param req 发布版本请求
     */
    void publishVersion(VersionPublishReq req);

    /**
     * 回滚版本（空跑结束/灰度中→草稿）。
     *
     * @param req 回滚版本请求
     */
    void rollbackVersion(VersionRollbackReq req);
}
