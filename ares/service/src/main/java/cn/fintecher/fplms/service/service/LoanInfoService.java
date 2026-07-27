package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.constant.ConstantParamCode;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/9/26 18:13
 * @Description:
 */
@Service
public class LoanInfoService {

    @Autowired
    private ConstantConfigService constantConfigService;
    /**
     * 贷后计算订单金额成分
     */
    public static final List<String> BNP_TYPE = Arrays.asList(BnpTypeEnum.PENALTY.getBnpType(),
            BnpTypeEnum.PRINCIPAL.getBnpType(),
            BnpTypeEnum.GUARANTEE_FEE.getBnpType(),
            BnpTypeEnum.INTEREST.getBnpType(),
            BnpTypeEnum.LATE_FEE.getBnpType(),
            BnpTypeEnum.ADV_SETTLE_FEE.getBnpType(),
            BnpTypeEnum.COMPOUND.getBnpType(),
            BnpTypeEnum.AMC_FEE.getBnpType());

    /**
     * 是否高亮显示
     * @param ordChl
     * @return
     */
    public boolean isHighLight(String ordChl) {
        boolean isHighLight = false;
        // 分润渠道常量值信息
        List<String> frFundSources = constantConfigService.childrenParamValue(ConstantParamCode.apiChannel);
        if (!frFundSources.isEmpty()){
            isHighLight = frFundSources.contains(ordChl);
        }
        return isHighLight;
    }

}
