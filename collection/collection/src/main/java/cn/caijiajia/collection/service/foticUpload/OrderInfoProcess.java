package cn.caijiajia.collection.service.foticUpload;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.collection.bo.ContentBuilder;
import cn.caijiajia.collection.bo.FoticUploadParam;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.FoticUploadDataEnum;
import cn.caijiajia.collection.datahub.domain.LoanFStageOrderDaySnapshot;
import cn.caijiajia.collection.datahub.domain.LoanFStageOrderDaySnapshotExample;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshot;
import cn.caijiajia.collection.datahub.domain.LoanFStagePlanDaySnapshotExample;
import cn.caijiajia.collection.datahub.mapper.LoanFStageOrderDaySnapshotMapper;
import cn.caijiajia.collection.datahub.mapper.LoanFStagePlanDaySnapshotMapper;
import cn.caijiajia.collection.domain.FoticUploadOrder;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Component
public class OrderInfoProcess extends AbstractPipelineProcess {

    @Autowired
    private OriginPlanInfoProcess originPlanInfoProcess;
    @Autowired
    private LoanFStagePlanDaySnapshotMapper stagePlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private PersonService personService;
    @Autowired
    private FoticUploadService foticUploadService;
    @Autowired
    private LoanFStageOrderDaySnapshotMapper stageOrderMapper;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        List<FoticUploadOrder> orderList = foticUploadService.getUploadOrderList(param.getBatchNo());

        List<String> contentList = Lists.newArrayList();
        for (FoticUploadOrder foticUploadOrder : orderList) {
            LoanFStageOrderDaySnapshotExample example = new LoanFStageOrderDaySnapshotExample();
            example.createCriteria().andOrdNoEqualTo(foticUploadOrder.getStageOrderNo());
            LoanFStageOrderDaySnapshot stageOrder = stageOrderMapper.selectByExample(example).get(0);
            String content = genOrderContent(stageOrder, param.getEndDate());
            contentList.add(content);
        }

        String fileName = FoticUploadDataEnum.ORDER_INFO.getFileName() + "_"
                + DateUtils.convert2Str(new Date()) + "_" + String.format("%02d", param.getBatchNo());
        foticUploadService.upload(contentList, fileName);

        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(originPlanInfoProcess).build();
    }

    private String genOrderContent(LoanFStageOrderDaySnapshot stageOrder, Date endDate) {
        LoanFStagePlanDaySnapshotExample stagePlanExample = new LoanFStagePlanDaySnapshotExample();
        stagePlanExample.createCriteria().andOrdNoEqualTo(stageOrder.getOrdNo());
        stagePlanExample.setOrderByClause("stg_no desc");
        List<LoanFStagePlanDaySnapshot> stagePlanList = stagePlanMapper.selectByExample(stagePlanExample);
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(stageOrder.getUid()).build();
        List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
        ContentBuilder sb = new ContentBuilder();
        sb.appendWithComma(stageOrder.getOrdNo())
                .appendWithComma(convertStatus(stagePlanList, endDate))
                .appendWithComma(getBusinessType(stageOrder.getBusType()))
                .appendWithComma(DateUtils.convert2Str(stageOrder.getFstItsDat() == null ? stageOrder.getCrtTim() : stageOrder.getFstItsDat()))
                .appendWithComma(DateUtils.convert2Str(stagePlanList.get(0).getRepDte()))
                .appendWithComma(stageOrder.getStgNo())
                .appendWithComma(stageOrder.getStgNo())
                .appendWithComma("3")
                .appendWithComma("1")
                .appendWithComma(CommonUtils.fenToYuan(stageOrder.getPrcAmt()))
                .appendWithComma(new BigDecimal(stageOrder.getFeeRat()).setScale(6, RoundingMode.HALF_UP))
                .appendWithComma(CommonUtils.fenToYuan(getLeftAmount(stagePlanList)))
                .appendWithComma(CommonUtils.fenToYuan(getLeftPrincipalAndFee(stagePlanList)))
                .appendWithComma(stageOrder.getUid())
                .append(DateUtils.convert2Str(endDate));
        if (!CollectionUtils.isEmpty(userApplyInfoResps)) {
            sb.appendWithComma(getProvinceCode(userApplyInfoResps.get(0).getProvince()))
                    .appendWithComma(getCityCode(userApplyInfoResps.get(0).getCity()));
        }

        return sb.toString();
    }

    private String getProvinceCode(String province) {
        return StringUtils.isEmpty(province) || StringUtils.isEmpty(configs.getProvinceCode().getString(province)) ? configs.getProvinceCode().getString("未知")
                : configs.getProvinceCode().getString(province);
    }

    private String getCityCode(String city) {
        return StringUtils.isEmpty(city) || StringUtils.isEmpty(configs.getCityCode().getString(city)) ? configs.getCityCode().getString("未知")
                : configs.getCityCode().getString(city);
    }

    private String getBusinessType(String businessType) {
        if (BusinessTypeEnum.BALANCE_TRANSFER.toString().equals(businessType)) {
            return "代还信用卡";
        } else if (BusinessTypeEnum.CREDIT_TRANSACTION.toString().equals(businessType)) {
            return "还呗白条";
        } else if (BusinessTypeEnum.CASH.toString().equals(businessType)) {
            return "现金贷";
        } else if (BusinessTypeEnum.FANLI_BT.toString().equals(businessType)) {
            return "返利网";
        } else if (BusinessTypeEnum.RONG360_BT.toString().equals(businessType)) {
            return "融360";
        }
        return "";
    }

    private Integer getLeftAmount(List<LoanFStagePlanDaySnapshot> stagePlanList) {
        Integer leftAmount = 0;
        for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
            if (!isPayOff(stagePlan)) {
                leftAmount += stagePlan.getTotAmt();
            }
        }
        return leftAmount;
    }

    private Integer getLeftPrincipalAndFee(List<LoanFStagePlanDaySnapshot> stagePlanList) {
        Integer leftAmount = 0;
        for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
            if (!isPayOff(stagePlan)) {
                leftAmount += stagePlan.getPrcAmt() + stagePlan.getFee();
            }
        }
        return leftAmount;
    }

    /**
     * 1正常结清
     * 2提前结清
     * 3正常
     * 4逾期结束
     * 5逾期未结束
     */
    private String convertStatus(List<LoanFStagePlanDaySnapshot> stagePlanList, Date endDate) {
        if (isPayOff(stagePlanList)) {
            if (stagePlanList.get(0).getRepDte().after(stagePlanList.get(0).getRepTim())) {
                return "2";
            } else {
                return "1";
            }
        }

        if (isExceed(stagePlanList) && endDate.after(stagePlanList.get(0).getRepDte())) {
            return "4";
        }

        for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
            if (isExceed(stagePlan)) {
                return "5";
            }
        }
        return "3";
    }

    private boolean isPayOff(List<LoanFStagePlanDaySnapshot> stagePlanList) {
        for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
            if (!StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getStgStt())) {
                return false;
            }
        }
        return true;
    }

    private boolean isPayOff(LoanFStagePlanDaySnapshot stagePlan) {
        return StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getStgStt());
    }

    private boolean isExceed(LoanFStagePlanDaySnapshot stagePlan) {
        return StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getStgStt())
                && stagePlan.getOvdStt().compareTo("M0") > 0;
    }

    private boolean isExceed(List<LoanFStagePlanDaySnapshot> stagePlanList) {
        for (LoanFStagePlanDaySnapshot stagePlan : stagePlanList) {
            if (!isPayOff(stagePlan) && isExceed(stagePlan)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.ORDER_INFO.toString();
    }
}
