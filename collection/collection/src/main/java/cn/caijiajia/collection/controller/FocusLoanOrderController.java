package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.resp.FocusLoanOrderRiskResp;
import cn.caijiajia.collection.service.FocusLoanOrderService;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author j_gong
 * @date 2018/4/13 下午5:51
 */
@RestController
public class FocusLoanOrderController {
    @Autowired
    private FocusLoanOrderService focusLoanOrderService;

    @RequestMapping(value = "focusLoanOrderRisk/{batchNo}",method = RequestMethod.GET)
    public List<FocusLoanOrderRiskResp> getRiskLevel(@PathVariable @NotBlank String batchNo){
        return focusLoanOrderService.getRiskLevel(batchNo);
    }

}
