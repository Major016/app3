package cn.caijiajia.aibotengine.service.sdkaction;


import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.pojo.po.KfAiRobotInteractiveModuleDetail;
import cn.caijiajia.aibotengine.pojo.bo.ContentSelectSdkBO;
import cn.caijiajia.aibotengine.req.ContentSelectSdkReq;
import cn.caijiajia.aibotengine.resp.ContentSelectSdkResp;
import cn.caijiajia.aibotengine.service.BaDouService;
import cn.caijiajia.aibotengine.service.KfAiRobotService;
import cn.caijiajia.aibotengine.util.PlaceholderExtractor;
import cn.caijiajia.textengine.knowledge.rule.context.enums.CardStyle;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotOptionsPayload;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 内容筛选sdk动作
 * @author liuxiang
 * @description 内容筛选sdk动作
 * @date 2025/4/16
 */
@Component
@Slf4j
public class ContentSelectSdkAction {

    @Resource
    private KfAiRobotService kfAiRobotService;

    @Resource
    private BaDouService baDouService;

    /**
     * 执行
     *
     * @param req 需求
     * @return {@link ContentSelectSdkResp }
     */
    public ContentSelectSdkResp excute(ContentSelectSdkReq req) {
        log.info("执行内容筛选sdk动作请求参数,{}", JSON.toJSONString(req));

        ContentSelectSdkResp result = new ContentSelectSdkResp();
        result.setType(InteractiveModulesEnum.CONTENT_FILTERING.name());
        //模块编号
        Long moduleId = req.getModuleId();
        String uid = req.getApiRequestParams().get("uId");
        if (null == uid) {
            log.warn("uid为空");
            return result;
        }
        //2、查询模块对应的上线子版本,获取api配置信息调用API
        KfAiRobotInteractiveModuleDetail moduleDetail = kfAiRobotService.getOnlineVersion(moduleId);
        log.info("查询模块对应的上线子版本：{}", JSON.toJSONString(moduleDetail));
        if (moduleDetail == null || StringUtils.isEmpty(moduleDetail.getDetail())) {
            log.warn("模块对应的上线子版本为空配置信息有误");
            return result;
        }
        //模块详细配置信息
        ContentSelectSdkBO contentSelectSdkBO = JSON.parseObject(moduleDetail.getDetail(), ContentSelectSdkBO.class);
        log.info("模块对应的上线子版本解析为：{}", JSON.toJSONString(contentSelectSdkBO));
        result.setContentSelectSdkBO(contentSelectSdkBO);
        String uniqueField = contentSelectSdkBO.getUniqueField();
        result.setUniqueFieldKey(uniqueField);
        result.setApiResponseDataKey(uniqueField.split("\\.")[0]);

        //badourobot.`core_api` API ID，内容筛选页面配置api后，前端将这个apiId传给后端，后端根据这个apiId查询出对应的API信息
        String customApiId = contentSelectSdkBO.getCustomApi();
        try {
            //调用配置的api，返回结果
            req.getApiRequestParams().put("badouChatId", req.getBadouChatId());
            Map<String, Object> baDouApiInvokeSdkResp = baDouService.getBaDouApiInvokeSdkResp(customApiId, uid, req.getApiRequestParams());
            result.setResultMap(baDouApiInvokeSdkResp);
            //JSONArray配置场景
            String cardType = contentSelectSdkBO.getCardType();
            CardStyle cardStyle = EnumUtils.getEnum(CardStyle.class, cardType);
            BotOptionsPayload botOptionsPayload = BotOptionsPayload.builder()
                    .guideText(contentSelectSdkBO.getResultText())
                    .cardStyle(cardStyle)
                    .build();
            List<ContentSelectSdkBO.TableRender> tableRenderList = contentSelectSdkBO.getTableRenderList();
            if (CollectionUtils.isNotEmpty(tableRenderList)
                    && !tableRenderList.isEmpty()
                    && StringUtils.isNotEmpty(tableRenderList.get(0).getKey())
                    && baDouApiInvokeSdkResp != null) {
                // 先提取head
                List<String> header = tableRenderList.stream()
                        .map(ContentSelectSdkBO.TableRender::getKey)
                        .toList();
                botOptionsPayload.setHeader(header);
                result.setOrdersType("1");
                String placeholderValue = tableRenderList.get(0).getValue();
                // 取出占位符参数repayInfoList.repayApplyNo
                List<String> placeholder = PlaceholderExtractor.extractPlaceholders(placeholderValue);
                if (CollectionUtils.isNotEmpty(placeholder) && !placeholder.isEmpty()) {
                    // 分割repayInfoList.repayApplyNo
                    //取出返回参数字段repayInfoList
                    String dataField = placeholder.get(0).split("\\.")[0];
                    //取出api返回参数字段repayInfoList对应的值
                    Object data = baDouApiInvokeSdkResp.get(dataField);
                    // 解析得到pk
                    String pk = uniqueField.replace(dataField + ".", "");
                    List<BotOptionsPayload.Option> options = new ArrayList<>();
                    if (data instanceof JSONArray jsonArray) {
                        for (Object dataObject : jsonArray) {
                            BotOptionsPayload.Option option = BotOptionsPayload.Option.builder()
                                    .pk(JsonPath.read(dataObject, pk))
                                    .build();
                            List<String> optionValues = new ArrayList<>();
                            for (ContentSelectSdkBO.TableRender tableRender : tableRenderList) {
                                //key中文名(例如 还款申请，还款日期，还款状态)，value对应json path路径a.b.c格式
                                String key = tableRender.getKey();
                                String jsonPath = tableRender.getValue();
                                List<String> stringList = PlaceholderExtractor.extractPlaceholders(jsonPath);
                                String afterJsonPath = stringList.get(0).replace(dataField + ".", "");
                                Object pathValue = JsonPath.read(dataObject, afterJsonPath);
                                if (pathValue == null) {
                                    log.warn("ContentSelectSdkAction fail,key,{},value,{}", key, jsonPath);
                                    continue;
                                }
                                optionValues.add(pathValue.toString());
                            }
                            option.setValues(optionValues);
                            options.add(option);
                        }
                    }
                    botOptionsPayload.setOptions(options);
                }
            } else if (CollectionUtils.isNotEmpty(contentSelectSdkBO.getLevelStringResult())
                    && baDouApiInvokeSdkResp != null) {
                result.setOrdersType("2");
                // List<String> 场景
                String placeholderValue = contentSelectSdkBO.getLevelStringResult().get(0);
                //取出占位符参数repayInfoList.repayApplyNo
                List<String> placeholder = PlaceholderExtractor.extractPlaceholders(placeholderValue);
                if (CollectionUtils.isNotEmpty(placeholder) && !placeholder.isEmpty()) {
                    //分割repayInfoList.repayApplyNo，取出返回参数字段repayInfoList
                    String dataField = placeholder.get(0).split("\\.")[0];
                    //取出api返回参数字段repayInfoList对应的值
                    Object data = baDouApiInvokeSdkResp.get(dataField);
                    List<BotOptionsPayload.Option> options = new ArrayList<>();
                    List<String> header = new ArrayList<>();
                    if (data instanceof JSONArray jsonArray) {
                        parseList(jsonArray, header, options);
                    } else if (data instanceof String dataString) {
                        String[] dataSplit = dataString.split("\n");
                        parseList(Arrays.asList(dataSplit), header, options);
                    }
                    botOptionsPayload.setOptions(options);
                    botOptionsPayload.setHeader(header);
                }
            }
            result.setOrdersList(JSON.toJSONString(botOptionsPayload));
        } catch (Exception e) {
            log.warn("ContentSelectSdkAction fail", e);
        }
        log.info("ContentSelectSdkAction，req:{},response：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        return result;
    }

    /**
     * 解析列表
     *
     * @param itemList JSON 数组
     * @param header    头部
     * @param options   选项
     */
    private void parseList(List<Object> itemList, List<String> header, List<BotOptionsPayload.Option> options) {
        boolean headAdd = true;
        for (Object dataObject : itemList) {
            List<String> values = Lists.newArrayList();
            String dataString = dataObject.toString();
            BotOptionsPayload.Option option = BotOptionsPayload.Option.builder()
                    .pk(dataString)
                    .build();
            // 解析dataObject
            String[] split = dataString.split("，");
            // header 目前发现自己拼接的筛选项长度可能不一致，当长度不一致，则清空header，重新添加
            if (header.size() < split.length) {
                header.clear();
                headAdd = true;
            }
            for (String pair : split) {
                String[] item = pair.split("：");
                if (headAdd) {
                    header.add(item[0]);
                }
                values.add(item[1]);
            }
            headAdd = false;
            option.setValues(values);
            options.add(option);
        }
    }
}
