package cn.caijiajia.collection.service.foticUpload;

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
public class OriginPlanInfoProcess extends AbstractPipelineProcess {

    @Autowired
    private FoticUploadService foticUploadService;
    @Autowired
    private LoanFStagePlanDaySnapshotMapper stagePlanMapper;
    @Autowired
    private RealPlanInfoProcess realPlanInfoProcess;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        List<FoticUploadOrder> orderList = foticUploadService.getUploadOrderList(param.getBatchNo());

        List<String> originPlanList = Lists.newArrayList();
        for (FoticUploadOrder foticUploadOrder : orderList) {
            LoanFStagePlanDaySnapshotExample example = new LoanFStagePlanDaySnapshotExample();
            example.createCriteria().andOrdNoEqualTo(foticUploadOrder.getStageOrderNo());
            example.setOrderByClause("stg_no");
            List<LoanFStagePlanDaySnapshot> stagePlanList = stagePlanMapper.selectByExample(example);

            Integer leftAmount = foticUploadOrder.getAmount();
            for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
                leftAmount -= stagePlan.getPrcAmt();
                String content = genOriginPlanContent(stagePlan, param.getEndDate(), foticUploadOrder.getAmount(), leftAmount);
                originPlanList.add(content);
            }
        }
        String originPlanFile = FoticUploadDataEnum.ORIGIN_PLAN_INFO.getFileName() + "_"
                + DateUtils.convert2Str(new Date()) + "_" + String.format("%02d", param.getBatchNo());
        foticUploadService.upload(originPlanList, originPlanFile);
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(realPlanInfoProcess).build();
    }

    private String genOriginPlanContent(LoanFStagePlanDaySnapshot stagePlan, Date endDate, Integer orderPrincipal, Integer restPrincipal) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(stagePlan.getOrdNo())
            .appendWithComma(stagePlan.getStgTot())
            .appendWithComma(stagePlan.getStgNo())
            .appendWithComma(DateUtils.convert2Str(stagePlan.getRepDte()))
            .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt()))
            .appendWithComma(CommonUtils.fenToYuan(stagePlan.getFee()))
            .appendWithComma(CommonUtils.fenToYuan(stagePlan.getPrcAmt() + stagePlan.getFee()))
            .appendWithComma(0)
            .appendWithComma(0)
            .appendWithComma(CommonUtils.fenToYuan(orderPrincipal))
            .appendWithComma(CommonUtils.fenToYuan(restPrincipal))
            .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.ORIGIN_PLAN_INFO.toString();
    }
}
