package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.PreCourtMediationExcelData;
import cn.caijiajia.themis.application.service.law.LawCaseProgressService;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Pre court mediation excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 庭前调解
 */
@Slf4j
public class PreCourtMediationExcelListener extends ExcelAbstractListener<PreCourtMediationExcelData> {

    /**
     * The Data containers.
     */
    List<LawCaseProgressInfo> dataContainers = new ArrayList<>();
    /**
     * The Order no containers.
     */
    Map<String,String> orderNoContainers=new HashMap<>();


    private LawCaseProgressService lawCaseProgressService;
    private Configs configs;

    /**
     * Instantiates a new Pre court mediation excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public PreCourtMediationExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    /**
     * Gets data containers.
     *
     * @return the data containers
     */
    @Override
    List getDataContainers() {
        return dataContainers;
    }

    /**
     * Gets header definition.
     *
     * @return the header definition
     */
    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展", "调解号","调解日期","状态","还款方式","还款日期","期数","首次还款金额");
    }


    /**
     * invoke.
     * @param preCourtMediationExcelData preCourtMediationExcelData
     * @param analysisContext analysisContext
     */
    @Override
    public void invoke(PreCourtMediationExcelData preCourtMediationExcelData, AnalysisContext analysisContext) {
        log.info("PreCourtMediationExcelData ExcelData:{}", JSON.toJSONString(preCourtMediationExcelData));
        try{
            // 校验
            ExcelFieldValidTool.valid(preCourtMediationExcelData);
            String progressType = preCourtMediationExcelData.getProgressType();
            // 校验案件进展
            if (!ExcelFileTemplateEnum.PRE_COURT_MEDIATION.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.PRE_COURT_MEDIATION.getDesc()+"】，请检查！");
            }
            // 校验订单号重复性
            orderNoRepeatability(orderNoContainers,preCourtMediationExcelData.getOrderNo());
            LawCaseProgressInfo lawCaseProgressInfo =lawCaseProgressService.getLawCaseProgressInfo(preCourtMediationExcelData.getOrderNo(),progressType,preCourtMediationExcelData);
            // 封装数据
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("PreCourtMediationExcelListener",e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.PRE_COURT_MEDIATION.getDesc()+"】，请检查！");
            }
            throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + e.getMessage());
        }
    }


    /**
     * Do after all analysed.
     *
     * @param analysisContext the analysis context
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 保存数据
        lawCaseProgressService.saveAndUpdateProgress(dataContainers);
        //
        clearData();
    }
}
