package cn.caijiajia.collectionchannel.application.service.repay.zhongxin;

import cn.caijiajia.collectionchannel.application.service.repay.RepayStrategy;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.TxnStatus;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.guaranteefront.common.dto.TxnInfoDto;
import cn.caijiajia.guaranteefront.common.dto.TxnInfoView;
import cn.caijiajia.guaranteefront.common.req.QueryTxnInfoReq;
import cn.caijiajia.guaranteefront.common.resp.QueryTxnInfoResp;
import cn.caijiajia.guaranteefront.feignclient.GuaranteefrontViewFeign;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 还款-中信
 *
 * @author shijianpeng
 */
@Service
public class ZhongXinRepayStrategy extends RepayStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private GuaranteefrontViewFeign guaranteefrontViewFeign;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public RepayPageResp getRepayList(RepayPageReq repayPageReq) {
        String uid = repayPageReq.getUid();
        Date repayStartTime = repayPageReq.getRepayStartTime();
        Date repayEndTime = repayPageReq.getRepayEndTime();
        RepayPageResp repayPageResp = RepayPageResp.success(new RepayPageResp());
        if (repayStartTime == null || repayEndTime == null) {
            logger.info("repayStartTime or repayEndTime is null,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        Integer pageNum = repayPageReq.getPageNum();
        Integer pageSize = repayPageReq.getPageSize();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        String specialCode = tenantCaseExtInfoDAO.selectSpecialCodeByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        QueryTxnInfoReq queryTxnInfoReq = new QueryTxnInfoReq();
        queryTxnInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryTxnInfoReq.setRequestDate(new Date());
        queryTxnInfoReq.setUid(channelCustNo);
        queryTxnInfoReq.setSpecialChannel(specialCode);
        queryTxnInfoReq.setPartnerOrg(super.getPartnerOrg());
        queryTxnInfoReq.setTxTimeStart(repayStartTime);
        queryTxnInfoReq.setTxTimeEnd(repayEndTime);
        queryTxnInfoReq.setPageNum(pageNum);
        queryTxnInfoReq.setPageSize(pageSize);
        QueryTxnInfoResp queryTxnInfoResp = guaranteefrontViewFeign.queryTxnInfo(queryTxnInfoReq);
        if (queryTxnInfoResp == null) {
            logger.info("queryTxnInfoResp is null,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        TxnInfoDto txnInfoDto = queryTxnInfoResp.getTxnInfo();
        if (txnInfoDto == null) {
            logger.info("txnInfoDto is null,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        List<TxnInfoView> txnInfoList = txnInfoDto.getTxnInfoList();
        if (CollectionUtils.isEmpty(txnInfoList)) {
            logger.info("txnInfoList is empty,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        repayPageResp.setTotal((long) txnInfoDto.getTotalCount());
        repayPageResp.setPageNum(pageNum);
        repayPageResp.setPageSize(pageSize);
        repayPageResp.setData(txnInfoList.stream().map(this::assembleRepay).collect(Collectors.toList()));
        return repayPageResp;
    }

    /**
     * 组装还款交易流水
     *
     * @param txnInfoView txnInfoView
     * @return RepayVO
     */
    private RepayVO assembleRepay(TxnInfoView txnInfoView) {
        RepayVO repayVO = new RepayVO();
        repayVO.setLoanNo(txnInfoView.getOrderNo());
        repayVO.setCreateAt(txnInfoView.getRepayDate());
        repayVO.setRepayAmount(BigDecimalUtils.transformRmb(txnInfoView.getRepayAmount()));
        repayVO.setRepaySuccessAmount(BigDecimalUtils.transformRmb(txnInfoView.getRepaySuccessAmount()));
        repayVO.setRepayFailureAmount(BigDecimalUtils.transformRmb(txnInfoView.getRepayFailureAmount()));
        repayVO.setRepayStatus(TxnStatus.getDescByZhongXinCode(txnInfoView.getTxnStatus()));
        repayVO.setRepayWay(txnInfoView.getRepayMode());
        repayVO.setFailDesc(txnInfoView.getTxnDesc());
        repayVO.setRepayApplyNo(txnInfoView.getTxnBizSerial());
        repayVO.setDeductChannel(txnInfoView.getDeductChannel());
        repayVO.setBankName(txnInfoView.getRepayBank());
        repayVO.setCardNo(txnInfoView.getRepayBankCardNo());
        return repayVO;
    }

    @Override
    public DeductBillResp getDeductBill(DeductBillReq deductBillReq) {
        DeductBillResp deductBillResp = new DeductBillResp();
        deductBillResp.initEmptyPage();
        return deductBillResp;
    }

}
