package cn.caijiajia.aibotengine.service.sdkaction;


import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.pojo.po.KfAiRobotInteractiveModuleDetail;
import cn.caijiajia.aibotengine.pojo.bo.ReplySdkBO;
import cn.caijiajia.aibotengine.req.ReplySdkReq;
import cn.caijiajia.aibotengine.resp.ReplySdkResp;
import cn.caijiajia.aibotengine.service.KfAiRobotService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 回复 SDK 行动
 *
 * @author liuxiang
 * @date 2025/4/16
 */
@Component
@Slf4j
public class ReplySdkAction {

    @Resource
    private KfAiRobotService kfAiRobotService;

    /**
     * 执行
     *
     * @param req 需求
     * @return {@link ReplySdkResp }
     */
    public ReplySdkResp excute(ReplySdkReq req){
        log.info("执行回复sdk动作请求参数,{}",JSON.toJSONString(req));
        //2、查询模块对应的上线子版本,获取api配置信息调用API
        KfAiRobotInteractiveModuleDetail moduleDetail = kfAiRobotService.getOnlineVersion(req.getModuleId());
        log.info("回复sdk,查询模块对应的上线子版本：{}", JSON.toJSONString(moduleDetail));
        if (moduleDetail == null || StringUtils.isEmpty(moduleDetail.getDetail())) {
            log.warn("回复sdk,模块对应的上线子版本为空配置信息有误");
            return null;
        }
        //模块详细配置信息
        ReplySdkBO replySdkBO = JSON.parseObject(moduleDetail.getDetail(), ReplySdkBO.class);
        log.info("回复sdk,模块对应的上线子版本解析为：{}", JSON.toJSONString(replySdkBO));
        if  (MapUtils.isNotEmpty(req.getPlaceholdersParams())) {
            String replyContent = replySdkBO.getReplyContent();
            if (StringUtils.isNotEmpty(replyContent)) {
                //req.getParams() 用户输入的参数替换掉模板中的占位符参数
                StringSubstitutor sub = new StringSubstitutor(req.getPlaceholdersParams(), "${", "}");
                String result = sub.replace(replyContent);
                replySdkBO.setReplyContent(result);
            }
        } else {
            String replyContent = replySdkBO.getReplyContent();
            if (StringUtils.isNotEmpty(replyContent)) {
                // 无参数时将模板中所有占位符替换为空字符串
                StringSubstitutor sub = new StringSubstitutor(key -> " ");
                replySdkBO.setReplyContent(sub.replace(replyContent));
            }
        }
        ReplySdkResp result = ReplySdkResp.builder()
                .type(InteractiveModulesEnum.REPLY_ACTION.name())
                .replySdkBO(replySdkBO).build();
        log.info("ReplySdkAction，req:{},response：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        return result;
    }
}
