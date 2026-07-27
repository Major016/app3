package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.common.constant.BaiRongLoginReturnCodeEnum;
import cn.caijiajia.collection.common.req.bairong.BaiRongCaseReq;
import cn.caijiajia.collection.common.req.bairong.BaiRongLoginReq;
import cn.caijiajia.collection.common.req.bairong.BaiRongQueryReq;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseQueryResp;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseResp;
import cn.caijiajia.collection.common.resp.bairong.BaiRongLoginResp;
import cn.caijiajia.collection.common.resp.bairong.BaiRongDetailQueryResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.feign.client.HttpClientForward;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import junit.framework.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @author gufeng
 * @date 2021/6/22 | 11:26 上午
 * @Description: 百融相关接口处理类
 */
@Slf4j
@Component
public class BaiRongDelegator {

    //登录接口相关
    private static final String API_LOGIN = "/bankServer2/user/login.action";
    //数据处理统一接口相关
    private static final String API_DATA_HANDLER_COMMON = "/collectionai/v1/process";

    private final Configs configs;
    private final HttpClientServiceTemplate httpClientServiceTemplate;
    private final HttpClientForward httpClientForward;

    @Autowired
    public BaiRongDelegator(Configs configs, HttpClientServiceTemplate httpClientServiceTemplate,
            HttpClientForward httpClientForward) {
        this.configs = configs;
        this.httpClientServiceTemplate = httpClientServiceTemplate;
        this.httpClientForward = httpClientForward;
    }

    /**
     * 登陆获取token
     *
     * @return {@link String} tokenid
     */
    public String login() {

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        BaiRongLoginReq baiRongLoginReq = BaiRongLoginReq.builder()
                .userName(outSourceParamConf.getApiBairongUserName())
                .password(outSourceParamConf.getApiBairongPassword())
                .apiCode(outSourceParamConf.getApiBairongCode())
                .build();

        //Req
        log.info("百融登录接口请求体Req: {}", baiRongLoginReq);
        Map<String,String> map = JSONObject.parseObject(JSON.toJSONString(baiRongLoginReq), Map.class);
        BaiRongLoginResp baiRongLoginResp = JSON.parseObject(this.httpClientServiceTemplate.doPostForm("egressgateway",
                outSourceParamConf.getApi() + API_LOGIN,
                map,
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_FORM), BaiRongLoginResp.class);
        //Resp
        log.info("百融登录接口响应体Resp: {}", baiRongLoginResp);
        //assert response
        return this.assertLoginResp(baiRongLoginResp);
    }

    /**
     * assertLoginResp
     *
     * @param baiRongLoginResp {@link BaiRongLoginResp}
     * @return {@link String}
     */
    private String assertLoginResp(BaiRongLoginResp baiRongLoginResp) {

        //assert resp
        Assert.assertNotNull(baiRongLoginResp);
        if (BaiRongLoginReturnCodeEnum.SUCCESS.getCode().equals(baiRongLoginResp.getCode())) {
            Assert.assertNotNull(baiRongLoginResp.getTokenid());
            return baiRongLoginResp.getTokenid();
        } else {
            BaiRongLoginReturnCodeEnum returnCodeEnum =
                    BaiRongLoginReturnCodeEnum.getEnumByCode(baiRongLoginResp.getCode());
            throw new CjjServerException(500,
                    String.format("调用百融登录接口失败,reason: %s,handler: %s",
                            returnCodeEnum.getDesc(),
                            returnCodeEnum.getHandlerDesc()));
        }
    }

    /**
     * 百融数据处理统一接口,包括案件新增,案件更新,结案操作
     *
     * @param baiRongCaseReq {@link BaiRongCaseReq}
     * @return {@link String} tokenId
     */
    public BaiRongCaseResp dataHandlerCommon(BaiRongCaseReq baiRongCaseReq) {

        //Req
        log.info("百融数据处理统一接口请求体Req: {}", baiRongCaseReq);
        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        Map<String,String> map = JSONObject.parseObject(JSON.toJSONString(baiRongCaseReq), Map.class);
        BaiRongCaseResp baiRongCaseResp = JSON.parseObject(this.httpClientServiceTemplate.doPostForm("egressgateway",
                outSourceParamConf.getApi() + API_DATA_HANDLER_COMMON,
                map,
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_FORM), BaiRongCaseResp.class);
        //Resp
        log.info("百融数据处理统一接口响应体Resp: {}", baiRongCaseResp);
        return baiRongCaseResp;
    }

    /**
     * 上传数据结果查询接口
     *
     * @param baiRongQueryReq {@link BaiRongQueryReq}
     * @return {@link BaiRongDetailQueryResp}
     */
    public BaiRongCaseQueryResp queryUploadResult(BaiRongQueryReq baiRongQueryReq) {

        //Req
        log.info("上传数据结果查询接口请求体Req: {}", baiRongQueryReq);
        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        Map<String,String> map = JSONObject.parseObject(JSON.toJSONString(baiRongQueryReq), Map.class);
        BaiRongCaseQueryResp baiRongCaseQueryResp = JSON.parseObject(this.httpClientServiceTemplate.doPostForm("egressgateway",
                outSourceParamConf.getApi() + API_DATA_HANDLER_COMMON,
                map,
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_FORM), BaiRongCaseQueryResp.class);
        //Resp
        log.info("上传数据结果查询接口响应体Resp: {}", baiRongCaseQueryResp);
        return baiRongCaseQueryResp;
    }

    /**
     * 查询通话记录/短信催记详情接口
     *
     * @param baiRongQueryReq {@link BaiRongQueryReq}
     * @return {@link BaiRongDetailQueryResp}
     */
    public BaiRongDetailQueryResp queryRecordDetail(BaiRongQueryReq baiRongQueryReq) {

        //Req
        log.info("百融查询通话记录/短信催记详情接口请求体Req: {}", baiRongQueryReq);
        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        Map<String,String> map = JSONObject.parseObject(JSON.toJSONString(baiRongQueryReq), Map.class);
        BaiRongDetailQueryResp baiRongDetailQueryResp = JSON.parseObject(this.httpClientServiceTemplate.doPostForm("egressgateway",
                outSourceParamConf.getApi() + API_DATA_HANDLER_COMMON,
                map,
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_FORM), BaiRongDetailQueryResp.class);
        //Resp
        log.info("百融查询通话记录/短信催记详情接口响应体Resp: {}", baiRongDetailQueryResp);
        return baiRongDetailQueryResp;
    }

    /**
     * 百融下载语音流
     *
     * @param recordingUrl {@link String} 得到‘获取通话详情接口’中的recordingUrl字段的地址，在该地址后拼接公司的apiCode后使用get请求即可获取到语音文件流。
     * @return {@link OutputStream} 使用get请求即可获取到语音文件流。
     */
    public OutputStream downloadFileStream(String recordingUrl) throws IOException {

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());

        HttpServletRequest httpServletRequest = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest();
        HttpServletResponse httpServletResponse =
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getResponse();
        this.httpClientForward.forwardByServiceId(httpServletRequest,
                httpServletResponse,
                "egressgateway",
                recordingUrl + "&apiCode=" + outSourceParamConf.getApiBairongCode());
        if (httpServletResponse.getHeader("content-type").contains("audio")) {
            return httpServletResponse.getOutputStream();
        } else {
            throw new CjjServerException(500,
                    String.format("调用百融下载文件接口失败,reason: %s,handler: %s",
                            BaiRongLoginReturnCodeEnum.ERROR2.getDesc(),
                            BaiRongLoginReturnCodeEnum.ERROR2.getHandlerDesc()));
        }
    }

}
