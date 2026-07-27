package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * BpoExcelData
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
@Data
public class BpoExcelData<T extends BpoExcelRowData> implements Serializable {
    private static final long serialVersionUID = 246582675717583913L;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 错误信息
     */
    private List<BpoExcelErrorMsg> bpoExcelErrorMsgList;
    /**
     * 数据
     */
    private List<T> list;
}
