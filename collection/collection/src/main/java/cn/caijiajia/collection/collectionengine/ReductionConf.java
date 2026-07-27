package cn.caijiajia.collection.collectionengine;

import lombok.Data;

/**
 * ReductionConf
 *
 * @author shijinapeng
 */
@Data
public class ReductionConf {
    /**
     * v1 版本1，v2 版本2
     */
    private String version;
    /**
     * 额度v1版本经营计划
     */
    private String amtBizFlowKeyV1;
    /**
     * 额度v2版本经营计划
     */
    private String amtBizFlowKeyV2;
    /**
     * 用户数据经营计划
     */
    private String userDataBizFlowKey;

    /**
     * 默认配置
     *
     * @return ReductionConf
     */
    public static ReductionConf defaultConfig() {
        ReductionConf conf = new ReductionConf();
        conf.setVersion("V2");
        conf.setAmtBizFlowKeyV1("PF-collectionSys20221227114322_migrate");
        conf.setAmtBizFlowKeyV2("PF-collectionSys20221227114322_migrate");
        conf.setUserDataBizFlowKey("PF-collectionSys20221227114322_migrate");
        return conf;
    }
}
