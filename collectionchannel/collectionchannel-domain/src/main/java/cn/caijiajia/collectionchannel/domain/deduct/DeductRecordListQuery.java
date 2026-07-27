package cn.caijiajia.collectionchannel.domain.deduct;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * DeductRecordListQuery
 *
 * @author shijianpeng
 */
@Data
public class DeductRecordListQuery implements Serializable {
    private static final long serialVersionUID = -6045089925133740058L;
    /**
     * 操作人
     */
    private List<Long> operatorIds;
    /**
     * 客户号
     */
    private List<String> caseNumbers;
    /**
     * 客户姓名
     */
    private String customerName;
    /**
     * 扣款方式
     */
    private String deductWay;
    /**
     * 扣款开始日期
     */
    private Date deductDateStart;
    /**
     * 扣款结束日期
     */
    private Date deductDateEnd;
    /**
     * 租户Code
     */
    private String tenantCode;
}
