package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotVersionPromptInfoResp;
import cn.caijiajia.collectioncore.service.aicall.AiRobotVersionInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI机器人版本信息
 *
 * @author yaosongbing
 */
@RestController
@RequestMapping("/airobot/version-info")
@Api(tags = "AI机器人版本信息")
public class AiRobotVersionInfoController {

    @Autowired
    private AiRobotVersionInfoService aiRobotVersionInfoService;

    /**
     * 根据版本信息ID查询提示词信息
     *
     * @param id 版本信息主键ID
     * @return 提示词信息
     */
    @GetMapping("/prompt/{id}")
    @ApiOperation("根据版本信息ID查询提示词信息")
    public ResultDto<AiRobotVersionPromptInfoResp> queryPromptInfoById(@PathVariable("id") Long id) {
        return aiRobotVersionInfoService.queryPromptInfoById(id);
    }
}
