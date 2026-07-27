package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;

import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 观远工具类
 *
 * @author shijianpeng
 */
@Slf4j
public class GuanbiUtils {

    /**
     * 组装观远报表Url
     *
     * @param baseUrl        基础Url
     * @param pageId         观远pageId
     * @param externalUserId 第三方系统用户ID
     * @param privateKey     私钥
     * @return String
     */
    public static String getCommonUrl(String baseUrl, String pageId, String externalUserId, String privateKey) {
        String ssoToken = generateSsoToken(externalUserId, privateKey);
        return appendCommonUrl(baseUrl, pageId, ssoToken);
    }

    /**
     * 组装通用Url
     *
     * @param baseUrl  基础Url
     * @param pageId   pageId
     * @param ssoToken ssoToken
     * @return String
     */
    public static String appendCommonUrl(String baseUrl, String pageId, String ssoToken) {
        // 组装基础Url
        String pageBaseUrl = appendBaseUrl(baseUrl, pageId);
        // 组装公用参数Url
        return appendPublicParam(pageBaseUrl, ssoToken);
    }

    /**
     * 组装基础Url
     *
     * @param baseUrl 基础Url
     * @param pageId  pageId
     * @return String
     */
    public static String appendBaseUrl(String baseUrl, String pageId) {
        return baseUrl + "/page/" + pageId;
    }

    /**
     * 组装公用参数Url
     *
     * @param baseUrl  基础Url
     * @param ssoToken ssoToken
     * @return String
     */
    public static String appendPublicParam(String baseUrl, String ssoToken) {
        return baseUrl + "?provider=guanbi&ps=iframe2&viewMode=readonly&ssoToken=" + ssoToken;
    }

    /**
     * 拼接公司名称过滤条件
     *
     * @param url             url
     * @param filterId        过滤卡片Id（注意，观远过滤条件卡片一经新建，则除删除外，不会变化）
     * @param companyNameList 公司名称
     * @return String
     */
    public static String appendFilterCompanyName(String url, String filterId, List<String> companyNameList) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(url);
        for (String companyName : companyNameList) {
            stringBuilder.append("&").append(filterId).append("=").append(companyName);
        }
        return stringBuilder.toString();
    }

    /**
     * 生成SSOToken
     *
     * @param externalUserId 第三方系统用户ID
     * @param privateKey     私钥
     * @return String
     */
    public static String generateSsoToken(String externalUserId, String privateKey) {
        Map<String, Object> paramsMap = new HashMap<>(3);
        // 提供者
        paramsMap.put("domainId", "guanbi");
        // 第三方系统用户ID
        paramsMap.put("externalUserId", externalUserId);
        paramsMap.put("timestamp", System.currentTimeMillis());
        String ssoToken;
        String dataStr = JSON.toJSONString(paramsMap, SerializerFeature.MapSortField);
        try {
            RSAPrivateKey rsaPrivateKey = RsaUtil.getPrivateKey(privateKey);
            String encodeData = RsaUtil.privateEncrypt(dataStr, rsaPrivateKey);
            ssoToken = RsaUtil.toHexString(encodeData);
            log.debug("ssoToken:{}", ssoToken);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            log.error("error,dataStr:{}", dataStr, e);
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "Rsa encrypt error:" + dataStr);
        }
        return ssoToken;
    }

}
