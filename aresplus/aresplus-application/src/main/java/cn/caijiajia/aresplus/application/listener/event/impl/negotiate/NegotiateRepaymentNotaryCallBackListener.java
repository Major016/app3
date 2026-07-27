package cn.caijiajia.aresplus.application.listener.event.impl.negotiate;

import cn.caijiajia.aresplus.application.listener.event.AbstractEventBusListener;
import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.model.event.NotaryCallBackEvent;
import com.google.common.eventbus.AllowConcurrentEvents;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * NegotiateRepaymentNotaryCallBackListener
 * @author shijianpeng
 */
@Component
@Slf4j
public class NegotiateRepaymentNotaryCallBackListener extends AbstractEventBusListener {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;

    /**
     * 执行给定的公证回调事件。
     *
     * @param event 公证回调事件对象，包含回调所需的所有数据和状态。
     *              该参数用于执行特定的公证操作，例如数据验证、签名等。
     *              具体操作取决于事件类型和配置。
     *
     * 本方法不返回任何结果，其主要作用是触发并执行与特定公证事件相关联的操作。
     * 执行结果可能通过回调机制、日志记录或其他机制进行处理和反馈。
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(NotaryCallBackEvent event) {
        log.info("协商还款赋强公证Callback事件-start，event:{}", JsonUtil.writeValueAsString(event));
        negotiateRepaymentService.notaryCallBack(event);
        log.info("协商还款赋强公证Callback事件-end，event:{}", JsonUtil.writeValueAsString(event));
    }

}
