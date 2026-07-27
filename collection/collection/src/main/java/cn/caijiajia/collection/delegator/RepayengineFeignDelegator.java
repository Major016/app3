package cn.caijiajia.collection.delegator;

import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(value = "repayengine", path = "/repayengine")
public interface RepayengineFeignDelegator {

    /**
     * 还款交易信息-还款申请记录
     */
    @PostMapping("/data_manage/query/repay_apply")
    QueryRepayApplyResp queryRepayApply(@RequestBody @Valid QueryRepayApplyReq req);

}
