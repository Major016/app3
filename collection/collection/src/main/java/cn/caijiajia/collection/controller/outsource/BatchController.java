package cn.caijiajia.collection.controller.outsource;

import cn.caijiajia.collection.common.req.outsource.SendEmailReq;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping(value = "/outsource")
@Api(description = "委外自动化-批次功能管理")
public class BatchController {

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @ApiOperation(value = "同步委外批次", notes = "同步委外批次", httpMethod = "POST")
    @RequestMapping(value = "/sync/batches", method = RequestMethod.POST)
    public Object syncBatch() {
        return outSourceCollectionService.syncBatch();
    }


    @ApiOperation(value = "同步指定委外批次客户数据", notes = "同步指定委外批次客户数据", httpMethod = "POST")
    @RequestMapping(value = "/sync/{batch_code}/batches", method = RequestMethod.POST)
    public Object syncBatch(
            @PathVariable("batch_code") String batchCode
    ) {
        return outSourceCollectionService.syncBatchByCode(batchCode);
    }

    @ApiOperation(value = "获得批次分页数据", notes = "获得批次分页数据", httpMethod = "GET")
    @RequestMapping(value = "/batches", method = RequestMethod.GET)
    public Object getBatchData(
            @RequestParam(value = "batchCode", required = false) String batchCode,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "handCount", required = false) Integer handCount,
            @RequestParam(value = "unitId", required = false) Integer unitId,
            @RequestParam(value = "sendTimeStart", required = false) Long startTime,
            @RequestParam(value = "sendTimeEnd", required = false) Long endTime,
            @RequestParam(value = "pages", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo
    ) {
        if (pageSize > 50) {
            throw new CjjClientException(30000, "每页数据不能超过 50");
        }
        return outSourceCollectionService.getBatchForDataPage(batchCode, status, handCount, unitId, startTime, endTime, pageSize, pageNo);
    }

    @ApiOperation(value = "同步数据到对应委外公司的sftp上", notes = "同步数据到对应委外公司的sftp上", httpMethod = "POST")
    @RequestMapping(value = "/sync/{batch_code}/batches/sftp", method = RequestMethod.POST)
    public Object syncBatch2Sftp(
            @PathVariable("batch_code") String batchCode
    ) {
        outSourceCollectionService.syncBatch2Sftp(batchCode);
        return null;
    }

    @ApiOperation(value = "补推数据到对应委外公司的sftp上", notes = "补推数据到对应委外公司的sftp上", httpMethod = "POST")
    @RequestMapping(value = "/repost/{batch_code}/batches/sftp", method = RequestMethod.POST)
    public Object repostBatch2Sftp(
            @PathVariable("batch_code") String batchCode
    ) {
        outSourceCollectionService.repostBatch2Sftp(batchCode);
        return "DONE";
    }

    @ApiOperation(value = "发送邮件通知委外公司", notes = "发送邮件通知委外公司", httpMethod = "POST")
    @RequestMapping(value = "/sync/{batch_code}/send/mail", method = RequestMethod.POST)
    public Object sendEmail2OSCom(
            @PathVariable("batch_code") String batchCode,
            @RequestBody SendEmailReq sendEmailReq
            ) {
        outSourceCollectionService.sendEmail2OSCom(batchCode, sendEmailReq.getTheme());
        return null;
    }

    @ApiOperation(value = "作废指定批次", notes = "作废指定批次", httpMethod = "POST")
    @RequestMapping(value = "/batches/{id}", method = RequestMethod.POST)
    public Object syncBatch(@PathVariable("id") Long id) {
        return outSourceCollectionService.deleteBatchById(id);
    }
}
