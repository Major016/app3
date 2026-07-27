package cn.caijiajia.collection.service.foticUpload;

import cn.caijiajia.collection.bo.FoticUploadParam;
import cn.caijiajia.collection.constant.FoticUploadDataEnum;
import cn.caijiajia.collection.datahub.domain.LoanFStageOrderDaySnapshot;
import cn.caijiajia.collection.datahub.domain.LoanFStageOrderDaySnapshotExample;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshot;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshotExample;
import cn.caijiajia.collection.datahub.mapper.LoanFStageOrderDaySnapshotMapper;
import cn.caijiajia.collection.datahub.mapper.LoanFStagePlanDaySnapshotMapper;
import cn.caijiajia.collection.domain.FoticUploadOrder;
import cn.caijiajia.collection.mapper.FoticUploadOrderMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class SelectOrderProcess extends AbstractPipelineProcess {
    private static final List<String> ORDER_STATUS = Lists.newArrayList("LENDING", "PAY_OFF", "EXCEED");
    private static final List<String> BANK_LIST = Lists.newArrayList("HFB", "BOSC", "BQD", "FOTIC", "NOAH", "ZAB", "ZRB", "ZYB");

    @Autowired
    private LoanFStageOrderDaySnapshotMapper stageOrderMapper;
    @Autowired
    private FoticUploadOrderMapper foticUploadOrderMapper;
    @Autowired
    private CustomerInfoProcess customerInfoProcess;
    @Autowired
    private LoanFStagePlanDaySnapshotMapper stagePlanMapper;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        Date orderDate = param.getStartDate();
        while (!orderDate.after(param.getEndDate())) {
            LoanFStageOrderDaySnapshotExample stageOrderExample = new LoanFStageOrderDaySnapshotExample();
            stageOrderExample.createCriteria().andOrdSttIn(ORDER_STATUS).andBnkNamIn(BANK_LIST)
                    .andCrtTimBetween(orderDate, DateUtils.getTimeAtEndOfDay(orderDate));
            List<LoanFStageOrderDaySnapshot> stageOrderList = stageOrderMapper.selectByExample(stageOrderExample);

            List<FoticUploadOrder> uploadOrderList = Lists.newArrayList();
            Integer size = stageOrderList.size() / param.getRateNum();
            int exceedCount = 0;
            for (int i = 0; i < size; i++) {
                Integer random = new Double(Math.floor(Math.random() * (stageOrderList.size() - i))).intValue();
                LoanFStageOrderDaySnapshot stageOrder = stageOrderList.get(random);

                //优化资产，降低逾期率，去掉一些不符合要求的订单
                while (isFalseOrder(stageOrder, exceedCount, param.getExceedCount(), param.getEndDate())) {
                    exceedCount++;
                    random = new Double(Math.floor(Math.random() * (stageOrderList.size() - i))).intValue();
                    stageOrder = stageOrderList.get(random);
                }

                FoticUploadOrder foticUploadOrder = new FoticUploadOrder();
                foticUploadOrder.setBatchNo(param.getBatchNo());
                foticUploadOrder.setStageOrderNo(stageOrder.getOrdNo());
                foticUploadOrder.setUid(stageOrder.getUid());
                foticUploadOrder.setAmount(stageOrder.getPrcAmt());
                foticUploadOrder.setExceedStatus(stageOrder.getOrdStt());
                uploadOrderList.add(foticUploadOrder);

                stageOrderList.set(random, stageOrderList.get(stageOrderList.size() - i - 1));
            }

            if (CollectionUtils.isNotEmpty(uploadOrderList)) {
                foticUploadOrderMapper.batchInsert(uploadOrderList);
            }

            orderDate = new DateTime(orderDate).plusDays(1).toDate();
        }
        return ProcessResult.builder().processExecStatus(PipelineExecStatus.DONE).nextProcess(customerInfoProcess).build();
    }

    private boolean isFalseOrder(LoanFStageOrderDaySnapshot stageOrder, Integer exceedCount, Integer maxCount, Date endDate) {
        return isRefund(stageOrder) || isRepayBeforeLend(stageOrder) || isGreaterThanEndDate(stageOrder, endDate)
                || (stageOrder.getOvdStt().compareTo("M3") >= 0 && exceedCount < maxCount);
    }

    private boolean isRefund(LoanFStageOrderDaySnapshot stageOrder) {
        if (BusinessTypeEnum.CREDIT_TRANSACTION.toString().equals(stageOrder.getBusType())) {
            LoanFStagePlanDaySnapshotExample stagePlanExample = new LoanFStagePlanDaySnapshotExample();
            stagePlanExample.createCriteria().andOrdNoEqualTo(stageOrder.getOrdNo());
            List<LoanFStagePlanDaySnapshot> stagePlanList = stagePlanMapper.selectByExample(stagePlanExample);
            for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
                if ("REFUND".equals(stagePlan.getDedTyp())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isRepayBeforeLend(LoanFStageOrderDaySnapshot stageOrder) {
        LoanFStagePlanDaySnapshotExample stagePlanExample = new LoanFStagePlanDaySnapshotExample();
        stagePlanExample.createCriteria().andOrdNoEqualTo(stageOrder.getOrdNo()).andRepTimLessThan(stageOrder.getFstItsDat() == null ? stageOrder.getCrtTim() : stageOrder.getFstItsDat());
        return stagePlanMapper.countByExample(stagePlanExample) > 0;
    }

    private boolean isGreaterThanEndDate(LoanFStageOrderDaySnapshot stageOrder, Date endDate) {
        LoanFStagePlanDaySnapshotExample stagePlanExample = new LoanFStagePlanDaySnapshotExample();
        stagePlanExample.createCriteria().andOrdNoEqualTo(stageOrder.getOrdNo()).andRepTimGreaterThanOrEqualTo(new DateTime(endDate).plusDays(1).withTimeAtStartOfDay().toDate());
        return stagePlanMapper.countByExample(stagePlanExample) > 0;
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.SELECT_ORDER.toString();
    }
}
