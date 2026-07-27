package cn.caijiajia.collection.delegator;

import cn.caijiajia.lendengine.common.req.QueryLendFailReasonReq;
import cn.caijiajia.lendengine.common.resp.LendFailReasonResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "lendengine", path = "/lendengine")
public interface LendengineFeignDelegator {

    /**
     * 查询第三方交易失败原因
     */
    @PostMapping("/lend/lend_fails_reasons")
    LendFailReasonResp queryLendFailReasons(@RequestBody QueryLendFailReasonReq reasonReq);
}
