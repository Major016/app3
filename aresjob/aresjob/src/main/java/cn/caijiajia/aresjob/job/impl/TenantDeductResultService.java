package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.collectionchannel.dao.TenantDeductApplyDAO;
import cn.caijiajia.aresjob.collectionchannel.dao.TenantDeductApplyRecordDAO;
import cn.caijiajia.aresjob.collectionchannel.domain.TenantDeductApply;
import cn.caijiajia.aresjob.collectionchannel.domain.TenantDeductApplyRecord;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.TenantDeductResultContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.BigDecimalUtils;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductStatus;
import cn.caijiajia.collectionchannel.dto.req.deduct.DeductResultReq;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductResultResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 扣款申请记录补偿Job
 *
 * @author shijianpeng
 */
@Service
public class TenantDeductResultService extends CollectionAbstractService<TenantDeductResultContext, String> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private TenantDeductApplyDAO tenantDeductApplyDAO;
    @Resource
    private TenantDeductApplyRecordDAO tenantDeductApplyRecordDAO;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private Configs configs;

    @Override
    public boolean isExecute(TenantDeductResultContext tenantDeductResultContext) {
        return true;
    }

    @Override
    public String getBatchNo(TenantDeductResultContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<String> getData(String batchNo, TenantDeductResultContext context) {
        List<String> deductNoList = context.getDeductNoList();
        if (CollectionUtils.isNotEmpty(deductNoList)) {
            return deductNoList;
        }
        LocalDateTime localDateTime = LocalDateTime.now().minusHours(configs.getTenantDeductConfig().getDeductResultQueryIntervalHour());
        Date deductDateStart = DateUtil.localDateTime2date(localDateTime);
        Date deductDateEnd = new Date();
        return tenantDeductApplyDAO.selectNeedDealDeductNo(deductDateStart, deductDateEnd, context.getShardingTotal(), context.getShardingItem());
    }

    @Override
    public void dealData(TenantDeductResultContext context, List<String> list) {
        list.forEach(this::tryGetDeductResult);
    }

    /**
     * 尝试获取扣款结果
     *
     * @param deductNo 扣款流水号
     */
    private void tryGetDeductResult(String deductNo) {
        try {
            this.updateQueryCount(deductNo);
            this.getDeductResult(deductNo);
        } catch (Exception e) {
            logger.error("error,deductNo:{}", deductNo, e);
        }
    }

    /**
     * 更新次数
     *
     * @param deductNo 扣款流水号
     */
    private void updateQueryCount(String deductNo) {
        TenantDeductApply tenantDeductApply = tenantDeductApplyDAO.selectByDeductNo(deductNo);
        tenantDeductApplyDAO.updateQueryCount(tenantDeductApply.getId());
    }

    /**
     * 获取扣款结果
     *
     * @param deductNo 扣款流水号
     */
    private void getDeductResult(String deductNo) {
        TenantDeductApply tenantDeductApply = tenantDeductApplyDAO.selectByDeductNo(deductNo);
        DeductResultReq req = new DeductResultReq();
        req.setDeductNo(deductNo);
        req.setTenantCode(tenantDeductApply.getTenantCode());
        DeductResultResp resp = collectionChannelFeignClient.getDeductResult(req);
        if (resp == null) {
            return;
        }
        List<DeductRecordDetailVO> details = resp.getDetails();
        if (CollectionUtils.isEmpty(details)) {
            return;
        }
        int sucNum = 0;
        int failNum = 0;
        BigDecimal deductSuccessAmount = resp.getDeductSuccessAmount();
        Map<String, List<DeductRecordDetailVO>> detailsByLoanNoList = details.stream()
                .collect(Collectors.groupingBy(DeductRecordDetailVO::getLoanNo));
        List<TenantDeductApplyRecord> tenantDeductApplyRecordList = tenantDeductApplyRecordDAO.selectByDeductNo(deductNo);
        int totalNum = tenantDeductApplyRecordList.size();
        for (TenantDeductApplyRecord tenantDeductApplyRecord : tenantDeductApplyRecordList) {
            List<DeductRecordDetailVO> deductRecordDetailVOList = detailsByLoanNoList.get(tenantDeductApplyRecord.getLoanNo());
            if (CollectionUtils.isEmpty(deductRecordDetailVOList)) {
                continue;
            }
            DeductRecordDetailVO deductRecordDetailVO = deductRecordDetailVOList.get(0);
            String deductStatus = deductRecordDetailVO.getDeductStatus();
            if (DeductStatus.SUCCESS.name().equals(deductStatus)) {
                sucNum++;
            }
            if (DeductStatus.FAILURE.name().equals(deductStatus)) {
                failNum++;
            }
            tenantDeductApplyRecord.setDeductStatus(deductStatus);
            tenantDeductApplyRecord.setDeductResult(deductRecordDetailVO.getDeductResult());
            tenantDeductApplyRecord.setDeductSuccessAmount(BigDecimalUtils.transformYuan2Points(deductRecordDetailVO.getDeductSuccessAmount()));
            tenantDeductApplyRecordDAO.updateByPrimaryKeySelective(tenantDeductApplyRecord);
        }
        tenantDeductApply.setDeductStatus(this.getTotalDeductStatus(totalNum, sucNum, failNum));
        tenantDeductApply.setDeductSuccessAmount(BigDecimalUtils.transformYuan2Points(deductSuccessAmount));
        tenantDeductApplyDAO.updateByPrimaryKeySelective(tenantDeductApply);
    }

    @Override
    public void postExecute(TenantDeductResultContext tenantDeductResultContext) {
    }

    @Override
    public int dataSplitQuantity() {
        return 100;
    }

    /**
     * 根据成功失败情况判断扣款总状态
     *
     * @param totalNum totalNum
     * @param sucNum   sucNum
     * @param failNum  failNum
     * @return String
     */
    private String getTotalDeductStatus(int totalNum, int sucNum, int failNum) {
        if (sucNum == totalNum) {
            return DeductStatus.SUCCESS.name();
        }
        if (failNum == totalNum) {
            return DeductStatus.FAILURE.name();
        }
        return DeductStatus.PART_SUCCESS.name();
    }
}
