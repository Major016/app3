package cn.caijiajia.collection.service.foticUpload;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.collection.bo.ContentBuilder;
import cn.caijiajia.collection.bo.FoticUploadParam;
import cn.caijiajia.collection.constant.FoticUploadDataEnum;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshot;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshotExample;
import cn.caijiajia.collection.datahub.mapper.LoanFStagePlanDaySnapshotMapper;
import cn.caijiajia.collection.domain.FoticUploadOrder;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class RealPlanInfoProcess extends AbstractPipelineProcess {
    @Autowired
    private FoticUploadService foticUploadService;
    @Autowired
    private LoanFStagePlanDaySnapshotMapper stagePlanMapper;
    @Autowired
    private RepayDetailProcess repayDetailProcess;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        List<FoticUploadOrder> orderList = foticUploadService.getUploadOrderList(param.getBatchNo());

        List<String> realPlanList = Lists.newArrayList();
        for (FoticUploadOrder foticUploadOrder : orderList) {
            LoanFStagePlanDaySnapshotExample example = new LoanFStagePlanDaySnapshotExample();
            example.createCriteria().andOrdNoEqualTo(foticUploadOrder.getStageOrderNo());
            example.setOrderByClause("stg_no");
            List<LoanFStagePlanDaySnapshot> stagePlanList = stagePlanMapper.selectByExample(example);

            Integer leftAmount = foticUploadOrder.getAmount();
            Integer startStage = findSettleUpStartStage(stagePlanList);
            for (int i = 0; i < startStage; i++) {
                leftAmount -= stagePlanList.get(i).getPrcAmt();
                String content = genRealPlanContent(stagePlanList.get(i), param.getEndDate(), foticUploadOrder.getAmount(), leftAmount);
                realPlanList.add(content);
            }

            Integer settleUpPrincipal = 0;
            Integer settleUpFee = 0;
            Integer settleUpInterest = 0;
            Integer settleUpLateFee = 0;
            for (int i = stagePlanList.size() - 1; i >= startStage ; i--) {
                settleUpPrincipal += stagePlanList.get(i).getPrcAmt();
                settleUpFee += stagePlanList.get(i).getFee();
                settleUpInterest += stagePlanList.get(i).getItsFee();
                settleUpLateFee += stagePlanList.get(i).getLatFee();
                String content;
                if (i == startStage) {
                    content = genSettleUpPlanContent(stagePlanList.get(i), param.getEndDate(), foticUploadOrder.getAmount(),
                            settleUpPrincipal, settleUpFee, settleUpInterest, settleUpLateFee);
                } else {
                    content = genEmptyPlanContent(stagePlanList.get(i), param.getEndDate(), foticUploadOrder.getAmount());
                }
                realPlanList.add(content);
            }
        }

        String originPlanFile = FoticUploadDataEnum.REAL_PLAN_INFO.getFileName() + "_"
                + DateUtils.convert2Str(new Date()) + "_" + String.format("%02d", param.getBatchNo());
        foticUploadService.upload(realPlanList, originPlanFile);
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(repayDetailProcess).build();
    }

    private String genRealPlanContent(LoanFStagePlanDaySnapshot stagePlan, Date endDate, Integer orderPrincipal, Integer restPrincipal) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(stagePlan.getOrdNo())
                .appendWithComma(stagePlan.getStgTot())
                .appendWithComma(stagePlan.getStgNo())
                .appendWithComma(DateUtils.convert2Str(stagePlan.getRepDte()))
                .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt()))
                .appendWithComma(CommonUtils.fenToYuan(stagePlan.getFee()))
                .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt() + stagePlan.getFee()))
                .appendWithComma(CommonUtils.fenToYuan(stagePlan.getItsFee()))
                .appendWithComma(CommonUtils.fenToYuan(stagePlan.getLatFee()))
                .appendWithComma(CommonUtils.fenToYuan(orderPrincipal))
                .appendWithComma(CommonUtils.fenToYuan(restPrincipal))
                .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    private String genEmptyPlanContent(LoanFStagePlanDaySnapshot stagePlan, Date endDate, Integer orderPrincipal) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(stagePlan.getOrdNo())
                .appendWithComma(stagePlan.getStgNo())
                .appendWithComma(DateUtils.convert2Str(stagePlan.getRepDte()))
                .appendWithComma(0)
                .appendWithComma(0)
                .appendWithComma(0)
                .appendWithComma(0)
                .appendWithComma(0)
                .appendWithComma(CommonUtils.fenToYuan(orderPrincipal))
                .appendWithComma(0)
                .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    private String genSettleUpPlanContent(LoanFStagePlanDaySnapshot stagePlan, Date endDate, Integer orderPrincipal,
                                          Integer principal, Integer fee, Integer interest, Integer lateFee) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(stagePlan.getOrdNo())
                .appendWithComma(stagePlan.getStgNo())
                .appendWithComma(DateUtils.convert2Str(stagePlan.getRepDte()))
                .appendWithComma(principal)
                .appendWithComma(fee)
                .appendWithComma(principal + fee)
                .appendWithComma(interest)
                .appendWithComma(lateFee)
                .appendWithComma(CommonUtils.fenToYuan(orderPrincipal))
                .appendWithComma(0)
                .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    private Integer findSettleUpStartStage(List<LoanFStagePlanDaySnapshot> stagePlanList) {
        LoanFStagePlanDaySnapshot finialPlan = stagePlanList.get(stagePlanList.size() - 1);
        if (StagePlanStatusEnum.PAY_OFF.toString().equals(finialPlan.getStgStt())) {
            for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
                if (DateUtils.getTimeAtStartOfDay(stagePlan.getRepTim()).equals(DateUtils.getTimeAtEndOfDay(finialPlan.getRepTim()))) {
                    return stagePlan.getStgNo();
                }
            }
        }
        return stagePlanList.size();
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.REAL_PLAN_INFO.toString();
    }
}
