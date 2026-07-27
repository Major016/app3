package cn.caijiajia.aresplus.application.repository.loaninfo;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcLoanInfoMapper;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/21
 */
@Slf4j
@Repository
public class LoanInfoRepository {
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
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
     * 获取订单
     *
     * @param caseNumberList 客户号
     * @return List<String
     */
    public List<String> findDeductOrderByCaseNumberList(List<String> caseNumberList) {
        return plcLoanInfoMapper.findDeductOrderByCaseNumberList(caseNumberList);
    }
}
