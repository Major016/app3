package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotBasicInfoQueryReq;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotBasicInfoResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotManageResps;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * AI机器人配置管理 FeignClient
 *
 * @author zengfan
 * @date 2026/05/14
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AiBotManageFeignClient {

    /**
     * 根据机器人id获取机器人详情
     *
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    @GetMapping("/airobot/manage/info/{aiRobotId}")
    ResultDto<AiRobotManageResps> getRobotDetail(@PathVariable("aiRobotId") String aiRobotId);

    /**
     * 查询所有机器人基础信息
     *
     * @param req 查询请求体
     * @return 机器人基础信息列表
     */
    @PostMapping("/airobot/manage/basicInfo/list")
    ResultDto<List<AiRobotBasicInfoResp>> queryBasicInfoList(@RequestBody AiRobotBasicInfoQueryReq req);
}
