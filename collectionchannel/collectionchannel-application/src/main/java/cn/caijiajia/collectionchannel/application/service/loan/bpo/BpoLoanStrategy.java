package cn.caijiajia.collectionchannel.application.service.loan.bpo;

import cn.caijiajia.collectionchannel.application.service.loan.LoanStrategy;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushTobOrderInfoDfMapper;
import cn.caijiajia.collectionchannel.infrastructure.mapper.BpoOrderInfoMtMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobOrderInfoDf;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobOrderInfoDfExample;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoOrderInfoMt;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoOrderInfoMtExample;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单-Bpo模式
 *
 * @author shijianpeng
 */
@Service
public class BpoLoanStrategy extends LoanStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private AdsAppCollectPushTobOrderInfoDfMapper adsAppCollectPushTobOrderInfoDfMapper;

    @Autowired
    private BpoOrderInfoMtMapper bpoOrderInfoMtMapper;
    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }

    @Override
    public LoanResp getLoanList(LoanReq loanReq) {
        List<String> loanNoList = loanReq.getLoanNoList();
        List<LoanVO> loanVOList = loanNoList.stream()
                .map(loanNo -> this.getLoanVo(loanNo))
                .collect(Collectors.toList());
        LoanResp loanResp = new LoanResp();
        loanResp.setLoanVOList(loanVOList);
        return loanResp;
    }

    @Override
    public LoanPageResp getLoanListPage(LoanPageReq req) {
        return null;
    }

    @Override
    public LoanResp getLoanDetailList(LoanDetailReq req) {
        return null;
    }

    @Override
    public LoanStageResp getLoanStage(LoanStageReq loanStageReq) {
        //你我贷没有分期信息
        return null;
    }

    @Override
    public TnqBillRespFeignV2 getBillInfo(BillInfoReq billInfoReq) {
        return null;
    }

    @Override
    public TnqBillRespFeignV2 getBillInfoByCondition(BillInfoByConditionReq billInfoByConditionReq) {
        return null;
    }

    /**
     * 获取订单
     *
     * @param loanNo        订单号
     * @return LoanVO
     */
    private LoanVO getLoanVo(String loanNo) {
        //你我贷查询离线订单信息
        AdsAppCollectPushTobOrderInfoDfExample adsAppCollectPushTobOrderInfoDfExample=new AdsAppCollectPushTobOrderInfoDfExample();
        adsAppCollectPushTobOrderInfoDfExample.createCriteria().andOrderNoEqualTo(loanNo).andTenantCodeEqualTo(super.getTenantCode());
        List<AdsAppCollectPushTobOrderInfoDf> adsAppCollectPushTobOrderInfoDfs=adsAppCollectPushTobOrderInfoDfMapper.selectByExample(adsAppCollectPushTobOrderInfoDfExample);
        LoanVO loanVO = new LoanVO();
        loanVO.setLoanNo(loanNo);
        if (CollectionUtils.isNotEmpty(adsAppCollectPushTobOrderInfoDfs) && adsAppCollectPushTobOrderInfoDfs.size()>0) {
            AdsAppCollectPushTobOrderInfoDf loanInfo=adsAppCollectPushTobOrderInfoDfs.get(0);
            loanVO.setLastRepaymentTime(loanInfo.getLastRepaymentTime());
            loanVO.setOverdueStatus(loanInfo.getOverdueStatus());
            loanVO.setOverdueDays(loanInfo.getOverdueDays().intValue());
            loanVO.setLeftAmount(setRMB(loanInfo.getUnpaidAmount()));
            loanVO.setArrears(setRMB(loanInfo.getOverdueAmount()));
            loanVO.setPrincipal(setRMB(loanInfo.getOverduePrincipal()));
            loanVO.setFee(setRMB(loanInfo.getUnpaidPenalty()));
            loanVO.setInterest(setRMB(loanInfo.getUnpaidInterest()));
            loanVO.setLateFee(setRMB(loanInfo.getUnpaidLateFee()));
            loanVO.setWarrentyFee(setRMB(loanInfo.getUnpaidGuranteeAmount()));
        }
        BpoOrderInfoMtExample bpoOrderInfoMtExample=new BpoOrderInfoMtExample();
        bpoOrderInfoMtExample.createCriteria().andOrderNoEqualTo(loanNo).andTenantCodeEqualTo(super.getTenantCode());
        List<BpoOrderInfoMt> bpoOrderInfoMts=bpoOrderInfoMtMapper.selectByExample(bpoOrderInfoMtExample);
        if(CollectionUtils.isNotEmpty(bpoOrderInfoMts)){
            loanVO.setApplyId(bpoOrderInfoMts.get(0).getApplyId());
            loanVO.setCorporateAccountInfo(bpoOrderInfoMts.get(0).getCorporateAccountInfo());
        }
        return loanVO;
    }


    /**
     * 处理人民币单位:元
     *
     * @return
     */
    private BigDecimal setRMB(BigDecimal amount) {
        if (amount == null) {
            return null;
        }
        if (BigDecimal.ZERO.compareTo(amount) == 0) {
            return BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP);
        } else {
            return amount.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

}
