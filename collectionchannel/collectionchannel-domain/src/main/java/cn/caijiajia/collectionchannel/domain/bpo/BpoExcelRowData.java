package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.Data;

import java.io.Serializable;

/**
 * Bpo行数据
 *
 * @author shijianpeng
 */
@Data
public class BpoExcelRowData implements Serializable {
    private static final long serialVersionUID = 8845518128810107577L;
    /**
     * index
     */
    private Integer index;
}
