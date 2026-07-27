package cn.caijiajia.textengine.core.executor;

import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.domain.FlowResult;
import reactor.core.publisher.Flux;

/**
 * 流程执行器接口
 * 定义流程执行的标准方法
 */
public interface RobotExecutor {



    /**
     * 执行流程
     * @param context 上下文
     * @return 流程执行结果
     */
    Flux<FlowResult> execute(Context context);


    /**
     * 机器人类型
     *
     * @return 流程类型
     */
    String getRobotType();
}
