package cn.caijiajia.aresplus.application.service.reduction;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcHandleMapper;
import cn.caijiajia.collection.common.req.ReductionStrategyReq;
import cn.caijiajia.collection.common.resp.ReductionStrategyResp;
import cn.caijiajia.collection.feignclient.ReductionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 减免策略、规则、限制相关
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ReductionStrategyRuleService {
    @Resource
    private ReductionFeignClient reductionFeignClient;

    /**
     * 获取策略额度
     *
     * @param req req
     * @return Integer
     */
    public Integer getStrategyAmount(ReductionStrategyReq req) {
        // 执行策略
        ReductionStrategyResp resp = this.executeAmtStrategy(req);
        // 解析返回
        return this.getStrategyAmount(req, resp);
    }

    /**
     * 获取策略额度
     *
     * @param req req
     * @return Integer
     */
    public Integer getStrategyAmount(ReductionStrategyReq req, ReductionStrategyResp resp) {
        if (resp == null) {
            return null;
        }
        // 策略
        Integer largestReductionAmount = resp.getLargestReductionAmount();
        if (largestReductionAmount == null) {
            // 额度参数缺失
            String reason = resp.getReason();
            reason = StringUtils.isBlank(reason) ? ErrorResponseConstant.REDUCTION_STRATEGY_AMOUNT_ERROR_MSG : reason;
            throw new CjjClientException(ErrorResponseConstant.REDUCTION_STRATEGY_AMOUNT_ERROR_CODE, reason);
        }
        return largestReductionAmount;
    }

    /**
     * 获取减免额度策略
     *
     * @param req req
     * @return ReductionStrategyResp
     */
    public ReductionStrategyResp executeAmtStrategy(ReductionStrategyReq req) {
        // 调用策略
        return reductionFeignClient.executeAmtStrategy(req);
    }

}
