package cn.fintecher.fplms.service.service.casedistribute.allotv2.factory;

import cn.fintecher.fplms.common.enums.DistributionMode;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AlgorithmHandlerEnum
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 10:27 PM
 * @description: 算法执行器枚举
 * 与这个枚举类保持一致 {@link DistributionMode}
 */
public enum AlgorithmHandlerEnum {
    // 委外户数均分(切片)
    NUM_AVG_SLICING_ALGORITHM_OUT("NUM_AVG_SLICING_ALGORITHM_OUT","outSourceAverageSlicingHandler"),
    // 平衡因子均值算法
    BALANCE_FACTOR_AVG_OUT("BALANCE_FACTOR_AVG_OUT","outBalanceFactorAvgHandler"),
    NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT","outSourceAverageSlicingHandler"),
    // 电催户数均分(切片)
    NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL","telAverageSlicingHandler")
    ;
    private String algorithm;
    private String handler;

    AlgorithmHandlerEnum(String algorithm, String handler) {
        this.algorithm = algorithm;
        this.handler = handler;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public String getHandler() {
        return handler;
    }
}
