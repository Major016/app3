package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.req.SaveMedCaseResultActionReq;
import cn.caijiajia.collectionengine.service.MedCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 调解相关接口
 *
 * @author shijianpeng
 */
@Api("调解相关接口")
@RestController
public class MedCaseController {
    @Resource
    private MedCaseService medCaseService;

    /**
     * 调解分案结果落数动作
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation(value = "调解分案结果落数动作", notes = "调解分案结果落数动作", httpMethod = "POST")
    @PostMapping(value = "/med/saveMedCaseResultAction")
    public CommonResult saveMedCaseResultAction(@RequestBody SaveMedCaseResultActionReq req) {
        try {
            medCaseService.saveMedCaseResultAction(req);
        } catch (CjjClientException e) {
            return new CommonResult(false, e.getCode(), e.getMessage());
        } catch (Exception e) {
            return new CommonResult(false, 500, "记录调解案件结果失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "记录调解案件结果成功");
    }

}
