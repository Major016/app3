package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.AiCallRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.service.aicall.AiCallRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 10:16
 */
@RestController
@RequestMapping
@Api(tags = "外呼记录服务")
public class AiCallRecordController {

    @Autowired
    private AiCallRecordService aiCallRecordService;

    /**
     * 获取记录
     *
     * @param aiCallRecordQueryRequest AI 通话记录查询请求
     * @return 结果 DTO< Page Bean< AI 调用记录 resp>>
     */
    @PostMapping("/aiCallRecord/getRecord")
    @ApiOperation("根据条件获取外呼记录")
    public ResultDto<PageBean<AiCallRecordResp>> getRecord(@RequestBody AiCallRecordQueryRequest aiCallRecordQueryRequest) {
        ResultDto<PageBean<AiCallRecordResp>> resultDto = new ResultDto<>();
        PageBean<AiCallRecordResp> aiCallRecordRespPageBean=aiCallRecordService.getAiCallRecord(aiCallRecordQueryRequest);
        resultDto.setData(aiCallRecordRespPageBean);
        return resultDto;
    }

    /**
     * 按 bizSerial 获取记录结果
     *
     * @param bizSerials 业务序列
     * @return 结果 DTO
     */
    @GetMapping ("/getRecordResultByBizserials/{bizSerials}")
    @ApiOperation("根据Bizserial获取外呼结果")
    public ResultDto getRecordResultByBizserial(@PathVariable String bizSerials) {
        aiCallRecordService.getRecordResultByBizserial(bizSerials);
        return new ResultDto();
    }
}
