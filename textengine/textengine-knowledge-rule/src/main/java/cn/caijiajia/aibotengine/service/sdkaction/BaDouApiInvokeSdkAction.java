package cn.caijiajia.aibotengine.service.sdkaction;


import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.req.BaDouApiInvokeSdkReq;
import cn.caijiajia.aibotengine.service.BaDouService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 八斗API调用sdk动作
 *
 * @author liuxiang
 * @date 2025/5/06
 */
@Component
@Slf4j
public class BaDouApiInvokeSdkAction {

    @Resource
    private BaDouService baDouService;

    /**
     * 执行
     *
     * @param req 需求
     * @return {@link Map }<{@link String },{@link Object }>
     */
    public Map<String,Object> excute(BaDouApiInvokeSdkReq req){
        log.info("BaDouApiInvokeSdkAction,八斗API调用sdk动作请求参数,{}",JSON.toJSONString(req));
        Map<String, Object> result=new HashMap<>();
        result.put("type", InteractiveModulesEnum.CONTENT_FILTERING.name());
        //八斗 core_Api id
        String badouApiId = req.getApiId();
        String uid = req.getApiRequestParams().get("uId");

        try{
            req.getApiRequestParams().put("badouChatId",req.getBadouChatId());
            Map<String, Object> baDouApiInvokeSdkResp = baDouService.getBaDouApiInvokeSdkResp(badouApiId, uid, req.getApiRequestParams());
            if(Objects.nonNull(baDouApiInvokeSdkResp)){
                result.putAll(baDouApiInvokeSdkResp);
            }
        } catch (Exception e){
            result.put("error_message","调用八斗api失败:"+e.getMessage());
            log.warn("BaDouApiInvokeSdkAction fail",e);
        }
        log.info("BaDouApiInvokeSdkAction，req:{},response：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        return result;
    }


}
