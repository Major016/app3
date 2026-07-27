package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.TrialHasBeenHeldExcelData;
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
 * The type Trial has been held excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 已开庭
 */
@Slf4j
public class TrialHasBeenHeldExcelListener extends ExcelAbstractListener<TrialHasBeenHeldExcelData> {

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
     * Instantiates a new Trial has been held excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public TrialHasBeenHeldExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    @Override
    List getDataContainers() {
        return dataContainers;
    }

    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展","开庭日期","庭审明细");
    }

    @Override
    public void invoke(TrialHasBeenHeldExcelData trialHasBeenHeldExcelData, AnalysisContext analysisContext) {
        log.info("trialHasBeenHeldExcelData ExcelData:{}", JSON.toJSONString(trialHasBeenHeldExcelData));
        try{
            // 校验
            ExcelFieldValidTool.valid(trialHasBeenHeldExcelData);
            // 校验案件进展
            String progressType = trialHasBeenHeldExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.TRIAL_HAS_BEEN_HELD.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.TRIAL_HAS_BEEN_HELD.getDesc()+"】，请检查！");
            }
            // 校验订单号
            orderNoRepeatability(orderNoContainers,trialHasBeenHeldExcelData.getOrderNo());
            LawCaseProgressInfo lawCaseProgressInfo =lawCaseProgressService.getLawCaseProgressInfo(trialHasBeenHeldExcelData.getOrderNo(),progressType,trialHasBeenHeldExcelData);
            // 封装数据
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("TrialHasBeenHeldExcelListener",e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.TRIAL_HAS_BEEN_HELD.getDesc()+"】，请检查！");
            }
            throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + e.getMessage());
        }
    }



    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 保存数据
        lawCaseProgressService.saveAndUpdateProgress(dataContainers);
        // 清空数据
        clearData();
    }
}
