package cn.caijiajia.collectionchannel.application.service.repay.shuhe;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import cn.caijiajia.collectionchannel.application.service.repay.RepayStrategy;
import cn.caijiajia.collectionchannel.application.util.INameConvertEnumUtils;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.DeductBillInfoVo;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款-数禾
 *
 * @author shijianpeng
 */
@Service
public class ShuHeRepayStrategy extends RepayStrategy {

    @Resource
    private RepayFeignClient repayFeignClient;

    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Resource
    private Configs configs;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public RepayPageResp getRepayList(RepayPageReq repayPageReq) {
        QueryRepayApplyReq queryRepayApplyReq = new QueryRepayApplyReq();
        queryRepayApplyReq.setUid(repayPageReq.getUid());
        queryRepayApplyReq.setRepayStatusList(Optional.ofNullable(repayPageReq.getRepayStatusList()).orElse(Collections.emptyList())
                .stream().map(status -> EnumUtils.getEnum(RepayStatus.class, status)).filter(Objects::nonNull).collect(Collectors.toList()));
        queryRepayApplyReq.setPageNum(repayPageReq.getPageNum());
        queryRepayApplyReq.setPageSize(repayPageReq.getPageSize());
        queryRepayApplyReq.setTimeStart(repayPageReq.getRepayStartTime());
        queryRepayApplyReq.setTimeEnd(repayPageReq.getRepayEndTime());
        queryRepayApplyReq.setStageOrderNo(repayPageReq.getOrderNo());
        RepayPageResp repayPageResp = new RepayPageResp();
        QueryRepayApplyResp queryRepayApplyResp = repayFeignClient.queryRepayApplyForDataManage(queryRepayApplyReq);
        if (queryRepayApplyResp == null || CollectionUtils.isEmpty(queryRepayApplyResp.getRepayApplyVoList())) {
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        List<RepayApplyVo> repayApplyVoList = queryRepayApplyResp.getRepayApplyVoList();
        repayPageResp.setTotal(queryRepayApplyResp.getRecordCount());
        repayPageResp.setPageNum(queryRepayApplyResp.getPage());
        repayPageResp.setPageSize(queryRepayApplyResp.getPageSize());
        List<RepayVO> repayVoList = repayApplyVoList.stream().map(repayApplyVo -> {
            RepayVO repayVO = new RepayVO();
            repayVO.setCreateAt(repayApplyVo.getCreateAt());
            repayVO.setUpdateAt(repayApplyVo.getUpdateAt());
            repayVO.setRepayAmount(BigDecimalUtils.transformRmb(repayApplyVo.getRepayAmount()));
            repayVO.setRepaySuccessAmount(BigDecimalUtils.transformRmb(repayApplyVo.getRepaySuccessAmount()));
            repayVO.setRepayFailureAmount(BigDecimalUtils.transformRmb(repayApplyVo.getRepayFailureAmount()));
            repayVO.setRepayApplyNo(repayApplyVo.getRepayApplyNo());
            repayVO.setStatusDesc(repayApplyVo.getStatusDesc());
            Optional.ofNullable(repayApplyVo.getRepayStatus()).ifPresent(repayStatus -> repayVO.setRepayStatus(repayStatus.getCaption()));
            Optional.ofNullable(repayApplyVo.getRepayWay()).ifPresent(repayWay -> repayVO.setRepayWay(repayWay.getCaption()));
            return repayVO;
        }).collect(Collectors.toList());
        repayPageResp.setData(repayVoList);
        return repayPageResp;
    }

    @Override
    public DeductBillResp getDeductBill(DeductBillReq deductBillReq) {
        QueryDeductBillReq queryDeductBillReq = new QueryDeductBillReq();
        BeanUtils.copyProperties(deductBillReq, queryDeductBillReq);
        queryDeductBillReq.setPageNum(deductBillReq.getPageNum() - 1); // 分页从0开始
        //查询扣款
        QueryDeductBillResp queryDeductBillResp = repayFeignClient.queryDeductBillForDataManage(queryDeductBillReq);

        DeductBillResp deductBillResp = new DeductBillResp();
        deductBillResp.setTotal(queryDeductBillResp.getRecordCount());
        deductBillResp.setPageNum(queryDeductBillResp.getPage());
        deductBillResp.setPageSize(queryDeductBillResp.getPageSize());
        Map<String, String> repayChannel = configs.getRepayChannel();
        Map<String, FundsPartner> fundsPartnerConfig = configs.getFundsPartner();
        LinkedList<DeductBillInfoVo> list = new LinkedList<>();
        queryDeductBillResp.getDeductBillVoList().forEach(res -> {
            DeductBillInfoVo deductBillInfoResponse = new DeductBillInfoVo();
            BeanUtils.copyProperties(res, deductBillInfoResponse);
            String orderNos = Joiner.on(",").join(res.getStageOrderNoList());
            deductBillInfoResponse.setStageOrderNoList(StringUtils.isNotBlank(orderNos) ? orderNos : null);
            deductBillInfoResponse.setRealDeductAmount(new BigDecimal(res.getRealDeductAmount()).divide(new BigDecimal(100)));
            deductBillInfoResponse.setDeductAmount(new BigDecimal(res.getDeductAmount()).divide(new BigDecimal(100)));
            deductBillInfoResponse.setPayType(res.getPayType().getCaption());
            deductBillInfoResponse.setDeductStatus(res.getDeductStatus().getCaption());
            BankEnum bankEnum = INameConvertEnumUtils.convertToEnum(BankEnum.class, res.getAssetBank());
            if (bankEnum != null) {
                deductBillInfoResponse.setAssetBank(bankEnum.getBankName());
            }
            if (PayType.DEBIT_CARD.equals(res.getPayType())) {
                if (StringUtils.isNotBlank(res.getPayInstrumentNo())) {
                    //根据银行号查询银行
                    String bankName = this.getBankName(res.getPayInstrumentNo());
                    deductBillInfoResponse.setBankName(bankName);
                    //银行卡号脱敏
                    String instrumentNo = PrivacyUtil.encryptBankAcct4(res.getPayInstrumentNo(), 4, 4);
                    deductBillInfoResponse.setPayInstrumentNo(instrumentNo);
                }
            }
            //扣款渠道
            String deductionChannel;
            try {
                switch (res.getPayChannel()) {
                    case "PAYMENT":
                        String channel = repayChannel.get(res.getRepayChannel());
                        if (channel == null) {
                            deductionChannel = res.getRepayChannel();
                        } else {
                            deductionChannel = channel;
                        }
                        break;
                    case "DOCKING":
                        FundsPartner fundsPartner = fundsPartnerConfig.get(res.getRepayChannel());
                        if (fundsPartner == null) {
                            deductionChannel = res.getRepayChannel();
                        } else {
                            deductionChannel = fundsPartner.getBankName() + fundsPartner.getAssetName();
                        }
                        break;
                    default:
                        deductionChannel = res.getRepayChannel();
                        break;
                }
            } catch (Exception e) {
                deductionChannel = res.getPayChannel();
            }
            deductBillInfoResponse.setRepayChannel(deductionChannel);
            //PayChannel转换
            String transPayChannel=this.transPayChannel(deductBillInfoResponse.getPayChannel());
            deductBillInfoResponse.setPayChannel(transPayChannel);
            list.add(deductBillInfoResponse);
        });
        deductBillResp.setData(list);
        return deductBillResp;
    }

    /**
     * 获取卡银行名称
     *
     * @param cardNo 卡号
     * @return String
     */
    private String getBankName(String cardNo) {
        CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardNo(cardNo, null, null, false);
        if (cardWrapper == null) {
            return null;
        }
        CardVo card = cardWrapper.getCard();
        if (card == null) {
            return null;
        }
        // 获取银行名称
        return card.getBankName();
    }

    /**
     * 获取扣款通道名称
     *
     * @param payChannel 扣款通道
     * @return String
     */
    public String transPayChannel(String payChannel){
        switch (payChannel){
            case "DOCKING":
                return "资方支付";
            case "PAYMENT":
                return "数禾支付";
            case "TOUTIAO":
                return "今日头条扣款";
            case "SYSTEM":
                return "系统调整";
            case "COUPON":
                return "优惠券抵扣";
            case "AO_OFFLINE":
                return "数禾线下支付";
            case "DOCKING_OFFLINE":
                return "资方线下支付";
            case "ACCOUNT_BALANCE":
                return "溢缴款账户支付";
            default:return payChannel;
        }
    }
}
