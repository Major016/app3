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
 * 减免结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class ReductionResultListener implements MessageListener {
    @Resource
    private ReductionService reductionService;

    @Override
    public void onMessage(Message message) {
        //{ "uid": "uid", "workOrderNo": "workOrderNo", "bizSerial":"bizSerial","status": "status",
        // "succOrderNos": [ "no1", "no2" ], "failOrderNos": [ "no1", "no2" ] }
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("reduction result,messageBody:{}", messageBody);
        try {
            JSONObject jsonObject = JSONObject.parseObject(messageBody);
            String applyNo = jsonObject.getString("bizSerial");
            String status = jsonObject.getString("status");
            WorkOrderStatusEnum workOrderStatusEnum = WorkOrderStatusEnum.getEnumByBizName(status);
            if (workOrderStatusEnum == null) {
                log.error("status error,applyNo:{},status:{}", applyNo, status);
                return;
            }
            reductionService.reductionResultCallBack(applyNo, workOrderStatusEnum);
        } catch (Exception e) {
            log.error("reduction result error,messageBody:{}", messageBody, e);
        }
    }

}
