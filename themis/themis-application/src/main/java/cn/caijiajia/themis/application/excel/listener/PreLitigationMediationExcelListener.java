package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.PreLitigationMediationExcelData;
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
 * The type Pre litigation mediation excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 诉前调解
 */
@Slf4j
public class PreLitigationMediationExcelListener extends ExcelAbstractListener<PreLitigationMediationExcelData> {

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
     * Instantiates a new Pre litigation mediation excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public PreLitigationMediationExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    /**
     * 获取数据容器
     * @return return
     */
    @Override
    List getDataContainers() {
        return dataContainers;
    }

    /**
     * 获取表头定义
     * @return return
     */
    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展", "调解机构","调解号","调解日期","状态","还款方式","还款日期","期数","首次还款金额");
    }


    /**
     * 解析数据
     * @param litigationMediationExcelData litigationMediationExcelData
     * @param analysisContext analysisContext
     */
    @Override
    public void invoke(PreLitigationMediationExcelData litigationMediationExcelData, AnalysisContext analysisContext) {
        log.info("litigationMediationExcelData ExcelData:{}", JSON.toJSONString(litigationMediationExcelData));
        try{
            // 校验
            ExcelFieldValidTool.valid(litigationMediationExcelData);
            // 校验案件进展
            String progressType = litigationMediationExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.LITIGATION_MEDIATION.getDesc().equals(progressType)) {
                clearData();
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.LITIGATION_MEDIATION.getDesc()+"】，请检查！");
            }
            // 校验订单号
            orderNoRepeatability(orderNoContainers,litigationMediationExcelData.getOrderNo());
            // 获取案件进展
            LawCaseProgressInfo lawCaseProgressInfo =lawCaseProgressService.getLawCaseProgressInfo(litigationMediationExcelData.getOrderNo(),progressType,litigationMediationExcelData);
            // 添加案件进展
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("PreLitigationMediationExcelListener",e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.LITIGATION_MEDIATION.getDesc()+"】，请检查！");
            }
            throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + e.getMessage());

        }
    }

    /**
     * 整理数据
     * @param analysisContext analysisContext
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 保存数据
        lawCaseProgressService.saveAndUpdateProgress(dataContainers);
        // 清空数据
        clearData();
    }
}
