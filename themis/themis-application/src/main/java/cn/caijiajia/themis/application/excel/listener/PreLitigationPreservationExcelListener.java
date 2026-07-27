package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.PreLitigationPreservationExcelData;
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
 * The type Pre litigation preservation excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 诉前保全
 */
@Slf4j
public class PreLitigationPreservationExcelListener extends ExcelAbstractListener<PreLitigationPreservationExcelData> {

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
     * Instantiates a new Pre litigation preservation excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public PreLitigationPreservationExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    @Override
    List getDataContainers() {
        return dataContainers;
    }
    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展", "法院信息","裁定日期","财保号","状态","保全金额","冻结金额","冻结开始日期","冻结失效日期");
    }

    @Override
    public void invoke(PreLitigationPreservationExcelData preLitigationPreservationExcelData, AnalysisContext analysisContext) {
        log.info("litigationMediationExcelData ExcelData:{}", JSON.toJSONString(preLitigationPreservationExcelData));
        try{
            // 校验
            ExcelFieldValidTool.valid(preLitigationPreservationExcelData);
            // 校验案件进展
            String progressType = preLitigationPreservationExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.LITIGATION_PRESERVATION.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.LITIGATION_PRESERVATION.getDesc()+"】，请检查！");
            }
            // 校验订单号
            orderNoRepeatability(orderNoContainers,preLitigationPreservationExcelData.getOrderNo());
            // 获取案件进展
            LawCaseProgressInfo lawCaseProgressInfo =lawCaseProgressService.getLawCaseProgressInfo(preLitigationPreservationExcelData.getOrderNo(),progressType,preLitigationPreservationExcelData);
            // 添加数据
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("PreLitigationPreservationExcelListener",e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.LITIGATION_PRESERVATION.getDesc()+"】，请检查！");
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
