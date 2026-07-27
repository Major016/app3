package cn.fintecher.fplms.service.service.casedistribute.allotv2.model;

import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import lombok.Data;

import java.math.BigDecimal;
import java.util.HashSet;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: OutSourceAllotOutputDTO
 *
 * @author: feiyang.duan
 * @date: 2022/9/1 4:43 PM
 * @description: 委外分配结果传输对象
 */
@Data
public class OutSourceAllotOutputDTO extends AllotOutputDTO {
    private Long companyId;
    private Long deptId;
    /**
     * 部门下所有用户的系数和
     */
    private BigDecimal userProportionByDeptSum;
    /**
     * 是否规避前手(算法运行过程中参数,非最终结果值,请勿作为数据依据)
     */
    private boolean isAvoidPre = false;
    /**
     * 分配比例
     */
    private BigDecimal proportion;
    /**
     * 分配完案件后的，平均逾期天数(算法运行过程中参数,非最终结果值,请勿作为数据依据)
     */
    private BigDecimal overDueDaysAverage;

    /**
     * 分配完案件后总金额(算法运行过程中参数,非最终结果值,请勿作为数据依据)
     */
    private BigDecimal amountSum = BigDecimal.ZERO;

    /**
     * 当前分片案件数(算法运行过程中参数,非最终结果值,请勿作为数据依据)
     */
    private int currentShardNum;

    /**
     * 当前分片是否达到分配上限(算法运行过程中参数,非最终结果值,请勿作为数据依据)
     */
    private boolean currentShardLimit = false;

    /**
     * 分配完后的案件平均金额(非算法运行过程中参数)
     */
    private BigDecimal avgAmount;
}
