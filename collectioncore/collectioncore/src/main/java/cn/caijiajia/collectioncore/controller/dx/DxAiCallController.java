package cn.caijiajia.collectioncore.controller.dx;

import cn.caijiajia.collectioncore.common.req.AiCallCancelRequest;
import cn.caijiajia.collectioncore.common.req.DxAiCallInnerAudioDownloadReq;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskParamPushRequest;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskPushActionRequest;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.req.DxQueryTemplateReq;
import cn.caijiajia.collectioncore.common.resp.DxQueryTemplateResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.collectioncore.service.aicall.dx.DxAiCallService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DxAiCallController电销AI外呼
 * @author liuxiang2640
 * @date 2024/09/04
 */
@RestController
@Slf4j
@Api(tags = "电销AI外呼")
public class DxAiCallController {

     @Resource
     private DxAiCallService dxAiCallService;
     @Resource
     private AiCallProducer aiCallProducer;

    /**
     * 接收通知中心电销AI外呼任务推送
     * @param request 请求参数
     * @return 处理结果
     */
    @PostMapping(value = "dx/aicall/task/receive")
    public Map<String,String> dxAiCallTaskReceive(@RequestBody @Validated DxAiCallTaskPushRequest request) {
        return  dxAiCallService.dxAiCallTaskReceive(request);
    }

    /**
     * 接收通知中心电销AI任务参数更新接口
     * @param request 请求参数
     * @return 处理结果
     * @throws Exception 异常
     */
    @PostMapping(value = "dx/aicall/taskparam/receive")
    public Map<String,String> dxAiCallTaskParamReceive(@RequestBody @Validated DxAiCallTaskParamPushRequest request) throws Exception {
        Map<String,String> responseBody = new HashMap<>();
        dxAiCallService.dxAiCallTaskParamReceive(request);
        responseBody.put("code","200");
        responseBody.put("desc","调用接口成功");
        return responseBody;
    }

    /**
     * 电销AI外呼任务推送动作接口（经营计划->this->捷通）
     * @param request req
     * @return result
     */
    @PostMapping(value = "dx/aicall/taskPush")
    public ResultDto taskPushAction(@RequestBody @Validated DxAiCallTaskPushActionRequest request)  {
        aiCallProducer.aiCallTaskFlowPeakShaving(request, AiCallTenantEnum.DX.name());
        return new ResultDto();
    }

    /**
     * 查询模板列表，上游通知中心配置使用
     * @param req 请求参数对象，包含查询模板列表所需的信息
     * @return 包含查询结果的Map对象，键分别为"code"、"desc"和"templateList"
     * "code"表示响应码，"desc"表示响应描述，"templateList"表示查询到的模板列表
     */
    @PostMapping(value = "/dx/aicall/queryTemplateList")
    public Map<String, Object> queryTemplateList(DxQueryTemplateReq req) {
        Map<String, Object> resMap = new HashMap<>(3);
        List<DxQueryTemplateResp> templateList = dxAiCallService.queryTemplateList(req);
        resMap.put("code", "200");
        resMap.put("desc", "查询成功");
        resMap.put("templateList", templateList);
        return resMap;
    }

    /**
     * 提供给通知中心录音下载
     *
     * @param request  请求
     * @param response 响应
     */
    @PostMapping(value = "dx/aicall/audios/download")
    public void audioDownload(@RequestBody @Validated DxAiCallInnerAudioDownloadReq request,
                              HttpServletResponse response) {
        dxAiCallService.downLoadDxAiCallAudio(request.getFileCode(), response);
    }


    /**
     * 电销外呼取消动作接口（经营计划->this->捷通）
     * @param aiCallCancelRequest 请求参数
     * @return 取消状态
     */
    @PutMapping(value = "dx/aicall/cancel")
    public ResultDto cancel(@RequestBody AiCallCancelRequest aiCallCancelRequest) {
        return dxAiCallService.cancel(aiCallCancelRequest);
    }

}
