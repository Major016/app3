package cn.caijiajia.aresplus.dto.enums.loan;

import lombok.Getter;

/**
 * LoanSortColumn
 *
 * @author shijianpeng
 */
@Getter
public enum LoanSort {
    orderAmount("order_amount"),
    dueDate("due_date"),
    overdueDays("overdue_days"),
    overdueStatus("overdue_status"),
    lastRepaymentTime("last_repayment_time")
    ;

    private final String column;

    LoanSort(String column) {
        this.column = column;
    }
}
