package cn.caijiajia.aresplus.controller.notary;

import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyEvent;
import cn.caijiajia.aresplus.dto.req.notary.NotaryApplyRequest;
import cn.caijiajia.aresplus.dto.req.notary.ReconContractRequest;
import cn.caijiajia.aresplus.dto.req.notary.RepayPlantRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryContractResponse;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryOrderInfoResponse;
import cn.caijiajia.aresplus.dto.resp.notary.ReconContractResponse;
import cn.caijiajia.aresplus.dto.resp.notary.RepayPlantResponse;
import com.google.common.eventbus.AsyncEventBus;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 *公证-申请
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/notary/apply")
@Api(value = "公证-申请")
public class NotaryApplyController {

    @Autowired
    private NotaryService notaryService;
    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @GetMapping(value = "/queryOrderInfoByCaseNumber")
    public List<NotaryOrderInfoResponse> queryNotaryByCaseNumber(@RequestParam(value = "caseNumber", required = true) String caseNumber){
        List<NotaryOrderInfoResponse> list = notaryService.queryNotaryByCaseNumber(caseNumber);
        return list;

    }


    @ApiOperation(value = "根据订单查询协议", notes = "根据订单查询协议")
    @GetMapping(value = "/queryContractByOrderNo")
    public List<NotaryContractResponse> queryContractByOrderNo(@RequestParam(value = "orderNo", required = true) String orderNo,
                                                               @RequestParam(value = "uid", required = true) String uid,
                                                               @RequestParam(value = "businessMode", required = true) String businessMode){
        List<NotaryContractResponse> list = notaryService.queryContractByOrderNo(orderNo,uid,businessMode);
        return list;

    }

    @ApiOperation(value = "根据协议号对账", notes = "根据协议号对账")
    @PostMapping(value = "/reconContract")
    public ReconContractResponse reconContract(@RequestBody ReconContractRequest reconContractRequest){
        return notaryService.reconContract(reconContractRequest);
    }

    @ApiOperation(value = "生成还款计划", notes = "生成还款计划")
    @PostMapping(value = "/createRepayPlant")
    public List<RepayPlantResponse> createRepayPlant(@RequestBody RepayPlantRequest repayPlantRequest){

        return notaryService.createRepayPlant(repayPlantRequest);
    }


    @ApiOperation(value = "诉讼申请", notes = "诉讼申请")
    @PostMapping(value = "/apply")
    public CommonResult apply(@RequestBody NotaryApplyRequest notaryApplyRequest ){

        return notaryService.apply(notaryApplyRequest);
    }


    @ApiOperation(value = "停催", notes = "停催")
    @PostMapping(value = "/stopCall")
    public void stopCall(){
        notaryService.stopCall();
    }

    @ApiOperation(value = "申请测试", notes = "申请测试")
    @GetMapping(value = "/testApply")
    public void testApply(@RequestParam("userId") Long userId,
                          @RequestParam("negotiateNo") String negotiateNo){
        NotaryApplyEvent notaryApplyEvent = new NotaryApplyEvent();
        notaryApplyEvent.setBizSerialNo(IdGenerator.createBusinessNo());
        notaryApplyEvent.setUserId(userId);
        notaryApplyEvent.setNegotiateNo(negotiateNo);
        asyncEventBus.post(notaryApplyEvent);
    }

}
