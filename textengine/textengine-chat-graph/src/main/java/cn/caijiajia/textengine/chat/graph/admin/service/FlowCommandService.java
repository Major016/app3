package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.FlowCreateReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowDeleteReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowDisableReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowEnableReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowUpdateReq;

/**
 * 流程命令服务接口。
 * <p>
 * 负责所有流程的写操作：创建、删除、启停、修改。
 * 仅执行增删改事务操作，不包含任何查询逻辑。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowCommandService {

    /**
     * 新建流程。
     *
     * @param req 新建流程请求
     */
    void createFlow(FlowCreateReq req);

    /**
     * 删除流程。仅允许删除无生效版本的流程。
     *
     * @param req 删除流程请求
     */
    void deleteFlow(FlowDeleteReq req);

    /**
     * 启用流程。要求流程至少有一个已发布版本。
     *
     * @param req 启用流程请求
     */
    void enableFlow(FlowEnableReq req);

    /**
     * 停用流程。
     *
     * @param req 停用流程请求
     */
    void disableFlow(FlowDisableReq req);

    /**
     * 修改流程基本信息。
     * <p>
     * 仅允许修改流程名称、机器人级别、业务域、描述，不允许修改流程编码和流程类型。
     *
     * @param req 修改请求
     */
    void updateFlowBasicInfo(FlowUpdateReq req);
}
