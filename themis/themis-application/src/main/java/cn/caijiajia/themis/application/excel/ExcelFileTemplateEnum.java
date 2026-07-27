package cn.caijiajia.themis.application.excel;

import cn.caijiajia.themis.application.excel.model.*;

/**
 * 文件模板枚举
 *
 * @author andone1024
 */
public enum ExcelFileTemplateEnum {

    /**
     * Repayment statement excel file template enum.
     */
    REPAYMENT_STATEMENT("还款流水", RepaymentStatementExcelData.class),
    /**
     * Litigation preservation excel file template enum.
     */
    LITIGATION_PRESERVATION("诉前保全", PreLitigationPreservationExcelData.class),
    /**
     * Litigation mediation excel file template enum.
     */
    LITIGATION_MEDIATION( "诉前调解", PreLitigationMediationExcelData.class),
    /**
     * Apply for filing excel file template enum.
     */
    APPLY_FOR_FILING("申请立案", ApplyForFilingExcelData.class),
    /**
     * Registered excel file template enum.
     */
    REGISTERED("已立案", RegisteredExcelData.class),
    /**
     * Preservation in litigation excel file template enum.
     */
    PRESERVATION_IN_LITIGATION("诉中保全", PreservationInLitigationExcelData.class),
    /**
     * Pre court mediation excel file template enum.
     */
    PRE_COURT_MEDIATION("庭前调解", PreCourtMediationExcelData.class),
    /**
     * Trial has been held excel file template enum.
     */
    TRIAL_HAS_BEEN_HELD("已开庭", TrialHasBeenHeldExcelData.class),
    /**
     * Adjudged excel file template enum.
     */
    ADJUDGED("已判决", AdjudgedExcelData.class),
    /**
     * Executed excel file template enum.
     */
    EXECUTED("已执行", ExecutedExcelData.class),
    /**
     * Rescinded excel file template enum.
     */
    RESCINDED("已撤诉", RescindedExcelData.class),
    /**
     * Stores reserve excel file template enum.
     */
    STORES_RESERVE("材料准备", StoresReserveExcelData.class),

    JUDICIAL_NEGOTIATE("司法确认/赋强公证", JudicialNegotiateExcelData.class),

    ARB_MEDIATION( "仲裁调解", ArbMediationExcelData.class),
    ARB_STORES_RESERVE("仲裁材料准备", StoresReserveExcelData.class),
    ARB_APPLY("申请仲裁", ArbApplyExcelData.class),
    ARB_JUDICIAL_NEGOTIATE("仲裁司法确认/赋强公证", JudicialNegotiateExcelData.class),
    ARB_REGISTERED("仲裁立案", ArbRegisteredExcelData.class),

    ARB_IN_MEDIATION("裁中调解", ArbCourtMediationExcelData.class),
    ARB_POSTED("已出裁", ArbPostedExcelData.class),
    ARB_EXECUTED("仲裁执行", ArbExecutedExcelData.class),
    ARB_DISMISS("仲裁撤案", ArbDismissExcelData.class),
    ARB_CLOSED("仲裁结案", ArbClosedExcelData.class),
    ;

    /**
     * The Desc.
     */
    final String desc;
    /**
     * The Line data class.
     */
    final Class LineDataClass;

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets line data class.
     *
     * @return the line data class
     */
    public Class getLineDataClass() {
        return LineDataClass;
    }


    ExcelFileTemplateEnum(String desc, Class lineDataClass) {
        this.desc = desc;
        this.LineDataClass = lineDataClass;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static ExcelFileTemplateEnum getByName(String name) {
        for (ExcelFileTemplateEnum excelFileTemplateEnum : ExcelFileTemplateEnum.values()) {
            if (excelFileTemplateEnum.name().equals(name)) {
                return excelFileTemplateEnum;
            }
        }
        return null;
    }


}
