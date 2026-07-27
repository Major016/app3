package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.common.req.repair.AxbUnBindingReq;
import cn.caijiajia.collection.common.resp.repair.AxbBindingResp;
import cn.caijiajia.collection.common.resp.repair.GetRepairResultResp;
import cn.caijiajia.collection.common.resp.repair.VerifyPhoneRepairResp;
import cn.caijiajia.collection.form.CommonResp;
import com.alibaba.fastjson.JSONArray;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value  = "egressgateway")
//@RequestMapping("/egressgateway")
public interface EgressgatewayFeignClient {

    @PostMapping(value = "/{egressAlias}/api2/repair/verifyPhoneRepair",consumes = "application/json;charset=utf-8")
    String verifyPhoneRepair(@PathVariable("egressAlias") String egressAlias, @RequestHeader Map<String, String> headers, @RequestBody Object body);

    @PostMapping(value = "/{egressAlias}/api2/getRepairResult",consumes = "application/json;charset=utf-8")
    String getRepairResult(@PathVariable("egressAlias") String egressAlias, @RequestHeader Map<String, String> headers, @RequestBody Object body);


    @PostMapping(value = "/{egressAlias}/api2/call/queryPhoneNum",consumes = "application/json;charset=utf-8")
    String queryPhoneNum(@PathVariable("egressAlias") String egressAlias, @RequestHeader Map<String, String> headers, @RequestBody Object body);

    @PostMapping(value = "/{egressAlias}/api2/call/axb/binding",consumes = "application/json;charset=utf-8")
    String binding(@PathVariable("egressAlias") String egressAlias, @RequestHeader Map<String, String> headers, @RequestBody Object body);

    @PostMapping(value = "/{egressAlias}/api2/call/axb/unbinding",consumes = "application/json;charset=utf-8")
    String unbinding(@PathVariable("egressAlias") String egressAlias, @RequestHeader Map<String, String> headers, @RequestBody Object body);

    @PostMapping(value = "/egress_118_31_124_158_8087/botdata/v1/case/importCaseBaseinfo")
    String importCase(String requestBodyJson);
}
