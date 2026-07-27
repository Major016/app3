package cn.caijiajia.aresplus.application.service.login;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserFaceRepository;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiKey;
import cn.caijiajia.aresplus.application.service.credit.CreditService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.config.FaceRecognizeConfig;
import cn.caijiajia.aresplus.domain.bo.creditCore.QcloudPcGetFceCmpResult;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.face.FaceRecognizeCode;
import cn.caijiajia.aresplus.dto.enums.oss.OssPath;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeCheckReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeUrlGetReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.face.FaceAgreementGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeCheckResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeResultResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeUrlGetResp;
import cn.caijiajia.aresplus.dto.vo.contract.FaceAgreementVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcFaceRecognizeAgreementRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcFaceRecognizeRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserFacePhotoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.common.SystemParamKey;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.collectionbase.util.ValidUtil;
import cn.caijiajia.contract.common.req.ContractStaticReq;
import cn.caijiajia.contract.common.req.create.ExternalUserContractCreatedReq;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.common.resp.ContractStaticResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.resp.SceneTemplateMappingResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;


/**
 * 人脸
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FaceRecognizeService {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcUserFacePhotoMapper plcUserFacePhotoMapper;
    @Resource
    private PlcFaceRecognizeRecordMapper plcFaceRecognizeRecordMapper;
    @Resource
    private PlcFaceRecognizeAgreementRecordMapper plcFaceRecognizeAgreementRecordMapper;
    @Resource
    private UserFaceRepository userFaceRepository;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private CreditService creditService;
    @Resource
    private EncryptService encryptService;
    @Resource
    private OssService ossService;
    @Resource
    private ContractFeignClient contractFeignClient;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheck(FaceRecognizeCheckReq req) {
        String userName = req.getUserName();
        PlcUser plcUser = plcUserMapper.findByUserName(userName);
        if (plcUser == null) {
            return CommonResultUtil.fail(ErrorResponseConstant.COMMON_CODE, "用户名错误或不支持人脸登录！");
        }
        return this.faceRecognizeCheck(plcUser);
    }

    /**
     * 人脸识别预校验
     *
     * @param plcUser 用户
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheck(PlcUser plcUser) {
        // 姓名
        String realName = StringConvertUtils.filterNotChinese(plcUser.getRealName());
        if (StringUtils.isBlank(realName)) {
            return CommonResultUtil.fail(ErrorResponseConstant.REAL_NAME_ERROR_CODE, ErrorResponseConstant.REAL_NAME_ERROR_MSG);
        }
        Long userId = plcUser.getId();
        // 是否签署过协议
        boolean isContractSign = this.isContractSign(userId);
        // 是否存在有效期内的人脸照片
        boolean hasEffectiveFacePhoto = this.hasEffectiveFacePhoto(userId);
        // 仅保留中文
        FaceRecognizeCheckResp resp = new FaceRecognizeCheckResp();
        resp.setRealName(realName);
        resp.setContractSign(isContractSign ? CommonFlag.YES.name() : CommonFlag.NO.name());
        resp.setHasEffectiveFacePhoto(hasEffectiveFacePhoto ? CommonFlag.YES.name() : CommonFlag.NO.name());
        return CommonResultUtil.success(resp);
    }

    /**
     * 查询人脸授权协议
     *
     * @return FaceAgreementGetResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_FACE_RECOGNIZE_AGREEMENT)
    public FaceAgreementGetResp getFaceRecognizeAgreement() {
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        // 目录
        ShowStaticCatalogReq showStaticCatalogReq = new ShowStaticCatalogReq();
        showStaticCatalogReq.setSceneType(faceRecognizeConfig.getSceneType());
        showStaticCatalogReq.setScenePeriod(faceRecognizeConfig.getScenePeriod());
        StaticContractCatalogV2Resp staticContractCatalogV2Resp = contractFeignClient.showStaticCatalogsV4(showStaticCatalogReq);
        if (staticContractCatalogV2Resp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
        }
        List<SceneTemplateMappingResp.Template> templates = staticContractCatalogV2Resp.getTemplates();
        // 获取模板的名称，限定此场景只允许出现一个模板
        String templateName = StringUtils.EMPTY;
        if (CollectionUtils.isNotEmpty(templates)) {
            SceneTemplateMappingResp.Template template = templates.get(0);
            templateName = template.getTemplateName();
        }
        // 获取协议
        ContractStaticReq contractStaticReq = new ContractStaticReq();
        contractStaticReq.setTemplateCode(faceRecognizeConfig.getFaceAgreementCode());
        ContractStaticResp contractStaticResp = contractFeignClient.getStaticContractContent(contractStaticReq);
        if (contractStaticResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
        }
        String context = contractStaticResp.getContext();
        if (StringUtils.isBlank(context)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
        }
        // 协议内容
        FaceAgreementVO faceAgreementVO = new FaceAgreementVO();
        faceAgreementVO.setName(templateName);
        faceAgreementVO.setContent(context);
        // 返回
        FaceAgreementGetResp faceAgreementGetResp = new FaceAgreementGetResp();
        faceAgreementGetResp.setFaceAgreement(faceAgreementVO);
        return faceAgreementGetResp;
    }

    /**
     * 获取人脸识别发起Url
     *
     * @param req req
     * @return FaceRecognizeUrlGetResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_FACE_RECOGNIZE_URL)
    public FaceRecognizeUrlGetResp getFaceRecognizeUrl(FaceRecognizeUrlGetReq req) {
        // 是否用户存在
        String userName = req.getUserName();
        PlcUser plcUser = plcUserMapper.findByUserName(userName);
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名错误或不支持人脸登录！");
        }
        Long userId = plcUser.getId();
        // 姓名处理
        String realName = StringConvertUtils.filterNotChinese(plcUser.getRealName());
        if (StringUtils.isBlank(realName)) {
            throw new CjjClientException(ErrorResponseConstant.REAL_NAME_ERROR_CODE, ErrorResponseConstant.REAL_NAME_ERROR_MSG);
        }
        // 身份证: 仅需要签署协议 或 有源认证下存在
        String idCard = req.getIdCard();
        // 是否身份证合法
        boolean isIdCardValid = false;
        // 是否签署过协议
        boolean isContractSign = this.isContractSign(userId);
        if (!isContractSign) {
            // 未签署过协议
            // 是否同意签署人脸协议
            String agreeSign = req.getAgreeSign();
            if (!CommonFlag.YES.name().equals(agreeSign)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请勾选我已同意人脸授权协议！");
            }
            // 姓名、身份证合法性验证
            isIdCardValid = this.validIdCard(userId, realName, idCard);
            // 重新签署协议
            boolean signResult = this.signFaceAgreement(userId, userName, realName, idCard);
            if (!signResult) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "签署异常，请联系运营！");
            }
        }
        // 组装人脸识别记录
        PlcFaceRecognizeRecord plcFaceRecognizeRecord = this.assemblePlcFaceRecognizeRecord(plcUser, req, realName);
        // 获取人脸识别发起Url
        String callBackUrl = req.getCallbackUrl();
        String url = this.getFaceRecognizeUrl(plcFaceRecognizeRecord, callBackUrl, idCard, isIdCardValid);
        // 是否成功获取人脸识别发起Url
        if (StringUtils.isBlank(url)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸识别发起失败，请稍后重试！");
        }
        // 保存数据
        plcFaceRecognizeRecordMapper.insertSelective(plcFaceRecognizeRecord);
        // 组装返回
        FaceRecognizeUrlGetResp resp = new FaceRecognizeUrlGetResp();
        resp.setUrl(url);
        return resp;
    }

    /**
     * 获取人脸识别结果
     *
     * @param req req
     * @return FaceRecognizeResultResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_FACE_RECOGNIZE_RESULT)
    public FaceRecognizeResultResp getFaceRecognizeResult(FaceRecognizeResultReq req) {
        String orderNo = req.getOrderNo();
        // 查询记录
        PlcFaceRecognizeRecord plcFaceRecognizeRecord = plcFaceRecognizeRecordMapper.selectByRequestSerial(orderNo);
        if (plcFaceRecognizeRecord == null) {
            log.error("cannot getFaceRecognizeRecord,orderNo:{}", orderNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
        String result = plcFaceRecognizeRecord.getResult();
        // 是否已经获取到结果
        if (!this.isExistResult(result)) {
            // 查询实时结果
            result = this.getFaceRecognizeResult(plcFaceRecognizeRecord);
        }
        // 组装返回
        FaceRecognizeResultResp resp = new FaceRecognizeResultResp();
        resp.setResult(result);
        resp.setId(plcFaceRecognizeRecord.getId());
        resp.setUserId(plcFaceRecognizeRecord.getUserId());
        resp.setUserName(plcFaceRecognizeRecord.getUserName());
        return resp;
    }

    /**
     * 获取人脸识别结果
     *
     * @param plcFaceRecognizeRecord 人脸识别记录
     * @return String 结果
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_FACE_RECOGNIZE_RESULT)
    public String getFaceRecognizeResult(PlcFaceRecognizeRecord plcFaceRecognizeRecord) {
        Long id = plcFaceRecognizeRecord.getId();
        String requestSerial = plcFaceRecognizeRecord.getRequestSerial();
        Long userId = plcFaceRecognizeRecord.getUserId();
        String comparisonType = plcFaceRecognizeRecord.getComparisonType();
        // 获取人脸识别结果
        QcloudPcGetFceCmpResult qcloudPcGetFceCmpResult = this.getQcloudPcGetFceCmpResult(userId, requestSerial, comparisonType);
        // 是否查询到结果
        if (qcloudPcGetFceCmpResult == null) {
            log.error("cannot qcloudPcGetFceCmpResult,requestSerial:{}", requestSerial);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸结果获取失败，请稍后重试！");
        }
        String code = qcloudPcGetFceCmpResult.getCode();
        String photo = qcloudPcGetFceCmpResult.getPhoto();
        // 是否认证成功
        boolean isRecognizeSuc = FaceRecognizeCode.SUC.getCode().equals(code);
        // 用户人脸照片
        PlcUserFacePhoto savePlcUserFacePhoto = null;
        // 人脸识别记录
        PlcFaceRecognizeRecord updatePlcFaceRecognizeRecord = new PlcFaceRecognizeRecord();
        // 是否需要保存照片
        if (StringUtils.isNotBlank(photo)) {
            // 上传照片
            String photoFileOssPath = this.uploadUserPhotoFile(userId, photo);
            // 有源且成功，需要存为原始照片
            boolean isNeedSavePhoto = ComparisonType.HAS_SOURCE.getCode().equals(comparisonType) && isRecognizeSuc;
            if (isNeedSavePhoto) {
                // 保存有效人脸照片
                savePlcUserFacePhoto = new PlcUserFacePhoto();
                savePlcUserFacePhoto.setUserId(userId);
                savePlcUserFacePhoto.setPhotoPath(photoFileOssPath);
                savePlcUserFacePhoto.setRecognizeTime(new Date());
            }
            updatePlcFaceRecognizeRecord.setReturnPhotoPath(photoFileOssPath);
        }
        // 更新
        updatePlcFaceRecognizeRecord.setId(id);
        updatePlcFaceRecognizeRecord.setStatus(isRecognizeSuc ? CommonTaskStatus.SUCCESS.getCode() : CommonTaskStatus.FAIL.getCode());
        updatePlcFaceRecognizeRecord.setResult(isRecognizeSuc ? CommonTaskResult.SUCCESS.getCode() : CommonTaskResult.FAIL.getCode());
        updatePlcFaceRecognizeRecord.setCode(code);
        String msg = qcloudPcGetFceCmpResult.getMsg();
        updatePlcFaceRecognizeRecord.setMsg(msg);
        String liveRate = qcloudPcGetFceCmpResult.getLiveRate();
        String similarity = qcloudPcGetFceCmpResult.getSimilarity();
        updatePlcFaceRecognizeRecord.setLiveRate(liveRate);
        updatePlcFaceRecognizeRecord.setSimilarity(similarity);
        // 加锁
        String key = RedisLockKey.USER_FACE_PHOTO_SAVE.getCode() + userId;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 查询最新记录结果
            String dbResult = plcFaceRecognizeRecordMapper.selectResultByRequestSerial(requestSerial);
            // 是否已经获取到结果
            if (this.isExistResult(dbResult)) {
                // 返回最新数据
                return dbResult;
            }
            // 落数据
            userFaceRepository.saveFaceRecognize(updatePlcFaceRecognizeRecord, savePlcUserFacePhoto);
            return updatePlcFaceRecognizeRecord.getResult();
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 获取人脸识别发起Url
     *
     * @param plcFaceRecognizeRecord 人脸识别记录
     * @param callBackUrl            回调Url
     * @param idCard                 身份证
     * @param isIdCardValid          是否身份证验证过合法性
     * @return String
     */
    private String getFaceRecognizeUrl(PlcFaceRecognizeRecord plcFaceRecognizeRecord,
                                       String callBackUrl,
                                       String idCard,
                                       boolean isIdCardValid) {
        Long userId = plcFaceRecognizeRecord.getUserId();
        String realName = plcFaceRecognizeRecord.getRealName();
        String comparisonType = plcFaceRecognizeRecord.getComparisonType();
        // 是否无源
        if (ComparisonType.NO_SOURCE.getCode().equals(comparisonType)) {
            // 无源
            String comparisonPhotoPath = plcFaceRecognizeRecord.getComparisonPhotoPath();
            // 下载文件
            String comparisonPhotoBase64 = this.downloadFile(comparisonPhotoPath);
            // 发起人脸
            return creditService.getFaceRecognizeUrlNoSourceFromCredit(plcFaceRecognizeRecord, comparisonPhotoBase64, callBackUrl);
        }
        // 有源
        // 是否验证过姓名、身份证合法性
        if (!isIdCardValid) {
            // 姓名、身份证合法性验证
            this.validIdCard(userId, realName, idCard);
        }
        // 发起人脸
        return creditService.getFaceRecognizeUrlHasSourceFromCredit(plcFaceRecognizeRecord, idCard, callBackUrl);
    }

    /**
     * 签署人脸授权协议
     *
     * @param userId   用户Id
     * @param userName 用户名
     * @param realName 姓名
     * @param idCard   身份证
     * @return boolean
     */
    private boolean signFaceAgreement(Long userId, String userName, String realName, String idCard) {
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        String requestSerial = IdGenerator.randomUUIDWithOutPlaten();
        // 落表
        PlcFaceRecognizeAgreementRecord plcFaceRecognizeAgreementRecord = new PlcFaceRecognizeAgreementRecord();
        plcFaceRecognizeAgreementRecord.setRequestSerial(requestSerial);
        plcFaceRecognizeAgreementRecord.setUserId(userId);
        plcFaceRecognizeAgreementRecord.setUserName(userName);
        plcFaceRecognizeAgreementRecord.setAgreementCode(faceRecognizeConfig.getFaceAgreementCode());
        try {
            // 参数
            Map<String, Object> paramMap = this.assembleFaceAgreementParamMap(realName, idCard);
            // 目录
            String userIdStr = String.valueOf(userId);
            ExternalUserContractCreatedReq externalUserContractCreatedReq = new ExternalUserContractCreatedReq();
            externalUserContractCreatedReq.setReqSerial(requestSerial);
            externalUserContractCreatedReq.setBizSerial(requestSerial);
            externalUserContractCreatedReq.setSceneType(faceRecognizeConfig.getSceneType());
            externalUserContractCreatedReq.setScenePeriod(faceRecognizeConfig.getScenePeriod());
            externalUserContractCreatedReq.setUid(userIdStr);
            externalUserContractCreatedReq.setSignDate(new Date());
            externalUserContractCreatedReq.setParams(paramMap);
            contractFeignClient.externalUserContractCreated(externalUserContractCreatedReq);
            log.info("sign face agreement submit suc,userId:{}", userId);
            plcFaceRecognizeAgreementRecord.setStatus(CommonTaskStatus.RUNNING.getCode());
            return plcFaceRecognizeAgreementRecordMapper.insertSelective(plcFaceRecognizeAgreementRecord) > 0;
        } catch (Exception e) {
            log.error("sign face agreement error,userId:{}", userId, e);
            // 尝试解析错误信息
            String message = ExceptionUtil.getMessageFromException(e);
            plcFaceRecognizeAgreementRecord.setStatus(CommonTaskStatus.FAIL.getCode());
            if (StringUtils.isNotBlank(message)) {
                plcFaceRecognizeAgreementRecord.setFailReason(message.length() > Constants.MAX_LENGTH_500 ? message.substring(0, Constants.MAX_LENGTH_500) : message);
            }
            plcFaceRecognizeAgreementRecordMapper.insertSelective(plcFaceRecognizeAgreementRecord);
            return false;
        }
    }

    /**
     * 是否是人脸协议签署结果
     *
     * @param contractCreatedRespV2 contractCreatedRespV2
     * @return boolean true 是 false 否
     */
    public boolean isFaceAgreement(ContractCreatedRespV2 contractCreatedRespV2) {
        // 配置
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        String sceneType = faceRecognizeConfig.getSceneType();
        String scenePeriod = faceRecognizeConfig.getScenePeriod();
        // 是否是人脸协议
        return sceneType.equals(contractCreatedRespV2.getSceneType())
                && CollectionUtils.isNotEmpty(contractCreatedRespV2.getScenePeriods())
                && contractCreatedRespV2.getScenePeriods().contains(scenePeriod);
    }

    /**
     * 协议签署结果
     *
     * @param contractCreatedRespV2 contractCreatedRespV2
     */
    public void tryDealDataAfterSign(ContractCreatedRespV2 contractCreatedRespV2) {
        Boolean block = contractCreatedRespV2.getBlock();
        // 是否阻塞：true 阻塞，即还未签署成功 false 不阻塞，即签署成功或协议默认成功，无需阻塞用户
        if (block == null || block) {
            log.info("contract not sign,resp:{}", JsonUtil.writeValueAsString(contractCreatedRespV2));
            return;
        }
        List<ContractCreatedRespV2.SnapshotResp> snapshotRespList = contractCreatedRespV2.getSnapshotRespList();
        if (CollectionUtils.isEmpty(snapshotRespList)) {
            log.info("contract snapshotRespList is null,resp:{}", JsonUtil.writeValueAsString(contractCreatedRespV2));
            return;
        }
        String reqSerial = contractCreatedRespV2.getReqSerial();
        // 限定此场景只允许出现一个模板
        ContractCreatedRespV2.SnapshotResp snapshotResp = snapshotRespList.get(0);
        // 签署时间
        Date signDate = snapshotResp.getSignDate();
        // 更新数据
        PlcFaceRecognizeAgreementRecord updatePlcFaceRecognizeAgreementRecord = new PlcFaceRecognizeAgreementRecord();
        updatePlcFaceRecognizeAgreementRecord.setStatus(CommonTaskStatus.SUCCESS.getCode());
        updatePlcFaceRecognizeAgreementRecord.setSignTime(signDate == null ? new Date() : signDate);
        // 更新条件
        PlcFaceRecognizeAgreementRecordExample example = new PlcFaceRecognizeAgreementRecordExample();
        example.createCriteria()
                .andRequestSerialEqualTo(reqSerial)
                .andStatusNotEqualTo(CommonTaskStatus.SUCCESS.getCode());
        int row = plcFaceRecognizeAgreementRecordMapper.updateByExampleSelective(updatePlcFaceRecognizeAgreementRecord, example);
        log.info("update face agreement suc,requestSerial:{},row:{}", reqSerial, row);
    }

    /**
     * 获取人脸识别结果
     *
     * @param userId         用户Id
     * @param orderNo        订单号
     * @param comparisonType 比对类型
     * @return QcloudPcGetFceCmpResult
     */
    private QcloudPcGetFceCmpResult getQcloudPcGetFceCmpResult(Long userId, String orderNo, String comparisonType) {
        // 人脸配置
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        // 重试最大次数
        Integer retryTimes = faceRecognizeConfig.getResultRetryTime();
        // 建立重试机制
        Retryer<QcloudPcGetFceCmpResult> retryer = RetryerBuilder.<QcloudPcGetFceCmpResult>newBuilder()
                // 代码异常重试
                .retryIfException()
                // 结果异常重试
                .retryIfResult(Objects::isNull)
                // 停止策略
                .withStopStrategy(StopStrategies.stopAfterAttempt(retryTimes))
                .build();
        // 查询资信
        QcloudPcGetFceCmpResult qcloudPcGetFceCmpResult;
        try {
            // 获取结果
            String uid = userId.toString();
            qcloudPcGetFceCmpResult = retryer.call(() -> creditService.getFaceRecognizeResultFromCredit(orderNo, uid, comparisonType));
        } catch (Exception e) {
            // 异常
            log.error("qcloudPcGetFceCmpResult error,orderNo:{}", orderNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
        return qcloudPcGetFceCmpResult;
    }

    /**
     * 是否存在有效期内的人脸照片
     *
     * @param userId 用户Id
     * @return boolean true 是 false 否
     */
    private boolean hasEffectiveFacePhoto(Long userId) {
        // 有效期起期
        Date startDate = this.getFaceRecognizeEffectiveDate();
        // 查询有效期内的人脸照片
        PlcUserFacePhotoExample example = new PlcUserFacePhotoExample();
        example.createCriteria()
                .andUserIdEqualTo(userId)
                // 有效期内
                .andRecognizeTimeGreaterThanOrEqualTo(startDate);
        int count = plcUserFacePhotoMapper.countByExample(example);
        return count > 0;
    }

    /**
     * 是否协议签署过
     *
     * @param userId 用户Id
     * @return boolean true 是 false 否
     */
    private boolean isContractSign(Long userId) {
        // 登录配置
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        // 查询签署记录
        PlcFaceRecognizeAgreementRecordExample example = new PlcFaceRecognizeAgreementRecordExample();
        example.createCriteria()
                .andUserIdEqualTo(userId)
                // 人脸协议
                .andAgreementCodeEqualTo(faceRecognizeConfig.getFaceAgreementCode())
                // 成功
                .andStatusEqualTo(CommonTaskStatus.SUCCESS.getCode());
        int count = plcFaceRecognizeAgreementRecordMapper.countByExample(example);
        return count > 0;
    }

    /**
     * 姓名、身份证合法性验证
     *
     * @param userId   用户Id
     * @param realName 姓名
     * @param idCard   身份证
     * @return boolean
     */
    private boolean validIdCard(Long userId, String realName, String idCard) {
        // 身份证合法性验证
        if (StringUtils.isBlank(idCard)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "身份证必填！");
        }
        if (!ValidUtil.validIdCard(idCard)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "身份证格式不正确！");
        }
        // 姓名、身份证二要素合法性
        boolean isNameIdCardValid = creditService.isNameIdCardValid(userId, realName, idCard);
        if (!isNameIdCardValid) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "身份信息不符！");
        }
        return true;
    }

    /**
     * 是否结果存在
     *
     * @param result 结果
     * @return boolean true 是 false 否
     */
    private boolean isExistResult(String result) {
        return CommonTaskResult.SUCCESS.getCode().equals(result) || CommonTaskResult.FAIL.getCode().equals(result);
    }

    /**
     * 获取有效期内的人脸照片
     *
     * @param userId 用户Id
     * @return PlcUserFacePhoto
     */
    private PlcUserFacePhoto getEffectiveFacePhoto(Long userId) {
        // 有效期起期
        Date startDate = this.getFaceRecognizeEffectiveDate();
        // 查询有效期内的人脸照片
        return plcUserFacePhotoMapper.selectByUserIdAndStartDate(userId, startDate);
    }

    /**
     * 获取人脸有源比对有效期起期
     *
     * @return Date
     */
    private Date getFaceRecognizeEffectiveDate() {
        // 获取人脸有源比对有效期天数
        int faceRecognizeEffectiveDay = this.getFaceRecognizeEffectiveDay();
        // 计算有效期
        Date now = DateUtils.getTimeAtStartOfDay(new Date());
        return DateUtils.subtractDays(now, faceRecognizeEffectiveDay - 1);
    }

    /**
     * 获取人脸有源比对有效期天数
     *
     * @return int 重试次数
     */
    private int getFaceRecognizeEffectiveDay() {
        // 人脸有源比对有效期
        String paramValue = systemParamRepository.findParamValueByParamCode(SystemParamKey.FACE_RECOGNIZE_EFFECTIVE_DAY);
        int defaultDay = 9999;
        return StringUtils.isBlank(paramValue) ? defaultDay : Integer.parseInt(paramValue);
    }

    /**
     * 组装人脸比对记录
     *
     * @param plcUser  用户
     * @param req      请求
     * @param realName 姓名
     * @return PlcFaceRecognizeRecord
     */
    private PlcFaceRecognizeRecord assemblePlcFaceRecognizeRecord(PlcUser plcUser,
                                                                  FaceRecognizeUrlGetReq req,
                                                                  String realName) {
        Long userId = plcUser.getId();
        String userName = plcUser.getUserName();
        String idCard = req.getIdCard();
        String comparisonType;
        String comparisonPhotoPath = null;
        // 获取有效期内的人脸照片
        PlcUserFacePhoto plcUserFacePhoto = this.getEffectiveFacePhoto(userId);
        if (plcUserFacePhoto == null) {
            comparisonType = ComparisonType.HAS_SOURCE.getCode();
        } else {
            comparisonPhotoPath = plcUserFacePhoto.getPhotoPath();
            comparisonType = ComparisonType.NO_SOURCE.getCode();
        }
        // 组装
        PlcFaceRecognizeRecord plcFaceRecognizeRecord = new PlcFaceRecognizeRecord();
        plcFaceRecognizeRecord.setRequestSerial(IdGenerator.randomUUIDWithOutPlaten());
        plcFaceRecognizeRecord.setBusinessSerial(userId.toString());
        plcFaceRecognizeRecord.setUserId(userId);
        plcFaceRecognizeRecord.setUserName(userName);
        plcFaceRecognizeRecord.setRealName(realName);
        if (StringUtils.isNotBlank(idCard)) {
            plcFaceRecognizeRecord.setIdCardAes(encryptService.encrypt(idCard));
        }
        plcFaceRecognizeRecord.setComparisonPhotoPath(comparisonPhotoPath);
        plcFaceRecognizeRecord.setComparisonType(comparisonType);
        plcFaceRecognizeRecord.setScene(req.getScene());
        plcFaceRecognizeRecord.setSystem(req.getSystem());
        plcFaceRecognizeRecord.setSuppliers(FaceSuppliers.TENCENT_CLOUD.getCode());
        plcFaceRecognizeRecord.setStatus(CommonTaskStatus.RUNNING.getCode());
        return plcFaceRecognizeRecord;
    }
    /**
     * 上传照片
     *
     * @param userId      用户Id
     * @param photoBase64 照片base64
     * @return String
     */
    private String uploadUserPhotoFile(Long userId, String photoBase64) {
        // 照片名字:userId-uuid
        String photoFileName = userId + Constants.CONNECT + RandomStringUtils.randomAlphabetic(32);
        // 照片地址
        String photoFileOssPath = OssPath.FACE_PHOTO_PATH.getPath() + DateUtils.convert2Str(new Date(), DateUtils.YMD) + Constants.SEPARATOR + photoFileName;
        // 上传
        boolean result = ossService.uploadFile(bucketName, photoFileOssPath, convertBase64ToInputStream(photoBase64), "image/jpeg");
        if (!result) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系运营！");
        }
        return photoFileOssPath;
    }

    /**
     * 下载
     *
     * @param filePath 照片地址
     * @return String
     */
    private String downloadFile(String filePath) {
        try (InputStream inputStream = ossService.downloadFile(bucketName, filePath)) {
            // 读取文件
            byte[] bytes = IOUtils.toByteArray(inputStream);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            log.error("download file Error,filePath:{}", filePath, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取人脸照片失败，请稍后重试！");
        }
    }

    /**
     * base64转字节流
     *
     * @param base64String base64String
     * @return InputStream
     */
    private static InputStream convertBase64ToInputStream(String base64String) {
        byte[] decodedBytes = Base64.getDecoder().decode(base64String);
        return new ByteArrayInputStream(decodedBytes);
    }

    /**
     * 组装人脸协议参数
     *
     * @return Map<String, Object>
     */
    private Map<String, Object> assembleFaceAgreementParamMap(String realName, String userIdNo) {
        Map<String, Object> paramMap = new HashMap<>(3);
        // 授权人姓名
        paramMap.put("userName", realName);
        // 身份证号码
        paramMap.put("userIdNo", userIdNo);
        // 授权日期
        paramMap.put("signDay", new Date());
        return paramMap;
    }

}
