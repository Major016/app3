package cn.caijiajia.themis.application.feginClient;

import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoReq;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;


/**
 * The type Feign client wrapper.
 *
 * @author andone1024
 */
@Component
@Slf4j
public class FeignClientWrapper {

    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * Gets tnq bill resp feign v 2.
     *
     * @param orderNo the order no
     * @return tnq bill resp feign v 2
     */
    public TnqBillRespFeignV2 getTnqBillRespFeignV2(String orderNo) {
        BillInfoReq billInfoReq = new BillInfoReq();
        billInfoReq.setLoanNos(Collections.singletonList(orderNo));
        billInfoReq.setTenantCode("shuhe");
        TnqBillRespFeignV2 tnqBillRespFeignV2=null;
        log.info("collectionChannelFeignClient.getBillInfo req:{}", JSON.toJSONString(billInfoReq));
        try{
            tnqBillRespFeignV2=collectionChannelFeignClient.getBillInfo(billInfoReq);
            log.info("collectionChannelFeignClient.getBillInfo resp:{}", JSON.toJSONString(tnqBillRespFeignV2));
        } catch (Exception e){
            log.error("collectionChannelFeignClient.getBillInfo error,orderNo:{}",orderNo,e);
        }
        return tnqBillRespFeignV2;
    }

    /**
     * 获取订单信息
     *
     * @param orderNo 订单号
     * @return LoanInfoNewItemFeignV2 loan info from tnq bill
     */
    public LoanInfoNewItemFeignV2 getLoanInfoFromTnqBill(String orderNo) {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = this.getTnqBillRespFeignV2(orderNo);
        if (tnqBillRespFeignV2 == null || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            return null;
        }
        return tnqBillRespFeignV2.getLoanList().stream().filter(loan -> orderNo.equals(loan.getBillNo())).findFirst().orElse(null);
    }


    /**
     * Create and auto approval approval result resp.
     *
     * @param applyCategory the apply category
     * @param applyInfo     the apply info
     * @return the approval result resp
     */
    public ApprovalResultResp createAndAutoApproval(String applyCategory, Object applyInfo) {
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(applyCategory);
        approvalCreateReq.setApplyUserId(UserContext.get().getUserId());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(applyInfo));
        ApprovalResultResp approvalResp=null;
        log.info("aresPlusFeignClient.createApproval req:{}", JSON.toJSONString(approvalCreateReq));
        try{
             approvalResp = aresPlusFeignClient.createAndAutoApproval(approvalCreateReq);
            log.info("aresPlusFeignClient.createApproval resp:{}", JSON.toJSONString(approvalResp));
        } catch (Exception e){
            log.error("aresPlusFeignClient.createApproval error",e);
        }
        return approvalResp;
    }

}
