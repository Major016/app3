package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.ApplyForFilingExcelData;
import cn.caijiajia.themis.application.excel.model.ArbApplyExcelData;
import cn.caijiajia.themis.application.service.law.LawCaseProgressService;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * The type Apply for filing excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 申请立案
 */
@Slf4j
public class ArbApplyExcelListener extends ExcelAbstractListener<ArbApplyExcelData> {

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
     * Instantiates a new Apply for filing excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public ArbApplyExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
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
        return Arrays.asList("订单号", "案件进展", "仲裁委信息");
    }

    /**
     * Invoke.
     *
     * @param arbApplyExcelData the apply for filing excel data
     * @param analysisContext         the analysis context
     */
    @Override
    public void invoke(ArbApplyExcelData arbApplyExcelData, AnalysisContext analysisContext) {
        log.info("arbApplyExcelData ExcelData:{}", JSON.toJSONString(arbApplyExcelData));
        try {
            // 校验
            ExcelFieldValidTool.valid(arbApplyExcelData);
            // 校验案件进展
            String progressType = arbApplyExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.ARB_APPLY.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.APPLY_FOR_FILING.getDesc()+"】，请检查！");
            }
            // 校验订单号重复
            orderNoRepeatability(orderNoContainers,arbApplyExcelData.getOrderNo());
            // 获取案件进展信息
            LawCaseProgressInfo lawCaseProgressInfo = lawCaseProgressService.getLawCaseProgressInfo(arbApplyExcelData.getOrderNo(), progressType, arbApplyExcelData);
            // 添加案件进展信息
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e) {
            log.error("arbApplyExcelData", e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.ARB_APPLY.getDesc()+"】，请检查！");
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
        // 清除数据
        clearData();
    }
}
