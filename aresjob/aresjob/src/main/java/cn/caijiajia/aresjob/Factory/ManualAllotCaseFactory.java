package cn.caijiajia.aresjob.Factory;

import cn.caijiajia.aresjob.constant.AlgorithmConstant;
import cn.caijiajia.aresjob.enums.RuleCategory;
import cn.caijiajia.aresjob.service.ManualAllotCase;
import cn.caijiajia.aresjob.service.NumberAverageService;
import cn.caijiajia.aresjob.service.OutNumberAverageService;
import jodd.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * The type Manual allot case factory.
 */
@Component
public class ManualAllotCaseFactory {

    @Autowired
    private NumberAverageService numberAverageService;

    @Autowired
    private OutNumberAverageService outNumberAverageService;

    /**
     * Get manual allot case.
     *
     * @param distributionMode the distribution mode
     * @param ruleCategory     the rule category
     * @return the manual allot case
     */
    public ManualAllotCase get(String distributionMode, String ruleCategory){
        if (StringUtil.isBlank(distributionMode) && StringUtil.isBlank(ruleCategory)) {
            return null;
        }

        if (RuleCategory.OUTER.name().equals(ruleCategory)) {
            switch (distributionMode) {
                case AlgorithmConstant.NUMBER_AVERAGE:
                    return outNumberAverageService;
                default:
                    return null;
            }
        }else {
            switch (distributionMode) {
                case AlgorithmConstant.NUMBER_AVERAGE:
                    return numberAverageService;
                default:
                    return null;
            }
        }
    }

}
