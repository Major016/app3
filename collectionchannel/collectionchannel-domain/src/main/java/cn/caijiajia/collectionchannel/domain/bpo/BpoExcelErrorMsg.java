package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.*;

/**
 * BpoExcelErrorMsg
 *
 * @author shijianpeng
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoExcelErrorMsg extends BpoExcelRowData {
    private static final long serialVersionUID = -2359666049151892989L;
    /**
     * 错误信息
     */
    private String errorMsg;
}
