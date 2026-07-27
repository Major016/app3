package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoDistributePushContext {
    /**
     * 分页数
     */
    private Integer pageSize;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 当前日期，时间为yyyyMMdd
     */
    private Date currentDate;

    /**
     * 规则码
     */
    private String ruleCode;
}
