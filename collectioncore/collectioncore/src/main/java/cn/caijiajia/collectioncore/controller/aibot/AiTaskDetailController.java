package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTaskDetailListReq;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.service.aibot.AiTaskDetailService;
import cn.sunline.common.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 文件名：AiTaskManageController
 * 创建日期：2025/10/17
 * 作者：wangtianqi
 */
@RestController
@RequestMapping("/aitask/detail")
@Api(tags = "任务明细管理")
public class AiTaskDetailController {

    @Autowired
    private AiTaskDetailService aiTaskDetailService;


    /**
     * 任务明细列表
     *
     * @param aiTaskDetailListReq 任务明细列表请求
     * @return 任务明细列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "任务明细列表")
    public ResultDto<PageBean<AiTaskDetailListResp>> list(@RequestBody AiTaskDetailListReq aiTaskDetailListReq) {
        if (aiTaskDetailListReq == null) {
            return ResultDto.fail(500, "请求参数不能为空");
        }
        return ResultDto.success(aiTaskDetailService.queryAiTaskDetailByPage(aiTaskDetailListReq));

    }


    /**
     * 保存任务明细日志
     *
     * @param recordNo 记录编号
     * @param callNo   调用编号
     * @return 保存结果
     */
    @GetMapping("/save_log")
    @ApiOperation(value = "保存任务明细日志")
    public ResultDto<Void> saveLog(@RequestParam("recordNo") String recordNo, @RequestParam("callNo") String callNo) {
        if (StringUtils.isEmpty(recordNo) || StringUtils.isEmpty(callNo)) {
            return ResultDto.fail(500, "请求参数不能为空");
        }
        aiTaskDetailService.saveRecordLog(recordNo, callNo);
        return ResultDto.success(null);
    }

}