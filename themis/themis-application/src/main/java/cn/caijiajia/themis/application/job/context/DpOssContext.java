package cn.caijiajia.themis.application.job.context;

import cn.caijiajia.themis.domain.config.DpOssConfig;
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
    private DpOssConfig.DpTableConfig flagTable;
    /**
     * 数据表
     */
    private DpOssConfig.DpTableConfig dataTable;
    /**
     * 产出表标识
     */
    private String tableId;
}
