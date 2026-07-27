package cn.caijiajia.collection.service;

import cn.caijiajia.collection.converter.LoanInfoNewItemFeignV2Converter;
import cn.caijiajia.collection.delegator.ChannelCoreFeignClient;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.dto.ChannelInfoResponse;
import cn.caijiajia.collection.dto.LoanInfoNewItemFeignV2Ext;
import cn.caijiajia.collection.form.ApplyAdjustmentAForm;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.form.ManualDeductForm;
import cn.caijiajia.collection.form.RepayTrialForm;
import cn.caijiajia.collection.form.resp.RepayTrialResp;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * Created by xuhualong on 2017/2/23.
 */
@Slf4j
@Component
public class LoanService {
    @Autowired
    private LoanDelegator loanDelegator;

    @Resource
    private TnqBillClientV2 tnqBillClientV2;

    @Resource
    private LoanInfoNewItemFeignV2Converter loanInfoNewItemFeignV2Converter;

    @Autowired
    private ChannelCoreFeignClient channelCoreFeignClient;

    @Resource(name = "delegatorExecutor")
    private ThreadPoolTaskExecutor delegatorExecutor;

    @Resource
    private OrderClient orderClient;

    public static final String LOAN_CORE_RESP_SUCCESS_CODE = "S_000";
    public static final String CHANNEL_CORE_RESP_SUCCESS_CODE = "200";
    public static final String CHANNEL_CORE_RESULT_SUCCESS = "S";

    public CommonResult manualDeduct(ManualDeductForm form) {
        return null;
    }

    /**
     * //TODO  暂时不实现
     *
     * @param form
     * @return
     */
    public CommonResult applyAdjustment(ApplyAdjustmentAForm form) {

        return new CommonResult(true);
    }


    public RepayTrialResp repayTrial(RepayTrialForm form) {

        return loanDelegator.repayTrail(form);
    }

    public void repayTrial(ManualDeductForm form) {


    }

    public TnqBillRespFeignV2 getLoanInfo(String uid){
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus()));
        return tnqBillClientV2.tnqBillV2(tnqBillReqFeign);

    }

    /**
     * 获取loanCore订单信息并添加二级渠道
     * @param billReq
     * @return List<LoanInfoNewItemFeignV2Ext>
     */
    public List<LoanInfoNewItemFeignV2Ext> getLoanCoreDataWithChannelLv2Name(TNQBillReqFeign billReq){
        List<LoanInfoNewItemFeignV2Ext> loanInfoNewItemFeignV2ExtList = new ArrayList<>();
        TnqBillRespFeignV2 tnqBillV2 = tnqBillClientV2.tnqBillV2(billReq);
        if (Objects.isNull(tnqBillV2) || !LOAN_CORE_RESP_SUCCESS_CODE.equals(tnqBillV2.getRespCode())) {
            return loanInfoNewItemFeignV2ExtList;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillV2.getLoanList();
        if(CollectionUtils.isEmpty(loanList)){
            return loanInfoNewItemFeignV2ExtList;
        }

        // 调用channelCore 获取订单二级渠道名称
        CountDownLatch countDownLatch = new CountDownLatch(loanList.size());
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanList) {
            delegatorExecutor.execute(()->{
                try {
                    LoanInfoNewItemFeignV2Ext loanInfoNewItemFeignV2Ext = loanInfoNewItemFeignV2Converter.loanInfoNewItemFeignV2LoanInfoNewItemFeignV2Ext(loanInfoNewItemFeignV2);
                    ChannelInfoResponse channelInfoResponse = channelCoreFeignClient.getChannelInfo(loanInfoNewItemFeignV2Ext.getUid(), loanInfoNewItemFeignV2Ext.getBillNo());
                    if (Objects.equals(channelInfoResponse.getReasonCode(), CHANNEL_CORE_RESP_SUCCESS_CODE) && Objects.equals(channelInfoResponse.getResult(), CHANNEL_CORE_RESULT_SUCCESS)) {
                        loanInfoNewItemFeignV2Ext.setChannelLv2Name(channelInfoResponse.getChannelLv2Name());
                    }
                    loanInfoNewItemFeignV2ExtList.add(loanInfoNewItemFeignV2Ext);
                }catch (Exception e){
                    log.error("订单{}获取二级渠道异常", loanInfoNewItemFeignV2.getBillNo());
                }finally {
                    countDownLatch.countDown();
                }
            });
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("billReq:{}获取二级渠道中断异常", billReq);
        }
        return loanInfoNewItemFeignV2ExtList;
    }

    /**
     * 订单交易流水信息查询
     */
    public TNQOrderRespFeign tnqOrder(List<String> orderNos,List<String> orderTypes,List<String> orderStatus){
        TNQOrderReqFeign tnqOrderReqFeign = new TNQOrderReqFeign();
        if(CollectionUtils.isEmpty(orderNos)){
            return null;
        }
        tnqOrderReqFeign.setBillNoList(orderNos);
        if(CollectionUtils.isNotEmpty(orderTypes)){
            tnqOrderReqFeign.setOrderType(orderTypes.stream().map(e -> OrderType.valueOf(e)).collect(Collectors.toList()));
        }
        if(CollectionUtils.isNotEmpty(orderStatus)){
            tnqOrderReqFeign.setOrderStatus(orderStatus.stream().map(e -> OrderStatus.valueOf(e)).collect(Collectors.toList()));
        }
        return orderClient.tnqOrder(tnqOrderReqFeign);
    }

}
