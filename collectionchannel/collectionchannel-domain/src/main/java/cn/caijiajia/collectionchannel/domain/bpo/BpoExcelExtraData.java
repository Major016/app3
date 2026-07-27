package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * BpoExcel扩展数据
 *
 * @author shijianpeng
 */
@Data
public class BpoExcelExtraData implements Serializable {
    private static final long serialVersionUID = 698221051303078515L;
    /**
     * 租户Code
     */
    private String tenantCode;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 出催日期
     */
    private Date outDate;
}
