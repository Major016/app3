package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.feignclient.CertificatedetectionFeignClient;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.call.McpCallRecordBo;
import cn.caijiajia.aresplus.domain.vo.call.McpCallRecordQueryVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.PhotoSourceEnum;
import cn.caijiajia.aresplus.dto.req.ai.AiViewSimilarityReq;
import cn.caijiajia.aresplus.dto.req.ai.McpQueryRequest;
import cn.caijiajia.aresplus.dto.req.ai.ViewSimilarityReq;
import cn.caijiajia.aresplus.dto.resp.FeignCommonResult;
import cn.caijiajia.aresplus.dto.resp.ai.ViewSimilarityResp;
import cn.caijiajia.aresplus.dto.vo.ai.ViewSimilarityVo;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 调用ai相关接口的服务类
 */
@Service
@Slf4j
public class AiModelService {

    @Autowired
    private PlcSimilarImagesOperateLogMapper plcSimilarImagesOperateLogMapper;

    @Autowired
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private EncryptService encryptService;
    @Resource
    private ImagedataFeignClient imagedataFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private FileService fileService;

    @Autowired
    private CertificatedetectionFeignClient certificatedetectionFeignClient;

    @Autowired
    private PlcCaseFollowupRecordMapper plcCaseFollowupRecordMapper;

    /**
     * 获取相似图片
     *
     * @param req req
     * @return List<ViewSimilarityResp> list
     */
    public List<ViewSimilarityResp> viewSimilarity(ViewSimilarityReq req) {
        List<ViewSimilarityResp> respList = new ArrayList<>();
        //加密id或者baseCode不能同时为空
        String base64Code = req.getBase64Code();
        String uploadId = req.getUploadId();
        String scene = req.getScene();
        String caseNumber = req.getCaseNumber();
        String uid = req.getUid();
        Long operateId = req.getOperateId();
        if (StringUtils.isAllEmpty(uid, caseNumber)) {
            log.warn("viewSimilarity fail,uid and caseNumber cannot be empty at the same time,req:{}", req);
            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
        }

        if (StringUtils.isEmpty(uploadId) && StringUtils.isEmpty(base64Code)) {
            log.warn("viewSimilarity fail,uid and base64Code cannot be empty at the same time,req:{}", req);
            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
        }
        //如果caseNumber不为空，uid为空，就要用caseNUmber换uid
        if(StringUtils.isEmpty(uid) && StringUtils.isNotEmpty(caseNumber)){
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (ObjectUtil.isNull(caseInfo)) {
                log.warn("viewSimilarity fail,caseNumber is not exist,req:{}", req);
                throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                        ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
            }
            uid = caseInfo.getUid();
        }
        String aiPhotoSimilarityUrl = configs.getAiPhotoSimilarityUrl();
        log.info("aiPhotoSimilarityUrl: {}", aiPhotoSimilarityUrl);
        //如果id不为空的情况，先判断场景是那种？
        if(StringUtils.isNotEmpty(uploadId)){
            //先判断场景
            if(Constants.WORK_PLACE_SIMILARITY_PHOTO.equals(scene)){
                String imageType = req.getImageType();
                if(StringUtils.isEmpty(imageType)){
                    log.warn("viewSimilarity fail,imageType cannot be empty,req:{}", req);
                    throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                            ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
                }
                //说明是工作台来的图片
                PlcSimilarImagesOperateLogExample example = new PlcSimilarImagesOperateLogExample();
                PlcSimilarImagesOperateLogExample.Criteria criteria = example.createCriteria();
                criteria.andUidEqualTo(uid).andImgIdEqualTo(uploadId).andCreatedAtGreaterThanOrEqualTo(DateUtils.currentDay());
                List<PlcSimilarImagesOperateLog> plcSimilarImagesOperateLogs = plcSimilarImagesOperateLogMapper.selectByExample(example);
                //查询当天该图片是否查询过
                if(!CollectionUtils.isEmpty(plcSimilarImagesOperateLogs)){
                    return buildSimilarityResp(plcSimilarImagesOperateLogs, respList);
                } else {
                    if(StringUtils.isNotEmpty(aiPhotoSimilarityUrl)){
                        GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
                        generalQueryImgInfo.setImgId(uploadId);
                        generalQueryImgInfo.setBizImgType(imageType);
                        generalQueryImgInfo.setQueryBase64(true);
                        List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
                        if (!CollectionUtils.isEmpty(queryImageInfoResps)) {
                            QueryImageInfoResp queryImageInfoResp = queryImageInfoResps.get(0);
                            String imgBase64 = queryImageInfoResp.getImgBase64();
                            aiPhotoSimilarity(uid, imgBase64, uploadId, scene, respList, PhotoSourceEnum.PLC_USER_SUPPLEMENT.getType(), operateId);
                        }
                    }
                }
            } else {
                //其他的就是再本地资料表中
                Long uploadIdLong = encryptService.decrypt(uploadId);
//                Long uploadIdLong = 353L;
                PlcSimilarImagesOperateLogExample example = new PlcSimilarImagesOperateLogExample();
                PlcSimilarImagesOperateLogExample.Criteria criteria = example.createCriteria();
                criteria.andUidEqualTo(uid).andImgIdEqualTo(uploadIdLong.toString()).andCreatedAtGreaterThanOrEqualTo(DateUtils.currentDay());;
                List<PlcSimilarImagesOperateLog> plcSimilarImagesOperateLogs = plcSimilarImagesOperateLogMapper.selectByExample(example);
                //查询当天该图片是否查询过
                if(!CollectionUtils.isEmpty(plcSimilarImagesOperateLogs)){
                    return buildSimilarityResp(plcSimilarImagesOperateLogs,respList);
                } else {
                    if(StringUtils.isNotEmpty(aiPhotoSimilarityUrl)){
                        PlcCollectionFileInfo plcCollectionFileInfo = plcCollectionFileInfoMapper.selectByPrimaryKey(uploadIdLong);
                        if (ObjectUtil.isNull(plcCollectionFileInfo)) {
                            log.warn("viewSimilarity fail,uploadIdLong is null,req:{}, id:{}", req, uploadIdLong);
                            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
                        }
                        //获取图片的流
                        String base64 = fileService.downloadFileForBase64(uploadIdLong, FileCategoryEnum.APPLY_PAUSE_CASE.getCode());
                        if (StringUtils.isEmpty(base64)) {
                            log.warn("viewSimilarity fail,base64 is null,req:{}, id:{}", req, uploadIdLong);
                            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
                        }
                        aiPhotoSimilarity(uid, base64, uploadIdLong.toString(), scene, respList, PhotoSourceEnum.PLC_COLLECTION_FILE_INFO.getType(), operateId);
                    }
                }
            }
        } else {
            //只有base64
            aiPhotoSimilarity(uid, req.getBase64Code(), null, scene, respList, PhotoSourceEnum.WORK_ORDER_CERTIFICATE.getType(), operateId);
        }
        return respList;
    }

    /**
     * aiPhotoSimilarity
     * @param uid           uid
     * @param imgBase64     imgBase64
     * @param uploadId      uploadId
     * @param scene         scene
     * @param respList      respList
     * @param type          type
     * @param operateId     operateId
     */
    private void aiPhotoSimilarity(String uid, String imgBase64, String uploadId, String scene, List<ViewSimilarityResp> respList, String type, Long operateId) {
        //调用ai接口
//        Map<String, String> param = new HashMap<>();
//        param.put("uids", JSONObject.toJSONString(Collections.singletonList(uid)));
//        param.put("base64_images", JSONObject.toJSONString(Collections.singletonList(imgBase64)));
//        String doPostResp = HttpUtil.doPostForJson(aiPhotoSimilarityUrl, JSONObject.toJSONString(param));
        AiViewSimilarityReq req = new AiViewSimilarityReq();
        req.setUids(Collections.singletonList(uid));
        req.setBase64_images(Collections.singletonList(imgBase64));
        FeignCommonResult<List<List<ViewSimilarityVo>>> result = new FeignCommonResult<>();
        try {
            result = certificatedetectionFeignClient.search(req);
        } catch (Exception ex) {
            log.error("aiPhotoSimilarityUrl,error", ex);
        }
        log.info("aiPhotoSimilarityUrl,resp:{}", JSONObject.toJSONString(result));
        if (Objects.nonNull(result) && Objects.nonNull(result.getCode()) && 200 == result.getCode() && CollectionUtil.isNotEmpty(result.getData())) {
            // 将 JSON 字符串转换为 List<ViewSimilarityVo>
            List<ViewSimilarityVo> voList = result.getData().get(0);
            if (!voList.isEmpty()) {
                for (ViewSimilarityVo vo : voList) {
                    BigDecimal scale = null;
                    if(Objects.nonNull(vo.getDistance())){
                        scale = BigDecimal.valueOf(vo.getDistance()).setScale(4, RoundingMode.DOWN);
                    }

                    //插入数据库
                    PlcSimilarImagesOperateLog plcSimilarImagesOperateLog = new PlcSimilarImagesOperateLog();
                    plcSimilarImagesOperateLog.setImgId(uploadId);
                    plcSimilarImagesOperateLog.setSimilarImageId(vo.getId());
                    plcSimilarImagesOperateLog.setSimilarImageBucketName(vo.getBucketName());
                    plcSimilarImagesOperateLog.setSimilarImageBucketPath(vo.getImgPath());
                    plcSimilarImagesOperateLog.setSimilarImageUid(vo.getUid());
                    plcSimilarImagesOperateLog.setSimilarValue(scale);
                    plcSimilarImagesOperateLog.setOperateScene(scene);
                    plcSimilarImagesOperateLog.setUid(uid);
                    plcSimilarImagesOperateLog.setSource(type);
                    plcSimilarImagesOperateLog.setOperatorId(operateId);
                    plcSimilarImagesOperateLogMapper.insertSelective(plcSimilarImagesOperateLog);

                    //加密
                    Long id = plcSimilarImagesOperateLog.getId();
                    String idStr = encryptService.encrypt(id);
                    ViewSimilarityResp viewSimilarityResp = new ViewSimilarityResp();
                    viewSimilarityResp.setId(idStr);
                    viewSimilarityResp.setSimilarity(scale);
                    viewSimilarityResp.setUid(vo.getUid());
                    respList.add(viewSimilarityResp);
                }
            }
        }
    }

    /**
     * 构建相似图片返回结果
     * @param plcSimilarImagesOperateLogs plcSimilarImagesOperateLogs
     * @return List<ViewSimilarityResp>
     */
    private List<ViewSimilarityResp> buildSimilarityResp(List<PlcSimilarImagesOperateLog> plcSimilarImagesOperateLogs, List<ViewSimilarityResp> viewSimilarityResps) {
        for (PlcSimilarImagesOperateLog plcSimilarImagesOperateLog : plcSimilarImagesOperateLogs) {
            ViewSimilarityResp viewSimilarityResp = new ViewSimilarityResp();
            viewSimilarityResp.setId(encryptService.encrypt(plcSimilarImagesOperateLog.getId()));
            viewSimilarityResp.setSimilarity(plcSimilarImagesOperateLog.getSimilarValue());
            viewSimilarityResp.setUid(plcSimilarImagesOperateLog.getSimilarImageUid());
            viewSimilarityResps.add(viewSimilarityResp);
        }
        return viewSimilarityResps;
    }

    /**
     * 相似度查询：图片版
     *
     * @param file      file
     * @param scene     scene
     * @param uid       uid
     * @param operateId operateId
     * @return List<ViewSimilarityResp> list
     */
    public List<ViewSimilarityResp> viewSimilarityByFile(MultipartFile file, String scene, String uid, Long operateId) {
        if(Objects.isNull(file)){
            log.warn("viewSimilarityByFile fail,file is null。uid：{}，scene：{}", uid, scene);
            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
        }
        if (StringUtils.isAnyEmpty(scene, uid)){
            log.warn("viewSimilarityByFile fail,param is null。uid：{}，scene：{}", uid, scene);
            throw new CjjClientException(ErrorResponseConstant.VIEW_SIMILARITY_ERROR_CODE,
                    ErrorResponseConstant.VIEW_SIMILARITY_ERROR_MSG);
        }

        ArrayList<ViewSimilarityResp> viewSimilarityResps = new ArrayList<>();
        // 获取文件字节内容并编码为 Base64
        try {
            String fileName = file.getOriginalFilename();
            int index = fileName.lastIndexOf(".");
            String substring = fileName.substring(index);
            String base64 = Base64.getEncoder().encodeToString(file.getBytes());
            String base64Param = "data:image/" + substring + ";base64," + base64;
            aiPhotoSimilarity(uid, base64Param, null, scene, viewSimilarityResps, PhotoSourceEnum.WORK_ORDER_FILE.getType(), operateId);
        } catch (Exception e) {
            log.warn("viewSimilarityByFile fail,uid:{}, scene:{}", uid,  scene, e);
        }
        return viewSimilarityResps;
    }

    /**
     * Query followup list.
     *
     * @param request the request
     * @return the list
     */
    public List<McpCallRecordBo> queryFollowup(McpQueryRequest request) {
        // 查询案件
        String uid = request.getUid();
        String caseNumber = plcCaseInfoMapper.selectCaseNumberByUid(uid, Tenant.SHUHE.getCode());
        if (StringUtils.isBlank(caseNumber)) {
            return Collections.emptyList();
        }
        // 查询催记
        McpCallRecordQueryVo vo = this.assembleMcpCallRecordQueryVo(request, caseNumber);
        List<McpCallRecordBo> mcpCallRecordBoList = plcCaseFollowupRecordMapper.queryFollowupForMcp(vo);
        if (CollectionUtils.isEmpty(mcpCallRecordBoList)) {
            return Collections.emptyList();
        }
        // 获取callId
        List<String> callIdList = mcpCallRecordBoList.stream()
                .map(McpCallRecordBo::getCallId)
                .collect(Collectors.toList());
        // 获取案件跟进内容
        Map<String, String> callIdAndFollowMap = this.getFollowContent(callIdList);
        // 组装
        mcpCallRecordBoList.forEach(mcpCallRecordBo -> {
            String callId = mcpCallRecordBo.getCallId();
            // 人工催记
            mcpCallRecordBo.setManualNote(callIdAndFollowMap.get(callId));
        });
        return mcpCallRecordBoList;
    }

    /**
     * 组装查询条件
     *
     * @param request    request
     * @param caseNumber caseNumber
     * @return McpCallRecordQueryVo
     */
    private McpCallRecordQueryVo assembleMcpCallRecordQueryVo(McpQueryRequest request, String caseNumber) {
        McpCallRecordQueryVo vo = new McpCallRecordQueryVo();
        vo.setCaseNumber(caseNumber);
        vo.setStime(DateUtils.convert2Str(DateUtils.subtractDays(DateUtils.currentDay(), request.getDays()), DateUtils.YMD2));
        vo.setLimit(request.getLimit());
        vo.setDuration(request.getDuration());
        vo.setPhoneCodes(request.getPhoneCodes());
        return vo;
    }

    /**
     * 获取案件跟进内容
     *
     * @param callIdList callIdList
     * @return Map<String, String>
     */
    private Map<String, String> getFollowContent(List<String> callIdList) {
        List<PlcCaseFollowupRecord> plcCaseFollowupRecordList = plcCaseFollowupRecordMapper.selectSimpleByCallId(callIdList);
        return plcCaseFollowupRecordList.stream()
                .collect(Collectors.toMap(PlcCaseFollowupRecord::getCallId, PlcCaseFollowupRecord::getFollowContent, (k1, k2) -> k2));
    }

}
