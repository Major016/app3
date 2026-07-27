package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.aibot.AibotQuestion;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.aibot.AibotAnswer;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotExecuteInfoResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotInfoResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotManageInfoResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotBase;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotSessionChat;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 机器人客户端
 *
 * @author wangdayong
 * @date 2025/04/17
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AiBotFeignClient {
    /**
     * 获取 AI Bot 会话聊天
     *
     * @param sessionId 会话 ID
     * @return 结果 DTO< 列表< Aibot 会话聊天>>
     */
    @GetMapping("/aibot/{session_id}/chat_list")
    ResultDto<List<AibotSessionChat>> getAiBotSessionChat(@PathVariable("session_id") String sessionId);

    /**
     * 执行AI机器人问答任务
     *
     * @param aiBotQuestion 用户向AI机器人提出的疑问，包含用户信息和问题详情
     * @return 包含AI机器人回答的ResultDto对象，如果出现错误，将包含相应的错误信息
     */
    @PostMapping("/aibot/excute")
    ResultDto<AibotAnswer> excuteAiBot(@RequestBody@Validated AibotQuestion aiBotQuestion);


    /**
     * 获取Aibot基础信息
     *
     * @param aibotId Aibot的唯一标识符，用于指定需要获取基础信息的Aibot
     * @return 返回一个ResultDto对象，其中封装了AibotAnswer对象，包含Aibot的基础信息
     */
    @GetMapping("/aibot/getAibotBase")
    ResultDto<AibotBase> getAibotBase(@RequestParam("aibotId") String aibotId);


    /**
     * 机器人测试通过状态更新
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 结果DTO
     */
    @GetMapping("/airobot/manage/test/pass/{aiRobotId}/{version}")
    @ApiOperation("机器人测试通过状态更新")
    ResultDto<Void> testPass(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version);

    /**
     * 获取机器人详情
     * @param aiRobotId 机器人id
     * @return 详情
     */
    @GetMapping("/airobot/manage/info_execute/{aiRobotId}")
    @ApiOperation("获取机器人版本详情")
    ResultDto<AiRobotExecuteInfoResp> queryExecuteRobotInfo(@PathVariable("aiRobotId") String aiRobotId);


    /**
     * 获取机器人列表
     * @return AiRobotInfoResp
     */
    @GetMapping("/list_train")
    @ApiOperation("获取机器人列表")
    ResultDto<List<AiRobotInfoResp>> queryRobotInfo();
}
