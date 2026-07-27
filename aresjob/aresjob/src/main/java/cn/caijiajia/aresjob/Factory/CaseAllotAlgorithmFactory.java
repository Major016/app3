package cn.caijiajia.aresjob.Factory;

import cn.caijiajia.aresjob.constant.AlgorithmConstant;
import cn.caijiajia.aresjob.service.CaseAllotAlgorithm;
import cn.caijiajia.aresjob.service.NumberAverageAlgorithmImpl;
import jodd.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * The type Case allot algorithm factory.
 */
@Component
public class CaseAllotAlgorithmFactory {

    @Autowired
    private NumberAverageAlgorithmImpl numberAverageAlgorithmImpl;

    /**
     * Get case allot algorithm.
     *
     * @param distributionMode the distribution mode
     * @return the case allot algorithm
     */
    public CaseAllotAlgorithm get(String distributionMode){
        if (StringUtil.isBlank(distributionMode)) {
            return null;
        }
        switch (distributionMode) {
            case AlgorithmConstant.NUMBER_AVERAGE:
                return numberAverageAlgorithmImpl;
            default:
                return null;
        }
    }

}
