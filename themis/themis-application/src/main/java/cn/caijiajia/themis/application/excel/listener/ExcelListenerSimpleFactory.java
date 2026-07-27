package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.manager.law.LawBatchAuthManager;
import cn.caijiajia.themis.application.service.law.LawCaseProgressService;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.RepaymentRecordDAO;
import com.alibaba.excel.read.listener.ReadListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * The type Excel listener simple factory.
 *
 * @author liuxiang2640
 * @date 2023 /11/16 description: excel监听器工厂
 */
@Component
public class ExcelListenerSimpleFactory {

    @Resource
    private LawCaseProgressService lawCaseProgressService;
    @Resource
    private Configs configs;
    @Resource
    private LawBatchAuthManager lawBatchAuthManager;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private RepaymentRecordDAO repaymentRecordDAO;


    /**
     * 注意readListener不能被spring容器托管
     *
     * @param excelFileTemplateEnum the excel file template enum
     * @return listener
     */
    public ReadListener getListener(ExcelFileTemplateEnum excelFileTemplateEnum) {
        // 模板不能为空
        if (Objects.isNull(excelFileTemplateEnum)) {
            throw new IllegalArgumentException("excelFileTemplateEnum is null");
        }
        // 获取监听器
        ReadListener readListener;
        switch (excelFileTemplateEnum) {
            case ADJUDGED:
                // 已判决
                readListener = new AdjudgedExcelListener(lawCaseProgressService, configs);
                break;
            case APPLY_FOR_FILING:
                // 申请立案
                readListener = new ApplyForFilingExcelListener(lawCaseProgressService, configs);
                break;
            case EXECUTED:
                // 已执行
                readListener = new ExecutedExcelListener(lawCaseProgressService, configs);
                break;
            case PRE_COURT_MEDIATION:
                // 庭前调解
                readListener = new PreCourtMediationExcelListener(lawCaseProgressService, configs);
                break;
            case LITIGATION_MEDIATION:
                // 诉前调解
                readListener = new PreLitigationMediationExcelListener(lawCaseProgressService, configs);
                break;
            case LITIGATION_PRESERVATION:
                // 诉前保全
                readListener = new PreLitigationPreservationExcelListener(lawCaseProgressService, configs);
                break;
            case PRESERVATION_IN_LITIGATION:
                // 诉中保全
                readListener = new PreservationInLitigationExcelListener(lawCaseProgressService, configs);
                break;
            case REGISTERED:
                // 已立案
                readListener = new RegisteredExcelListener(lawCaseProgressService, configs);
                break;
            case RESCINDED:
                // 已撤诉
                readListener = new RescindedExcelListener(lawCaseProgressService, configs);
                break;
            case TRIAL_HAS_BEEN_HELD:
                // 已开庭
                readListener = new TrialHasBeenHeldExcelListener(lawCaseProgressService, configs);
                break;
            case REPAYMENT_STATEMENT:
                // 还款流水
                readListener = new RepaymentRecordExcelListener(lawBatchAuthManager, lawCaseInfoDAO, repaymentRecordDAO, configs);
                break;
            case STORES_RESERVE:
                // 材料准备
                readListener = new StoresReserveExcelListener(lawCaseProgressService, configs);
                break;
            case JUDICIAL_NEGOTIATE:
                // 司法确认/赋强公证
                readListener = new JudicialNegotiateExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_MEDIATION:
                // 仲裁调解
                readListener = new ArbMediationExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_STORES_RESERVE:
                // 仲裁材料准备
                readListener = new ArbStoresReserveExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_APPLY:
                // 申请仲裁
                readListener = new ArbApplyExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_JUDICIAL_NEGOTIATE:
                // 仲裁司法确认/赋强公证
                readListener = new ArbJudicialNegotiateExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_REGISTERED:
                // 仲裁立案
                readListener = new ArbRegisteredExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_IN_MEDIATION:
                // 裁中调解
                readListener = new ArbInMediationExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_POSTED:
                // 已出裁
                readListener = new ArbPostedExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_EXECUTED:
                // 仲裁执行
                readListener = new ArbExecutedExcelListener(lawCaseProgressService, configs);
                break;
            case ARB_DISMISS:
                // 仲裁撤案
                readListener = new ArbDismissExcelListener(lawCaseProgressService, configs);
                break;
            default:
                throw new IllegalArgumentException(excelFileTemplateEnum.name() + " not exist");
        }
        return readListener;
    }
}
