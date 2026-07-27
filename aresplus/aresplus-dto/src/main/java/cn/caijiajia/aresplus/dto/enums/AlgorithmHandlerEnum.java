package cn.caijiajia.aresplus.dto.enums;

public enum AlgorithmHandlerEnum {
    // 委外户数均分(切片)
    NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT","outSourceAverageSlicingHandler"),
    // 平衡因子均值算法
    BALANCE_FACTOR_AVG_OUT("BALANCE_FACTOR_AVG_OUT","outBalanceFactorAvgHandler")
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
