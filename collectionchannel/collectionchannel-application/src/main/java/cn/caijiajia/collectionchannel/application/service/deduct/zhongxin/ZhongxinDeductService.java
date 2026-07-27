package cn.caijiajia.collectionchannel.application.service.deduct.zhongxin;

import cn.caijiajia.collectionchannel.domain.deduct.SingleManualDeduct;
import cn.caijiajia.collectionchannel.domain.deduct.SingleManualDeductLoan;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductStatus;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductWay;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantDeductApplyDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantDeductApplyRecordDAO;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApply;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyRecord;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 中信扣款
 *
 * @author shijianpeng
 */
@Service
public class ZhongxinDeductService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private TenantDeductApplyDAO tenantDeductApplyDAO;
    @Resource
    private TenantDeductApplyRecordDAO tenantDeductApplyRecordDAO;

    /**
     * 添加扣款申请记录
     *
     * @param singleManualDeduct req
     * @return deductNo
     */
    @Transactional(rollbackFor = Exception.class)
    public String addDeductApplyRecord(SingleManualDeduct singleManualDeduct) {
        String deductNo = singleManualDeduct.getDeductNo();
        String uid = singleManualDeduct.getUid();
        String caseNumber = singleManualDeduct.getCaseNumber();
        String customerName = singleManualDeduct.getCustomerName();
        Date deductDate = singleManualDeduct.getDeductDate();
        String cardId = singleManualDeduct.getCardId();
        String customerRequirement = singleManualDeduct.getCustomerRequirement();
        List<SingleManualDeductLoan> loans = singleManualDeduct.getLoans();
        String tenantCode = singleManualDeduct.getTenantCode();
        Long operatorId = singleManualDeduct.getOperatorId();
        String operatorName = singleManualDeduct.getOperatorName();
        String deductStatus = DeductStatus.PROCESSING.name();
        BigDecimal totalDeductExpectedAmount = new BigDecimal(0);
        for (SingleManualDeductLoan loan : loans) {
            BigDecimal deductExpectedAmount = new BigDecimal(BigDecimalUtils.transformRmb(loan.getOrderDeductAmount()));
            totalDeductExpectedAmount = totalDeductExpectedAmount.add(deductExpectedAmount);
            TenantDeductApplyRecord tenantDeductApplyRecord = new TenantDeductApplyRecord();
            tenantDeductApplyRecord.setDeductNo(deductNo);
            tenantDeductApplyRecord.setLoanNo(loan.getLoanNo());
            tenantDeductApplyRecord.setCardId(cardId);
            tenantDeductApplyRecord.setCardNo(singleManualDeduct.getCardNo());
            tenantDeductApplyRecord.setBankName(singleManualDeduct.getBankName());
            tenantDeductApplyRecord.setDeductExpectedAmount(deductExpectedAmount);
            tenantDeductApplyRecord.setDeductStatus(deductStatus);
            tenantDeductApplyRecord.setTenantCode(tenantCode);
            tenantDeductApplyRecordDAO.insertSelective(tenantDeductApplyRecord);
        }
        TenantDeductApply tenantDeductApply = new TenantDeductApply();
        tenantDeductApply.setDeductNo(deductNo);
        tenantDeductApply.setDeductDate(deductDate);
        tenantDeductApply.setUid(uid);
        tenantDeductApply.setCaseNumber(caseNumber);
        tenantDeductApply.setCustomerName(customerName);
        tenantDeductApply.setChannelCustNo(singleManualDeduct.getChannelCustNo());
        tenantDeductApply.setCustomerRequirement(customerRequirement);
        tenantDeductApply.setDeductWay(DeductWay.MANUAL_DEDUCT.name());
        tenantDeductApply.setDeductExpectedAmount(totalDeductExpectedAmount);
        tenantDeductApply.setDeductStatus(deductStatus);
        tenantDeductApply.setTenantCode(tenantCode);
        tenantDeductApply.setOperatorId(operatorId);
        tenantDeductApply.setOperatorName(operatorName);
        tenantDeductApplyDAO.insertSelective(tenantDeductApply);
        return deductNo;
    }

    /**
     * 更新扣款申请为失败
     *
     * @param deductNo     扣款流水号
     * @param deductResult deductResult
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateDeductApplyFailure(String deductNo, String deductResult) {
        TenantDeductApply tenantDeductApply = tenantDeductApplyDAO.selectByDeductNo(deductNo);
        tenantDeductApply.setDeductStatus(DeductStatus.FAILURE.name());
        tenantDeductApply.setDeductResult(deductResult);
        tenantDeductApplyDAO.updateByPrimaryKeySelective(tenantDeductApply);
        List<TenantDeductApplyRecord> tenantDeductApplyRecordList = tenantDeductApplyRecordDAO.selectByDeductNo(deductNo);
        tenantDeductApplyRecordList.forEach(tenantDeductApplyRecord -> {
            tenantDeductApplyRecord.setDeductStatus(DeductStatus.FAILURE.name());
            tenantDeductApplyRecord.setDeductResult(deductResult);
            tenantDeductApplyRecordDAO.updateByPrimaryKeySelective(tenantDeductApplyRecord);
        });
    }

}
