package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.outsourcing.YdmColRecordReq;
import cn.caijiajia.collection.bo.outsourcing.YdmColRecordResReq;
import cn.caijiajia.collection.common.req.yundianmao.GetBatchTokenReq;
import cn.caijiajia.collection.common.req.yundianmao.GetTokenReq;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.*;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.util.AESUtils;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 10:15
 * @Description: 对接云电猫api  http请求
 * 请求云电猫api步骤：
 * 1、使用账号密码获取token
 * 2、调取接口吧token作为参数录入
 * 注意：token有过期时间，对接人申明是1天，实际测试接口为十几分钟，建议每次调取获取新的
 */
@Component
@Slf4j
public class YdmDelegator {

    @Autowired
    private Configs configs;

    //获取token接口
    private static final String API_GET_TOKEN = "/botdata/v1/token/getToken";
    //获取导入批次的batchToken
    private static final String API_GET_BATCH_TOKEN = "/botdata/v1/batch/getBatchToken";
    //按上边获取batchToken上传案件
    private static final String API_IMPORT_CASE_BASE_INFO = "/botdata/v1/case/importCaseBaseinfo";
    //查询云电猫案件信息
    private static final String GET_CASE = "/botdata/v1/case";
    //更新云电猫案件信息
    private static final String UPADTE_CASE = "/botdata/v1/case";
    // 获取云电猫案件催记交互信息
    private static final String GET_COLLECTION_CHAT_RECORD_LIST = "/botdata/v1/case/getCollectionChatRecordList";
    // 获取云电猫案件催记信息
    private static final String GET_COLLECTION_RECORD_LIST = "/botdata/v1/case/getCollectionRecordList";

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;
    @Autowired
    private EgressgatewayFeignClient egressgatewayFeignClient;

    /**
     * @auther: changyong
     * @date: 2018/5/7 上午10:17
     * @Description:根据账号密码获取token
     */
    public GetTokenResp getToken() {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetTokenReq req = new GetTokenReq();
        req.setUserName(outSourceParamConf.getApiYundianmaoUsername());
        req.setPassword(outSourceParamConf.getApiYundianmaoPassword());
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_GET_TOKEN
                                + "?userName=" + outSourceParamConf.getApiYundianmaoUsername()
                                + "&password=" + outSourceParamConf.getApiYundianmaoPassword(),
                        JSON.toJSONString(req),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                GetTokenResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/7 下午2:30
     * @Description: 根据令牌获取上传案件批次令牌batchToken
     */
    public GetBatchTokenResp getBatchToken() {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        // 获取令牌 token
        GetTokenResp getTokenResp = this.getToken();
        GetBatchTokenReq req = new GetBatchTokenReq();
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_GET_BATCH_TOKEN
                                + "?token=" + getTokenResp.getData(),
                        JSON.toJSONString(req),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                GetBatchTokenResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/7 下午2:30
     * @Description: 根据令牌获取上传案件批次令牌batchToken
     */
    public GetBatchTokenResp getBatchToken(String token) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetBatchTokenReq req = new GetBatchTokenReq();
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_GET_BATCH_TOKEN
                                + "?token=" + token,
                        JSON.toJSONString(req),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                GetBatchTokenResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/7 上午10:24
     * @Description: 批次上传案件给第三方云电猫催收平台
     */
    public ImportCaseBaseInfoResp importCase(ImportCaseBaseInfoReq importCaseReq) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        String result;
        ImportCaseBaseInfoReq importCaseNewReq = JSON.parseObject(JSON.toJSONBytes(importCaseReq),ImportCaseBaseInfoReq.class);
        log.info("beforease:{}",importCaseNewReq);
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> list = importCaseNewReq.getCaseBaseInfoList();
        if(CollectionUtils.isNotEmpty(list)){
            list.stream().forEach(vo->{
                ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo = vo.getCaseVo();
                if(robotCaseVo!=null){
                    String aesIdno = StringUtils.isNotBlank(robotCaseVo.getIdNo())? AESUtils.AESEncode(robotCaseVo.getIdNo(),configs.getKuliAesKey()):"";
                    robotCaseVo.setIdNo(aesIdno);
                    String aesMobile = StringUtils.isNotBlank(robotCaseVo.getMobile())? AESUtils.AESEncode(robotCaseVo.getMobile(),configs.getKuliAesKey()):"";
                    robotCaseVo.setMobile(aesMobile);
                }
                List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList=vo.getContactVoList();
                if(CollectionUtils.isNotEmpty(propertyContactVoList)){
                    propertyContactVoList.stream().forEach(pro->{
                        String aesDetail = StringUtils.isNotBlank(pro.getDetail())?AESUtils.AESEncode(pro.getDetail(),configs.getKuliAesKey()):"";
                        pro.setDetail(aesDetail);
                    });
                }

            });
        }
        log.info("afterase:{}",importCaseNewReq);

        if(configs.getCollectionKunLiImport() == 1){
            result = httpClientServiceTemplate.doPostJson("egressgateway",
                    outSourceParamConf.getApi() + API_IMPORT_CASE_BASE_INFO,
                    JSON.toJSONString(importCaseNewReq),
                    null,
                    HttpMediaTypeConstant.MEDIA_TYPE_JSON
            );
        }else{
            result = FeignClientDelegator.doDelegate(
                    () -> egressgatewayFeignClient.importCase(JSON.toJSONString(importCaseReq)),
                    "根据uid查询用户申请信息",
                    "collection:klimportCase:connectTimeout",
                    "collection:klimportCase:readTimeout");
        }
        return JSON.parseObject(
                result,
                ImportCaseBaseInfoResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午3:14
     * @Description: 获取云电猫案件信息
     */
    public GetCaseResp getCase(Map<String, String> param) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetTokenResp tokenres = this.getToken();
        param.put("token", tokenres.getData());
        return JSON.parseObject(
                httpClientServiceTemplate.doGet("egressgateway",
                        outSourceParamConf.getApi() + GET_CASE,
                        param,
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_FORM
                ),
                GetCaseResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午3:14
     * @Description: 更新云电猫案件信息，可以停催等操作
     */
    public UpdateCaseResp updateCase(UpdateCaseReq req) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetTokenResp tokenres = this.getToken();
        req.setToken(tokenres.getData());
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + UPADTE_CASE,
                        JSON.toJSONString(req),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON
                ),
                UpdateCaseResp.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午3:14
     * @Description: 获取云电猫案件催记信息
     */
    public YdmColRecordReq getCollectionChatRecordList(Map<String, String> param) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetTokenResp tokenres = this.getToken();
        StringBuffer dataUrl = new StringBuffer("?token=");
        dataUrl.append(tokenres.getData());
        dataUrl.append("&batchNo=");
        dataUrl.append(param.get("batchNo"));
        dataUrl.append("&aCaseId=");
        dataUrl.append(param.get("aCaseId"));
        return JSON.parseObject(httpClientServiceTemplate.doPostForm("egressgateway",
                outSourceParamConf.getApi()
                        + GET_COLLECTION_CHAT_RECORD_LIST + dataUrl,
                null,
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_MULTIPART_FORM_DATA),
                YdmColRecordReq.class
        );
    }

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午3:14
     * @Description: 获取云电猫案件催记信息
     */
    public YdmColRecordResReq getCollectionRecordList(Map<String, String> param) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("kunli_ai");
        GetTokenResp tokenres = this.getToken();
        StringBuffer dataUrl = new StringBuffer("?token=");
        dataUrl.append(tokenres.getData());
        dataUrl.append("&batchNo=");
        dataUrl.append(param.get("batchNo"));
        dataUrl.append("&aCaseId=");
        dataUrl.append(param.get("aCaseId"));
        return JSON.parseObject(
                httpClientServiceTemplate.doPostForm("egressgateway",
                        outSourceParamConf.getApi()
                                + GET_COLLECTION_RECORD_LIST + dataUrl,
                        null,
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_MULTIPART_FORM_DATA),
                YdmColRecordResReq.class
        );
    }

}
