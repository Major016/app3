package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.HangupCallReq;
import cn.fintecher.fplms.service.model.request.HoldCallReq;
import cn.fintecher.fplms.service.service.HeccCallModelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.fintecher.fplms.service.model.request.SingleCallReq;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 自研呼叫中心控制类
 *
 * @ClassName HccCallModelController
 * @Author liuyafei
 * @Date 2025 /6/30 19:56
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/HccCallModelController")
@Api(value = "自研呼叫中心控制类")
public class HccCallModelController {

    @Autowired
    private HeccCallModelService heccCallModelService;


    /**
     * Single call string.
     *
     * @param singleCallReq the single call req
     * @param userModel     the user model
     * @return the string
     */
    @ApiOperation(value = "外呼", notes = "外呼")
    @PostMapping(value = "/singleCall")
    public String singleCall(@Validated @RequestBody SingleCallReq singleCallReq,@ApiIgnore @CurrentOperator UserModel userModel){

        return heccCallModelService.singleCall(singleCallReq, userModel);
    }


    /**
     * 挂断-异步
     *
     * @param hangupCallReq hangupCallReq
     */
    @ApiOperation(value = "挂断", notes = "挂断")
    @PostMapping(value = "/hangupCall")
    public void hangupCall(@Validated @RequestBody HangupCallReq hangupCallReq){
        heccCallModelService.hangupCall(hangupCallReq);

    }


    /**
     * Hold call.
     *
     * @param holdCallReq the hold call req
     * @param userModel   the user model
     */
    @ApiOperation(value = "保持", notes = "保持")
    @PostMapping(value = "/holdCall")
    public void holdCall(@Validated @RequestBody HoldCallReq holdCallReq,@ApiIgnore @CurrentOperator UserModel userModel){
        heccCallModelService.holdCall(holdCallReq, userModel);
    }





}
