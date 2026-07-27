package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.req.UpdateRingingResultReq;
import cn.caijiajia.collectionengine.service.CallRecordService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 话务相关接口
 */
@Slf4j
@RestController
@RequestMapping(value = "/call")
@Api(description = "话务相关接口")
public class CallRecordController {

    /**
     * 话务服务
     */
    @Autowired
    public CallRecordService callRecordService;

    /**
     * 话务振铃结果更新
     * @param req req
     * @return CommonResult
     */
    @ApiOperation(value = "话务振铃结果更新", notes = "话务振铃结果更新")
    @PostMapping(value = "/updateRingingResult")
    public CommonResult updateRingingResult(@RequestBody UpdateRingingResultReq req){
        String res = null;
        try {
            res = callRecordService.updateRingingResult(req);
            if(StringUtils.isEmpty(res)){
                res = "更新成功";
                return new CommonResult(true, 200, "话务振铃结果更新已触发。执行结果：" + res);
            }
        } catch (Exception ex) {
            log.warn("话务振铃结果更新失败：{}", ex.getMessage());
            return new CommonResult(false, 500, "话务振铃结果更新失败" + ex.getMessage());
        }
        return new CommonResult(false, 500, "话务振铃结果更新已触发。执行结果：" + res);
    }
}
