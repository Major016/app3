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
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class RepayDetailProcess extends AbstractPipelineProcess {

    @Autowired
    private FoticUploadService foticUploadService;
    @Autowired
    private LoanFStagePlanDaySnapshotMapper stagePlanMapper;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        List<FoticUploadOrder> orderList = foticUploadService.getUploadOrderList(param.getBatchNo());

        List<String> repayDetailList = Lists.newArrayList();
        for (FoticUploadOrder foticUploadOrder : orderList) {
            LoanFStagePlanDaySnapshotExample example = new LoanFStagePlanDaySnapshotExample();
            example.createCriteria().andOrdNoEqualTo(foticUploadOrder.getStageOrderNo());
            example.setOrderByClause("stg_no");
            List<LoanFStagePlanDaySnapshot> stagePlanList = stagePlanMapper.selectByExample(example);

            Integer leftAmount = foticUploadOrder.getAmount();
            for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
                leftAmount -= stagePlan.getPrcAmt();
                String content = genRepayDetailContent(stagePlan, param.getEndDate(), foticUploadOrder.getAmount(), leftAmount);
                repayDetailList.add(content);
            }
        }

        String originPlanFile = FoticUploadDataEnum.REPAY_DETAIL.getFileName() + "_"
                + DateUtils.convert2Str(new Date()) + "_" + String.format("%02d", param.getBatchNo());
        foticUploadService.upload(repayDetailList, originPlanFile);
        return terminalProcess();
    }

    private String genRepayDetailContent(LoanFStagePlanDaySnapshot stagePlan, Date endDate, Integer orderPrincipal, Integer restPrincipal) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(stagePlan.getOrdNo())
                .appendWithComma(stagePlan.getStgNo());
        if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getStgStt())) {
            contentBuilder.appendWithComma(DateUtils.convert2Str(stagePlan.getRepTim() == null ? stagePlan.getRepDte() : stagePlan.getRepTim()))
                    .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt() + stagePlan.getFee()))
                    .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt()))
                    .appendWithComma(CommonUtils.fenToYuan(stagePlan.getFee()))
                    .appendWithComma(CommonUtils.fenToYuan(stagePlan.getItsFee()))
                    .appendWithComma(0)
                    .appendWithComma(CommonUtils.fenToYuan(stagePlan.getLatFee()))
                    .appendWithComma(0)
                    .appendWithComma(1);
        } else {
            contentBuilder.appendWithComma("")
                    .appendWithComma(0)
                    .appendWithComma(0)
                    .appendWithComma(0)
                    .appendWithComma(0)
                    .appendWithComma(0)
                    .appendWithComma(0)
                    .appendWithComma(0);
            if (StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getStgStt())
                        && stagePlan.getOvdStt().compareTo("M0") > 0) {
                contentBuilder.appendWithComma(0);
            } else {
                contentBuilder.appendWithComma("");
            }
        }
        contentBuilder.appendWithComma(CommonUtils.fenToYuan(orderPrincipal))
                .appendWithComma(CommonUtils.fenToYuan(restPrincipal))
                .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.REPAY_DETAIL.toString();
    }
}
