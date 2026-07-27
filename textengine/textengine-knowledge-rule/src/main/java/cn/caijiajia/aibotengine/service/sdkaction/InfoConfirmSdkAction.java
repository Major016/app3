package cn.caijiajia.aibotengine.service.sdkaction;


import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.pojo.po.KfAiRobotInteractiveModuleDetail;
import cn.caijiajia.aibotengine.pojo.bo.InfoConfirmSdkBO;
import cn.caijiajia.aibotengine.req.InfoConfirmSdkReq;
import cn.caijiajia.aibotengine.resp.InfoConfirmSdkResp;
import cn.caijiajia.aibotengine.service.KfAiRobotService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 信息确认sdk动作
 * @author liuxiang
 * @description 信息确认sdk动作
 * @date 2025/4/16
 */
@Component
@Slf4j
public class InfoConfirmSdkAction {

    @Resource
    private KfAiRobotService kfAiRobotService;

    /**
     * 执行
     *
     * @param req 需求
     * @return {@link InfoConfirmSdkResp }
     */
    public InfoConfirmSdkResp excute(InfoConfirmSdkReq req){
        log.info("执行信息确认sdk动作请求参数,{}",JSON.toJSONString(req));
        //2、查询模块对应的上线子版本,获取api配置信息调用API
        KfAiRobotInteractiveModuleDetail moduleDetail = kfAiRobotService.getOnlineVersion(req.getModuleId());
        log.info("信息确认,查询模块对应的上线子版本：{}", JSON.toJSONString(moduleDetail));
        if (moduleDetail == null || StringUtils.isEmpty(moduleDetail.getDetail())) {
            log.warn("信息确认,模块对应的上线子版本为空配置信息有误");
            return null;
        }
        //模块详细配置信息
        InfoConfirmSdkBO infoConfirmSdkBO =  JSON.parseObject(moduleDetail.getDetail(), InfoConfirmSdkBO.class);
        log.info("信息确认,模块对应的上线子版本解析为：{}", JSON.toJSONString(infoConfirmSdkBO));
        //占位符参数不为空
        if  (MapUtils.isNotEmpty(req.getPlaceholdersParams())) {
            String informationDisplayModule = infoConfirmSdkBO.getInformationDisplayModule();
            if (StringUtils.isNotEmpty(informationDisplayModule)) {
                //req.getParams() 用户输入的参数替换掉模板中的占位符参数
                StringSubstitutor sub = new StringSubstitutor(req.getPlaceholdersParams(), "${", "}");
                String result = sub.replace(informationDisplayModule);
                infoConfirmSdkBO.setInformationDisplayModule(result);
            }
        }

        InfoConfirmSdkResp result = InfoConfirmSdkResp.builder()
                .type(InteractiveModulesEnum.CONFIRMATION_OF_INFORMATION.name())
                .infoConfirmSdkBO(infoConfirmSdkBO)
                .build();
        log.info("InfoConfirmSdkAction，req:{},response：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        return result;
    }
}
