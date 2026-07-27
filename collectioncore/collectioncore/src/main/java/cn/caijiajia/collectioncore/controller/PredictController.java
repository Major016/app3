package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.CaseStopActionRequest;
import cn.caijiajia.collectioncore.common.req.PredictStopCallReq;
import cn.caijiajia.collectioncore.common.resp.PredictStopCallResp;
import cn.caijiajia.collectioncore.domain.enums.StopCallTypeEnum;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallService;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallStopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author feiyang.d
 * @version 1.0
 * @date 2021年10月11日
 */
@Slf4j
@Api(tags = "停催相关")
@RestController
@RequestMapping("/predict")
public class PredictController {

    @Autowired
    private PredictCallStopService predictCallStopService;

    /**
     * 交易停止跟注
     *
     * @param reqList req 列表
     * @return 预测停止呼叫 Resp
     */
    @PostMapping("stopCall")
    public PredictStopCallResp dealStopCall(@RequestBody List<PredictStopCallReq> reqList){
        // 参数校验
        if(CollectionUtils.isEmpty(reqList)){
            return PredictStopCallResp.success();
        }
        for (PredictStopCallReq req : reqList) {
            if(StringUtils.isBlank(req.getUid()) || StringUtils.isBlank(req.getType())){
                if(Objects.equals(req.getType(), StopCallTypeEnum.STOP_BY_PHONE.name())){
                    if(StringUtils.isBlank(req.getPhone())){
                        PredictStopCallResp resp = new PredictStopCallResp();
                        resp.setCode(5002);
                        resp.setSuccess(false);
                        resp.setMsg("电话号码停呼必须传入电话号码");
                        return resp;
                    }
                }
                PredictStopCallResp resp = new PredictStopCallResp();
                resp.setCode(5001);
                resp.setSuccess(false);
                resp.setMsg("传入参数错误,请检查非空字段");
                return resp;
            }
        }
        return predictCallStopService.stopCall(reqList);
    }


    /**
     * 交易停止跟注操作
     *
     * @param predictStopCallReq predict stop call req
     * @return 预测停止呼叫 Resp
     */
    @PostMapping("/stopCallAction")
    @ApiOperation(value = "停催动作")
    public PredictStopCallResp dealStopCallAction(@RequestBody PredictStopCallReq predictStopCallReq){
        // 参数校验
        if(predictStopCallReq==null){
            return PredictStopCallResp.success();
        }
        List<PredictStopCallReq> reqList = new ArrayList<>();
        reqList.add(predictStopCallReq);
        CaseStopActionRequest caseStopActionRequest = new CaseStopActionRequest();
        caseStopActionRequest.setPredictStopCallList(reqList);
        for (PredictStopCallReq req : caseStopActionRequest.getPredictStopCallList()) {
            if(StringUtils.isBlank(req.getUid()) || StringUtils.isBlank(req.getType())){
                if(Objects.equals(req.getType(), StopCallTypeEnum.STOP_BY_PHONE.name())){
                    if(StringUtils.isBlank(req.getPhone())){
                        PredictStopCallResp resp = new PredictStopCallResp();
                        resp.setCode(5002);
                        resp.setSuccess(false);
                        resp.setMsg("电话号码停呼必须传入电话号码");
                        return resp;
                    }
                }
                PredictStopCallResp resp = new PredictStopCallResp();
                resp.setCode(5001);
                resp.setSuccess(false);
                resp.setMsg("传入参数错误,请检查非空字段");
                return resp;
            }
        }
        return predictCallStopService.stopCall(caseStopActionRequest.getPredictStopCallList());
    }



}
