package cn.caijiajia.aresplus.consumer.reduction;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.aresplus.application.service.reduction.ReductionService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 减免bpm审批结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class ReductionBpmResultListener implements MessageListener {
    @Resource
    private ReductionService reductionService;

    @Override
    public void onMessage(Message message) {
        //{ "uid": "uid", "workOrderNo": "workOrderNo", "bizSerial":"bizSerial","status": "SUCCESS/FAIL" }
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("reduction bpm,messageBody:{}", messageBody);
        try {
            JSONObject jsonObject = JSONObject.parseObject(messageBody);
            String applyNo = jsonObject.getString("bizSerial");
            String status = jsonObject.getString("status");
            WorkOrderStatusEnum workOrderStatusEnum = WorkOrderStatusEnum.getEnumByBizName(status);
            if (workOrderStatusEnum == null) {
                log.error("status error,applyNo:{},status:{}", applyNo, status);
                return;
            }
            reductionService.reductionBpmResult(applyNo, workOrderStatusEnum);
        } catch (Exception e) {
            log.error("reduction bpm error,messageBody:{}", messageBody, e);
        }
    }

}
