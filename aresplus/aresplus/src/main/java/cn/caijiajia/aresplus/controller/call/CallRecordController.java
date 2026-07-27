package cn.caijiajia.aresplus.controller.call;

import cn.caijiajia.aresplus.application.service.CallRecordService;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 电话流水管理
 */
@RestController
@RequestMapping("/api/call")
@Api(value = "电话相关管理")
public class CallRecordController {

    @Resource
    private CallRecordService callRecordService;

    /**
     * 查询电话总结流水
     *
     * @param req 查询参数
     * @return 查询结果
     */
    @ApiOperation(value = "查询电话总结流水", notes = "查询电话总结流水")
    @PostMapping(value = "/query/followuporai")
    public PageResponse<FollowupQueryResp> queryFollowUpRecordList(@Valid @RequestBody FollowupRecordReq req) {
        return callRecordService.queryFollowUpRecordList(req);
    }
}
