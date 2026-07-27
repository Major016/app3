package cn.caijiajia.collectioncore.domain.config.aidecision;

import java.util.Arrays;
import java.util.List;

/**
 * DataPhin 表列映射配置工厂
 * <p>
 * 提供案件表和 flag 表的 DpTableColumnConfig 列表，
 * 以及构建好的 DpTableConfig 实例。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public class DpOssTableConfigFactory {

    /**
     * 案件数据表名
     */
    public static final String CASE_INFO_TABLE_NAME = "ads_app_collect_ai_decision_case_info_df";

    /**
     * 推送完成标识表名
     */
    public static final String PUSH_RESULT_TABLE_NAME = "ads_app_collect_ai_decision_push_result_df";

    /**
     * 案件表列数
     */
    public static final int CASE_INFO_COLUMN_NUM = 23;

    /**
     * flag 表列数
     */
    public static final int PUSH_RESULT_COLUMN_NUM = 4;

    /**
     * 构建案件数据表配置
     */
    public static DpOssConfig.DpTableConfig buildCaseInfoTable() {
        DpOssConfig.DpTableConfig tableConfig = new DpOssConfig.DpTableConfig();
        tableConfig.setTableName(CASE_INFO_TABLE_NAME);
        tableConfig.setColumnNum(CASE_INFO_COLUMN_NUM);
        tableConfig.setColumnConfigs(buildCaseInfoColumns());
        return tableConfig;
    }

    /**
     * 构建推送完成标识表配置
     */
    public static DpOssConfig.DpTableConfig buildPushResultTable() {
        DpOssConfig.DpTableConfig tableConfig = new DpOssConfig.DpTableConfig();
        tableConfig.setTableName(PUSH_RESULT_TABLE_NAME);
        tableConfig.setColumnNum(PUSH_RESULT_COLUMN_NUM);
        tableConfig.setColumnConfigs(buildPushResultColumns());
        return tableConfig;
    }

    /**
     * 案件表 23 列映射
     * <p>
     * index 与 DataPhin 导出的 CSV 列顺序对应（0-based），
     * fieldName 与 BizCaseInfo 的属性名对应。
     * </p>
     */
    private static List<DpOssConfig.DpTableColumnConfig> buildCaseInfoColumns() {
        return Arrays.asList(
                column(0, "batch_no", "batchNo", "批次号"),
                column(1, "rcd_tim", "rcdTim", "跑数时间"),
                column(2, "uid", "uid", "用户ID"),
                column(3, "customer_no", "customerNo", "案件号"),
                column(4, "customer_name", "customerName", "客户姓名"),
                column(5, "customer_nation", "customerNation", "民族"),
                column(6, "education_degree", "educationDegree", "学历"),
                column(7, "customer_city", "customerCity", "客户城市"),
                column(8, "total_limit", "totalLimit", "总授信额度"),
                column(9, "total_unpaid_amount", "totalUnpaidAmount", "总未还金额"),
                column(10, "total_overdue_amount", "totalOverdueAmount", "总逾期金额"),
                column(11, "total_unpaid_principal", "totalUnpaidPrincipal", "总未还本金"),
                column(12, "total_overdue_principal", "totalOverduePrincipal", "总逾期本金"),
                column(13, "current_schedule_total_amount", "currentScheduleTotalAmount", "当期应还总金额"),
                column(14, "limit_rate", "limitRate", "额度使用率"),
                column(15, "history_max_overdue_amount", "historyMaxOverdueAmount", "历史最大逾期金额"),
                column(16, "history_max_overdue_days", "historyMaxOverdueDays", "历史最大逾期天数"),
                column(17, "overdue_status", "overdueStatus", "逾期状态"),
                column(18, "overdue_days", "overdueDays", "逾期天数"),
                column(19, "due_date", "dueDate", "到期日"),
                column(20, "last_repayment_time", "lastRepaymentTime", "最近还款时间"),
                column(21, "collection_all_count", "collectionAllCount", "催收全部次数"),
                column(22, "collection_m2_count", "collectionM2Count", "催收M2次数")
        );
    }

    /**
     * flag 表 4 列映射
     */
    private static List<DpOssConfig.DpTableColumnConfig> buildPushResultColumns() {
        return Arrays.asList(
                column(0, "batch_no", "batchNo", "批次号"),
                column(1, "batch_status", "batchStatus", "批次状态"),
                column(2, "complete_count", "completeCount", "总数"),
                column(3, "rcd_tim", "rcdTim", "跑数时间")
        );
    }

    private static DpOssConfig.DpTableColumnConfig column(int index, String columnName, String fieldName, String comment) {
        DpOssConfig.DpTableColumnConfig config = new DpOssConfig.DpTableColumnConfig();
        config.setIndex(index);
        config.setColumnName(columnName);
        config.setFieldName(fieldName);
        config.setComment(comment);
        return config;
    }
}
