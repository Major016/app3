package cn.caijiajia.aresplus.application.service.credit;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.SignUtil;
import cn.caijiajia.aresplus.domain.bo.creditCore.QcloudPcGetFceCmpResult;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecord;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.ComparisonType;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CreditService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CreditService {
    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private Configs configs;

    /**
     * 姓名、身份证二要素合法性
     *
     * @param userId   用户Id
     * @param realName 姓名
     * @param idCard   身份证
     * @return boolean true 是 false 否
     */
    public boolean isNameIdCardValid(Long userId, String realName, String idCard) {
        try {
            // 参数
            Map<String, Object> param = new HashMap<>();
            param.put("name", realName);
            param.put("idNo", idCard);
            param.put("reqChannel", "DAI_HOU");
            String uid = userId.toString();
            String creditName = "JIFA_IDENTITY_VERIFY_DH";
            // 请求
            CreditDataCollectResp creditDataCollectResp = this.dataCollect(creditName, uid, param);
            if (creditDataCollectResp == null) {
                log.error("creditDataCollectResp null,userId:{},realName:{}", userId, realName);
                return false;
            }
            // 是否成功
            if (!CreditCollectStatusEnum.SUCCESS.equals(creditDataCollectResp.getCollectStatus())) {
                log.error("creditDataCollectResp fail,userId:{},realName:{}", userId, realName);
                return false;
            }
            Map<String, Object> data = creditDataCollectResp.getData();
            if (data == null || data.isEmpty()) {
                log.error("creditDataCollectResp data null,userId:{},realName:{}", userId, realName);
                return false;
            }
            JSONArray jsonArray = JSONArray.parseArray(data.get("JifaIdentityVerify_dh").toString());
            if (jsonArray.isEmpty()) {
                log.error("creditDataCollectResp JifaIdentityVerify_dh null,userId:{},realName:{}", userId, realName);
                return false;
            }
            // 1 身份证号和姓名一致；2 身份证号和姓名不一致
            String checkResult = jsonArray.getJSONObject(0).getString("checkresult");
            return CommonFlag.YES.getCode().equals(checkResult);
        } catch (Exception e) {
            log.error("get credit error,userId:{},realName:{}", userId, realName, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
    }

    /**
     * 获取人脸识别Url-无源
     *
     * @param plcFaceRecognizeRecord 人脸记录
     * @param sourcePhotoStr         源图片Base64
     * @param callBackUrl            回调Url
     * @return String
     */
    public String getFaceRecognizeUrlNoSourceFromCredit(PlcFaceRecognizeRecord plcFaceRecognizeRecord,
                                                        String sourcePhotoStr,
                                                        String callBackUrl) {
        String orderNo = plcFaceRecognizeRecord.getRequestSerial();
        Long userId = plcFaceRecognizeRecord.getUserId();
        try {
            // 参数
            Map<String, Object> param = new HashMap<>();
            param.put("orderNo", orderNo);
            param.put("userId", userId);
            param.put("comparisonType", "0");
            param.put("sourcePhotoStr", sourcePhotoStr);
            String uid = userId.toString();
            String creditName = "QCLOUD_PC_GET_H5_FACEID";
            // 请求
            CreditDataCollectResp creditDataCollectResp = this.dataCollect(creditName, uid, param);
            // 组装响应
            return this.assembleFaceRecognizeUrl(creditDataCollectResp, callBackUrl, userId, orderNo);
        } catch (Exception e) {
            log.error("get credit has source error,userId:{},orderNo:{}", userId, orderNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
    }

    /**
     * 获取人脸识别Url-有源
     *
     * @param plcFaceRecognizeRecord 人脸记录
     * @param idCard                 身份证
     * @param callBackUrl            回调Url
     * @return String
     */
    public String getFaceRecognizeUrlHasSourceFromCredit(PlcFaceRecognizeRecord plcFaceRecognizeRecord,
                                                         String idCard,
                                                         String callBackUrl) {
        String orderNo = plcFaceRecognizeRecord.getRequestSerial();
        Long userId = plcFaceRecognizeRecord.getUserId();
        String realName = plcFaceRecognizeRecord.getRealName();
        try {
            // 参数
            Map<String, Object> param = new HashMap<>();
            param.put("orderNo", orderNo);
            param.put("userId", userId);
            param.put("comparisonType", "1");
            param.put("name", realName);
            param.put("idcard", idCard);
            String uid = userId.toString();
            String creditName = "QCLOUD_PC_GET_H5_FACEID";
            // 请求
            CreditDataCollectResp creditDataCollectResp = this.dataCollect(creditName, uid, param);
            // 组装响应
            return this.assembleFaceRecognizeUrl(creditDataCollectResp, callBackUrl, userId, orderNo);
        } catch (Exception e) {
            log.error("get credit has source error,userId:{},orderNo:{}", userId, orderNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
    }

    /**
     * 获取人脸识别结果
     *
     * @param orderNo        订单号
     * @param uid            uid
     * @param comparisonType 比对类型
     * @return QcloudPcGetFceCmpResult
     */
    public QcloudPcGetFceCmpResult getFaceRecognizeResultFromCredit(String orderNo, String uid, String comparisonType) {
        String creditName;
        String dataName;
        // 是否有源
        if (ComparisonType.HAS_SOURCE.getCode().equals(comparisonType)) {
            creditName = "QCLOUD_PC_GET_FCE_CMP_RESULT_YOUYUAN";
            dataName = "QcloudPcGetFceCmpResultYouyuan";
        } else {
            creditName = "QCLOUD_PC_GET_FCE_CMP_RESULT_WUYUAN";
            dataName = "QcloudPcGetFceCmpResultWuyuan";
        }
        try {
            // 参数
            Map<String, Object> param = new HashMap<>();
            param.put("orderNo", orderNo);
            // 请求
            CreditDataCollectResp creditDataCollectResp = this.dataCollect(creditName, uid, param);
            // 解析
            if (creditDataCollectResp == null) {
                log.error("creditDataCollectResp null,orderNo:{}", orderNo);
                return null;
            }
            // 是否成功
            if (!CreditCollectStatusEnum.SUCCESS.equals(creditDataCollectResp.getCollectStatus())) {
                log.info("creditDataCollectResp fail,orderNo:{}", orderNo);
                QcloudPcGetFceCmpResult qcloudPcGetFceCmpResult = new QcloudPcGetFceCmpResult();
                qcloudPcGetFceCmpResult.setCode(creditDataCollectResp.getErrorCode());
                qcloudPcGetFceCmpResult.setMsg(creditDataCollectResp.getErrorMsg());
                return qcloudPcGetFceCmpResult;
            }
            Map<String, Object> data = creditDataCollectResp.getData();
            if (data == null || data.isEmpty()) {
                log.error("creditDataCollectResp data null,orderNo:{}", orderNo);
                return null;
            }
            JSONArray jsonArray = JSONArray.parseArray(data.get(dataName).toString());
            if (jsonArray.isEmpty()) {
                log.error("creditDataCollectResp dataName null,orderNo:{}", orderNo);
                return null;
            }
            JSONObject jsonObject = jsonArray.getJSONObject(0);
            return JSONObject.parseObject(jsonObject.toJSONString(), QcloudPcGetFceCmpResult.class);
        } catch (Exception e) {
            log.warn("get credit has source error,orderNo:{}", orderNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
    }

    /**
     * 组装人脸识别Url
     *
     * @param creditDataCollectResp 获取人脸发起信息返回结果
     * @param callBackUrl           回调Url
     * @param userId                用户Id
     * @param orderNo               订单号
     * @return String
     * @throws UnsupportedEncodingException e
     */
    private String assembleFaceRecognizeUrl(CreditDataCollectResp creditDataCollectResp,
                                            String callBackUrl,
                                            Long userId,
                                            String orderNo) throws UnsupportedEncodingException {
        if (creditDataCollectResp == null) {
            log.error("creditDataCollectResp null,userId:{},orderNo:{}", userId, orderNo);
            return null;
        }
        // 是否成功
        if (!CreditCollectStatusEnum.SUCCESS.equals(creditDataCollectResp.getCollectStatus())) {
            log.error("creditDataCollectResp fail,userId:{},orderNo:{}", userId, orderNo);
            return null;
        }
        Map<String, Object> data = creditDataCollectResp.getData();
        if (data == null || data.isEmpty()) {
            log.error("creditDataCollectResp data null,userId:{},orderNo:{}", userId, orderNo);
            return null;
        }
        JSONArray jsonArray = JSONArray.parseArray(data.get("QcloudPcGetH5Faceid").toString());
        if (jsonArray.isEmpty()) {
            log.error("QcloudPcGetH5Faceid null,userId:{},orderNo:{}", userId, orderNo);
            return null;
        }
        // qcloudPcGetH5Faceid
        JSONObject qcloudPcGetH5Faceid = jsonArray.getJSONObject(0);
        // h5faceId
        String h5faceId = qcloudPcGetH5Faceid.getString("h5faceId");
        // optimalDomain
        String optimalDomain = qcloudPcGetH5Faceid.getString("optimalDomain");
        // 是否使用默认域名
        optimalDomain = StringUtils.isBlank(optimalDomain) ? "kyc1.qcloud.com" : optimalDomain;
        // ticket
        String ticket = qcloudPcGetH5Faceid.getString("nonce_tickets");
        // appId
        String appId = qcloudPcGetH5Faceid.getString("appId");
        // version
        String version = qcloudPcGetH5Faceid.getString("version");
        // 32位随机串（字母+数字组成的随机数）
        String nonce = RandomStringUtils.randomAlphanumeric(32);
        // 参数
        List<String> paramList = new ArrayList<>();
        paramList.add(appId);
        paramList.add(userId.toString());
        paramList.add(nonce);
        paramList.add(version);
        paramList.add(h5faceId);
        paramList.add(orderNo);
        // 签名
        String sign = SignUtil.sign(paramList, ticket);
        // 拼装Url
        return "https://" + optimalDomain + "/api/pc/login?appId=" + appId +
                "&version=" + version +
                "&nonce=" + nonce +
                "&orderNo=" + orderNo +
                "&h5faceId=" + h5faceId +
                "&url=" + URLEncoder.encode(callBackUrl, "UTF-8") +
                "&userId=" + userId +
                "&sign=" + sign;
    }

    /**
     * 请求资信
     *
     * @param creditName 资信产品
     * @param uid        uid
     * @param param      参数
     * @return CreditDataCollectResp
     */
    private CreditDataCollectResp dataCollect(String creditName, String uid, Map<String, Object> param) {
        // 组装请求
        CreditDataCollectReq<Map<String, Object>> creditDataCollectReq = new CreditDataCollectReq<>();
        creditDataCollectReq.setUid(uid);
        creditDataCollectReq.setCacheDay(0);
        creditDataCollectReq.setCreditName(creditName);
        creditDataCollectReq.setParam(param);
        creditDataCollectReq.setTokenId(configs.getCreditToken());
        // 请求
        return creditcoreFeignClient.dataCollect(creditDataCollectReq);
    }

}