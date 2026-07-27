package cn.caijiajia.aresplus.application.listener.event.impl.reduction;

import cn.caijiajia.aresplus.application.listener.event.AbstractEventBusListener;
import cn.caijiajia.aresplus.application.service.reduction.ReductionService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.model.event.ReductionNotaryApplyResultEvent;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionApply;
import com.google.common.eventbus.AllowConcurrentEvents;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 减免-赋强公证申请结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class ReductionNotaryApplyResultListener extends AbstractEventBusListener {
    @Resource
    private ReductionService reductionService;
    /**
     * 处理减压公证申请结果事件的执行方法。
     *
     * @param event 代表减压公证申请结果的事件对象。此参数用于传递事件的详细信息，包括申请的结果状态和相关数据。
     *              通过分析这些信息，方法可以执行相应的逻辑操作，如记录日志、更新数据库状态等。
     *
     * 本方法不返回任何值，其主要作用是处理传入的减压公证申请结果事件，并根据结果执行相应的业务逻辑。
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(ReductionNotaryApplyResultEvent event) {
        log.info("减免赋强公证发起结果事件-start，event:{}", JsonUtil.writeValueAsString(event));
        PlcReductionApply plcReductionApply = reductionService.notaryApplyResultCallBack(event);
        if (plcReductionApply != null) {
            // 发送赋强公证结果
            String status = event.getStatus();
            reductionService.sendNotaryResultMsg(plcReductionApply, status);
        }
        log.info("减免赋强公证发起结果事件-end，event:{}", JsonUtil.writeValueAsString(event));
    }
}
