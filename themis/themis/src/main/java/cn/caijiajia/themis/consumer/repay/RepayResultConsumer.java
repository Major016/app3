package cn.caijiajia.themis.consumer.repay;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.themis.application.service.asset.AssetCaseInfoService;
import cn.caijiajia.themis.application.service.law.LawCaseInfoService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RepayResultConsumer
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class RepayResultConsumer implements MessageListener {
    @Resource
    private LawCaseInfoService lawCaseInfoService;
    @Resource
    private AssetCaseInfoService assetCaseInfoService;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.debug("repay message:{}", messageBody);
        // 解析消息体
        RepayApplyResultMsg repayApplyResultMsg = JsonUtil.readValue(messageBody, new TypeReference<RepayApplyResultMsg>() {
        });
        if (repayApplyResultMsg == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        //因为新增了资处案件的监听，
        List<PlanRepayEnhanceDetail> repayEnhanceDetailList = repayApplyResultMsg.getRepayEnhanceDetailList();
        if (CollectionUtils.isEmpty(repayEnhanceDetailList)) {
            log.debug("repayEnhanceDetailList is empty,msg:{}", repayApplyResultMsg);
            return;
        }
        // 获取所有已还清的订单号
        List<String> orderNoList = repayEnhanceDetailList.stream()
                .filter(v -> StringUtils.equals(v.getOrderStatus(), StageOrderStatus.PAY_OFF.name()))
                .map(PlanRepayEnhanceDetail::getOrderNo)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.debug("pay off orderNoList is empty,msg:{}", repayApplyResultMsg);
        } else {
            try {
                List<PlanRepayEnhanceDetail> enhanceDetails = repayEnhanceDetailList.stream()
                        .filter(v -> StringUtils.equals(v.getOrderStatus(), StageOrderStatus.PAY_OFF.name()))
                        .collect(Collectors.toList());
                List<PlanRepayDetail> repayDetailList = repayApplyResultMsg.getRepayDetailList();
                //资处案件
                assetCaseInfoService.payOffCase(orderNoList, enhanceDetails, repayDetailList);
            } catch (Exception e) {
                log.error("assetCaseInfoService.payOffCase error,resultMsg:{}", repayApplyResultMsg, e);
            }
            try {
                //法诉案件
                lawCaseInfoService.payOffCase(orderNoList);
            } catch (Exception e) {
                log.error("lawCaseInfoService.payOffCase error,resultMsg:{}", repayApplyResultMsg, e);
            }
        }
        //资处案件单独的逻辑，只要还款就更新
        RepayStatus status = repayApplyResultMsg.getStatus();
        //SUCCESS成功、PART_SUCCESS部分成功 说明有成功还款的数据
        if (RepayStatus.isSuccess(status) || RepayStatus.isPartSuccess(status)) {
            //剔除已还清的，因为上面处理过
            List<PlanRepayEnhanceDetail> enhanceDetails = repayEnhanceDetailList.stream()
                    .filter(v -> !StringUtils.equals(v.getOrderStatus(), StageOrderStatus.PAY_OFF.name()))
                    .collect(Collectors.toList());
            //看上是否为空，如果为空，则返回
            if (CollectionUtils.isEmpty(enhanceDetails)) {
                log.debug("enhanceDetails is empty,msg:{}", repayApplyResultMsg);
                return;
            }
            try {
                List<PlanRepayDetail> repayDetailList = repayApplyResultMsg.getRepayDetailList();
                //资处案件
                assetCaseInfoService.updateByPayOffCase(enhanceDetails, repayDetailList);
            } catch (Exception e) {
                log.error("assetCaseInfoService.updateByPayOffCase error,resultMsg:{}", repayApplyResultMsg, e);
            }
        }
    }
}
