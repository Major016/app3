package cn.caijiajia.collectionmeasure.application.job.context;

import cn.caijiajia.collectionmeasure.application.job.perform.config.DpOssConfigDTO;
import cn.caijiajia.collectionmeasure.domain.enums.DpFlagTableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * DpOssContext
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DpOssContext extends JobContext {
    private static final long serialVersionUID = 6465868306936799667L;
    /**
     * 分区
     */
    private String ds;
    /**
     * 标记表
     */
    private DpOssConfigDTO.DpTableConfig flagTable;
    /**
     * 标记表id
     */
    private DpFlagTableId flagTableId;
    /**
     * 数据表
     */
    private DpOssConfigDTO.DpTableConfig dataTable;
}
