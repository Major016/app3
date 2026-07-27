package cn.caijiajia.aresplus.application.listener.event.impl.negotiate;

import cn.caijiajia.aresplus.application.listener.event.AbstractEventBusListener;
import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyResultEvent;
import com.google.common.eventbus.AllowConcurrentEvents;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 协商还款-赋强公证申请结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class NegotiateRepaymentNotaryApplyResultListener extends AbstractEventBusListener {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;

    /**
     * 处理公证申请结果事件的执行方法。
     *
     * @param event 公证申请结果事件，携带了公证申请的相关信息和结果状态。
     *              该参数用于方法内对公证申请结果进行处理，例如记录日志、通知申请人等。
     *
     *              该方法不返回任何内容，其主要作用是对传入的公证申请结果事件进行处理。
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(NotaryApplyResultEvent event) {
        log.info("协商还款赋强公证发起结果事件-start，event:{}", JsonUtil.writeValueAsString(event));
        negotiateRepaymentService.notaryApplyResult(event);
        log.info("协商还款赋强公证发起结果事件-end，event:{}", JsonUtil.writeValueAsString(event));
    }

}
