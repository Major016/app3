package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.AdjudgedExcelData;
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
 * The type Adjudged excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 已判决
 */
@Slf4j
public class AdjudgedExcelListener extends ExcelAbstractListener<AdjudgedExcelData> {

    private LawCaseProgressService lawCaseProgressService;
    private Configs configs;

    /**
     * Instantiates a new Adjudged excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public AdjudgedExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    /**
     * The Data containers.
     */
    List<LawCaseProgressInfo> dataContainers = new ArrayList<>();

    /**
     * The Order no containers.
     */
    Map<String,String> orderNoContainers=new HashMap<>();


    /**
     * Gets header definition.
     *
     * @return the header definition
     */
    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展", "判决书编号", "判决日期", "判决结果", "判决明细");
    }

    /**
     * 获取数据容器
     * @return List
     */
    @Override
    List getDataContainers() {
        return dataContainers;
    }

    /**
     * Invoke.
     *
     * @param adjudgedExcelData the adjudged excel data
     * @param analysisContext   the analysis context
     */
    @Override
    public void invoke(AdjudgedExcelData adjudgedExcelData, AnalysisContext analysisContext) {
        log.info("adjudgedExcelData:{}", JSON.toJSONString(adjudgedExcelData));
        try {
            // 校验
            ExcelFieldValidTool.valid(adjudgedExcelData);
            // 校验案件进展
            String progressType = adjudgedExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.ADJUDGED.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.ADJUDGED.getDesc()+"】，请检查！");
            }
            // 校验订单号重复
            orderNoRepeatability(orderNoContainers,adjudgedExcelData.getOrderNo());
            // 获取案件进展
            LawCaseProgressInfo lawCaseProgressInfo = lawCaseProgressService.getLawCaseProgressInfo(adjudgedExcelData.getOrderNo(), progressType, adjudgedExcelData);
            // 添加案件进展
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e) {
            log.error("AdjudgedExcelListener", e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                // 案件进展无法更新为已判决
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.ADJUDGED.getDesc()+"】，请检查！");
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
        clearData();
    }


}
