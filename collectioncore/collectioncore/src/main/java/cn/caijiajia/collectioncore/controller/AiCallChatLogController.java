package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.service.aicall.AiCallChatLogService;
import cn.caijiajia.collectioncore.service.aicall.dx.DxAiCallService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/15 9:41
 */
@RestController
@RequestMapping
@Api(tags = "Ai外呼对话服务")
@Slf4j
public class AiCallChatLogController {

    @Autowired
    private AiCallChatLogService aiCallChatLogService;

    @Autowired
    private DxAiCallService dxAiCallService;

    /**
     * 获取AI外呼aiCallChatLog
     * @param callSerial 外呼流水
     * @param tenant 租户
     * @return chatLog
     */
    @GetMapping("/aiCallChatLog/{callSerial}")
    @ApiOperation(value = "获取聊天记录")
    public ResultDto<List<AiCallChatLogResp>> getChatLog(@PathVariable String callSerial,
                                                         @ApiParam(name = "tenant", value = "租户") @RequestParam(value = "tenant",required = false) String tenant) {
        List<AiCallChatLogResp> aiCallChatLogRespList = null;
        if (AiCallTenantEnum.DX.name().equals(tenant)) {
            aiCallChatLogRespList = dxAiCallService.getChatLogByCallSerial(callSerial);
        } else if (AiCallTenantEnum.DH.name().equals(tenant) || StringUtils.isBlank(tenant)) {
            aiCallChatLogRespList = aiCallChatLogService.getChatLogByCallSerial(callSerial);
        } else {
            aiCallChatLogRespList = new ArrayList<>();
        }
        return ResultDto.success(aiCallChatLogRespList);
    }
}
