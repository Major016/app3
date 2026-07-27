package cn.caijiajia.textengine.acl.collectioncallservice;


import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.textengine.acl.req.collectioncallservice.DialogueGenerateReq;
import cn.caijiajia.textengine.acl.req.collectioncallservice.GreetingGenerateReq;
import cn.caijiajia.textengine.acl.req.collectioncallservice.IntentRecognizeReq;
import cn.caijiajia.textengine.acl.resp.collectioncallservice.CollectionCallBaseResp;
import cn.caijiajia.textengine.acl.resp.collectioncallservice.GreetingGenerateResp;
import cn.caijiajia.textengine.acl.resp.collectioncallservice.IntentRecognizeResp;
import cn.caijiajia.textengine.common.domain.RobotRelationConfigInfo;
import cn.caijiajia.textengine.util.ExpUtil;
import cn.caijiajia.textengine.util.HttpClientUtil;
import cn.caijiajia.textengine.util.MonitorMetricsReport;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 贷后语音模型服务
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class CollectionCallServiceAcl {


    @Resource
    private HttpClientUtil httpClientUtil;


    @Resource
    private MonitorMetricsReport monitorMetricsReport;



    /**
     * 意图识别接口
     *
     * @param request 请求参数
     * @param configInfo configInfo
     * @return 意图识别结果
     */
    public IntentRecognizeResp intentRecognize(IntentRecognizeReq request, RobotRelationConfigInfo configInfo) {
        try {
            if(StringUtils.isBlank(configInfo.getModelUrl())){
                return null;
            }

            log.info("[CollectionCallServiceAcl][intentRecognize] request = {} configInfo = {}", JSON.toJSONString(request), JSON.toJSONString(configInfo));

            String result = httpClientUtil.post(configInfo.getModelUrl(), JSON.toJSONString(request));

            log.info("[CollectionCallServiceAcl][intentRecognize] resp = {} robotRelationId = {}", result, configInfo.getRelationUuid());

            CollectionCallBaseResp<IntentRecognizeResp> intentRecognize = JSON.parseObject(result, new TypeReference<>() {
            });
            if (Objects.isNull(intentRecognize)) {
               return null;
            }
            return intentRecognize.getData();
        } catch (Exception e) {
            monitorMetricsReport.errorReport("intent_model_error");
            log.error("[CollectionCallServiceAcl][intentRecognize]  robotRelationId = {} , Exception", configInfo.getRelationUuid(), e);
            return null;
        }
    }


    /**
     * 调用对话生成流式接口
     *
     * @param request 请求参数
     * @param configInfo configInfo
     * @return Feign原始Response（用于流式读取）
     */
    public Flux<String> generateDialogue(DialogueGenerateReq request, RobotRelationConfigInfo configInfo) {
        try {
            if(StringUtils.isBlank(configInfo.getModelUrl())){
                return Flux.empty();
            }

            log.info("[CollectionCallServiceAcl][generateDialogue] request = {} configInfo = {}", JSON.toJSONString(request), JSON.toJSONString(configInfo));
            return httpClientUtil.postStreamSse(configInfo.getModelUrl(), JSON.toJSONString(request));
        } catch (Exception e) {
            monitorMetricsReport.errorReport("generate_dialogue_error");
            log.error("[CollectionCallServiceAcl][generateDialogue] robotRelationId = {} , Exception", configInfo.getRelationUuid(), e);
            throw new CjjServerException(e);
        }
    }


    /**
     * 开场白生成接口
     *
     * @param request 请求参数
     * @param   configInfo configInfo
     * @return 开场白生成结果
     */
    public GreetingGenerateResp generateGreeting(GreetingGenerateReq request, RobotRelationConfigInfo configInfo) {
        try {

            if(StringUtils.isBlank(configInfo.getModelUrl())){
                return null;
            }

            log.info("[CollectionCallServiceAcl][generateGreeting] request = {}  configInfo = {}", JSON.toJSONString(request), JSON.toJSONString(configInfo));


            String result = httpClientUtil.post(configInfo.getModelUrl(), JSON.toJSONString(request));

            log.info("[CollectionCallServiceAcl][generateGreeting] resp = {}  robotRelationId = {}", result, configInfo.getRelationUuid());

            CollectionCallBaseResp<GreetingGenerateResp> generateGreetingResp = JSON.parseObject(result, new TypeReference<>() {
            });
            if (Objects.isNull(generateGreetingResp)) {
                throw ExpUtil.of(500, "获取开场白失败", HttpStatus.INTERNAL_SERVER_ERROR.value()).unchecked();
            }
            return generateGreetingResp.getData();
        } catch (Exception e) {
            monitorMetricsReport.errorReport("generate_greeting_error");
            log.error("[CollectionCallServiceAcl][generateGreeting]  robotRelationId = {} , Exception", configInfo.getRelationUuid(), e);
            throw new CjjServerException(e);
        }
    }


}
