package cn.caijiajia.themis.application.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * BatchGenerationContext
 *
 * @author qiumingli3368
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BatchGenerationContext extends JobContext {
    private static final long serialVersionUID = 6465868306936799667L;

    /**
     * 是否为历史数据
     */
    private boolean historyFlag;

    /**
     * 批次自定义信息
     */
    private BatchCustomInfo batchCustomInfo;

    @Data
    public static class BatchCustomInfo{
        /**
         * 委案状态
         */
        private String status;

        /**
         * 委案结束时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date entrustEndDate;

        /**
         * 备注
         */
        private String remark;

        /**
         * 委案批次号
         */
        private String dpBatchNo;
    }
}
