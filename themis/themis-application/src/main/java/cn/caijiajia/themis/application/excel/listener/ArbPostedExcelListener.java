package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.model.ArbCourtMediationExcelData;
import cn.caijiajia.themis.application.excel.model.ArbPostedExcelData;
import cn.caijiajia.themis.application.service.law.LawCaseProgressService;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 已出载
 *
 * @author andone1024
 */
@Slf4j
public class ArbPostedExcelListener extends ExcelAbstractListener<ArbPostedExcelData> {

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
     * Instantiates a new Stores reserve excel listener.
     *
     * @param lawCaseProgressService the law case progress service
     * @param configs                the configs
     */
    public ArbPostedExcelListener(LawCaseProgressService lawCaseProgressService, Configs configs) {
        this.lawCaseProgressService = lawCaseProgressService;
        this.configs = configs;
    }

    @Override
    List getDataContainers() {
        return dataContainers;
    }

    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "案件进展", "裁决书编号","裁决日期","裁决结果","裁决明细");
    }

    @Override
    public void invoke(ArbPostedExcelData arbPostedExcelData, AnalysisContext analysisContext) {
        log.info("arbPostedExcelData ExcelData:{}", JSON.toJSONString(arbPostedExcelData));
        try{
            // 校验
            ExcelFieldValidTool.valid(arbPostedExcelData);
            String progressType = arbPostedExcelData.getProgressType();
            if (!ExcelFileTemplateEnum.ARB_POSTED.getDesc().equals(progressType)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getCode(), ResponseCode.EXCEL_DATA_PROGRESS_TYPE_INCORRECT.getMsg()+"【"+ExcelFileTemplateEnum.STORES_RESERVE.getDesc()+"】，请检查！");
            }
            // 校验订单号重复性
            orderNoRepeatability(orderNoContainers,arbPostedExcelData.getOrderNo());
            // 获取案件进展
            LawCaseProgressInfo lawCaseProgressInfo =lawCaseProgressService.getLawCaseProgressInfo(arbPostedExcelData.getOrderNo(),progressType,arbPostedExcelData);
            dataContainers.add(lawCaseProgressInfo);
            // 校验数据数量
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("arbPostedExcelData",e);
            clearData();
            if (e instanceof CjjClientException && ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode().equals(((CjjClientException) e).getCode())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + "案件进展无法更新为"+"【"+ExcelFileTemplateEnum.ARB_POSTED.getDesc()+"】，请检查！");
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
