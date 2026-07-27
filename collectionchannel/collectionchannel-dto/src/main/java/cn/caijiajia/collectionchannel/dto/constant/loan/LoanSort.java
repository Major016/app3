package cn.caijiajia.collectionchannel.dto.constant.loan;

import lombok.Getter;

/**
 * The enum Loan sort.
 *
 * @author shijianpeng
 */
@Getter
public enum LoanSort {
    /**
     * Overdue status loan sort.
     */
    overdueStatus("overdueStatus");

    private final String code;

    LoanSort(String code) {
        this.code = code;
    }
}
