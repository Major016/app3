package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.req.jiusi.JiuSiRepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;

/**
 *
 * @author changyong
 * @date 2020/4/26 | 11:26 上午
 *
 * @Description:
 */
@Component
@Slf4j
public class JiuSiAIDelegator {

    @Autowired
    private Configs configs;

    //更新实时还款接口
    private static final String API_POST_REPAY_RECORD = "/repayRecord";
    private static final String API_POST_AUDIO_FINISHED_NOTIFY = "/notify/audioFinishedNotify";

    @Autowired
    SftpService sftpService;

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    public static final String CONTENT_TYPE = "application/json; charset=utf-8";

    /**
     *
     * @author changyong
     * @date 2020/4/26 | 5:40 下午
     *
     * @Description:
     * 上传逾期客户文本数据
     *
     * @param:
     * @return:
     */
    public void uploadFile(InputStream inputStream, String ftpFolder, String ftpFileName) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceParamConf.getJiusiFtpIp())
                .port(outSourceParamConf.getJiusiFtpPort())
                .username(outSourceParamConf.getJiusiFtpUser())
                .password(outSourceParamConf.getJiusiFtpPwd())
                .build();
        sftpService.uploadForIsByMk(sftpServer, inputStream, "/"+ftpFolder, ftpFileName);
    }

    /**
     *
     * @author changyong
     * @date 2020/4/26 | 11:33 上午
     *
     * @Description: 更新还款，部分还款等客户数据
     *
     * @param: 
     * @return: 
     */
    public RepayRecordResp repayRecord(JiuSiRepayRecordReq req) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() +"/huanbei-adapter"+ API_POST_REPAY_RECORD,
                        JSON.toJSONString(req),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                RepayRecordResp.class
        );
    }

    /**
     * 生成请求headers
     */
    private Map<String, String> generateHeaders(OutSourceParamConf outSourceParamConf) {
        String appKey = outSourceParamConf.getJiusiAppKey();
        String appSecret = outSourceParamConf.getJiusiAppSecret();
//        String appKey = "1bfb80f0e84ff728";
//        String appSecret = "e71ac2e38b3e5feadd0439b51d3b586d";
        String timestamp = System.currentTimeMillis() + "";
        String sign = genSign(appKey, appSecret, timestamp);

        Map<String, String> headers = Maps.newHashMap();
        headers.put("Content-Type", CONTENT_TYPE);
        headers.put("appKey", appKey);
        headers.put("timestamp", timestamp);
        headers.put("sign", sign);
        return headers;
    }

    public static String genSign(String appKey, String appSecret, String timestamp) {
        StringBuffer sb = new StringBuffer(appKey);
        sb.append(timestamp);
        String sha1 = hmacSha1(sb.toString(), appSecret);

        return sha1;
    }

    /**
     * HmacSHA1
     *
     * @param data
     * @param key
     * @return
     */
    public static String hmacSha1(String data, String key) {
        String result = "";
        if (data == null || data.isEmpty() || key == null || key.isEmpty()) {
            return result;
        }
        try {
            SecretKeySpec signingKey = new SecretKeySpec(key.getBytes(), "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal(data.getBytes());
            result = Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            //logger.error("Failed to generate HMAC : " + e.getMessage(), e);
            e.printStackTrace();
        }
        return result;
    }

}
