package cn.caijiajia.aresjob.controller;

import cn.caijiajia.aresjob.req.CaseAllotReq;
import cn.caijiajia.aresjob.service.CaseAllotAlgorithmService;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * The type Case allot algorithm controller.
 */
@RestController
@RequestMapping("/api/caseAllotAlgorithmController")
public class CaseAllotAlgorithmController {

    @Autowired
    private CaseAllotAlgorithmService caseAllotAlgorithmService;

    /**
     * 户数均分
     *
     * @param caseAllotReq the case allot req
     */
    @PostMapping("/caseAllot")
    @ApiModelProperty("手工分案")
    public void caseAllot(@RequestBody @Valid CaseAllotReq caseAllotReq){
        caseAllotAlgorithmService.caseAllot(caseAllotReq);
    }

}
