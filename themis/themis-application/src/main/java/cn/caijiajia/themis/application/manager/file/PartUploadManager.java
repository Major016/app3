package cn.caijiajia.themis.application.manager.file;

import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.RedisCacheConfig;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.dto.req.file.FilePartChunkFinishReq;
import cn.caijiajia.themis.dto.req.file.FilePartChunkReq;
import cn.caijiajia.themis.dto.req.file.FilePartUploadReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * PartUploadManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class PartUploadManager {
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private Configs configs;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;
    @Resource
    private OssManager ossManager;

    /**
     * 分片上传文件
     *
     * @param req req
     * @return CommonResp<?>
     */
    public CommonResp<?> partUpload(@Valid FilePartUploadReq req) {
        Integer currentPart = req.getCurrentPart();
        String fileTmpId = req.getFileTmpId();
        MultipartFile file = req.getFile();
        // 新文件名称
        String fileName = StringUtils.isBlank(req.getFileName()) ? file.getOriginalFilename() : req.getFileName();
        // 新文件路径
        String fileOssPath = getOssPath(fileName, fileTmpId);
        // 获取上传Id
        String partUploadId = this.getPartUploadId(fileTmpId, fileOssPath);
        // 获取部分上传信息
        List<PartETag> allPartTagList = Optional.ofNullable(this.getPartTags(fileTmpId)).orElseGet(ArrayList::new);
        OssConfig ossConfig = configs.getOssConfig();
        try {
            PartETag currPartEtag = ossManager.tryUploadPart(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), partUploadId,
                    fileOssPath, file.getInputStream(), currentPart, file.getSize());
            if (currPartEtag == null) {
                log.info("currPartEtag is null,partUploadId:{},fileTmpId:{}", partUploadId, fileTmpId);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
            }
            allPartTagList.add(currPartEtag);
            // 全部完成上传
            if (req.getTotalPart().equals(currentPart)) {
                // 文件合并
                if (ossManager.tryCompleteMultipartUpload(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), partUploadId,
                        fileOssPath, allPartTagList)) {
                    Long fileId = this.addFileUploadInfo(fileName, fileOssPath);
                    log.debug("upload suc,fileTmpId:{},currentPart:{},fileSize:{},fileId:{}", fileTmpId, currentPart, file.getSize(), fileId);
                    // 清理缓存
                    this.deletePartCache(fileTmpId);
                    return CommonResp.ok(enAndDecryptionManager.encryptFileId(fileId));
                }
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
            }
            // 未完成，更新缓存信息
            this.updatePartTags(fileTmpId, allPartTagList);
            log.debug("upload suc,fileTmpId:{},currentPart:{},fileSize:{}", fileTmpId, currentPart, file.getSize());
            return CommonResp.ok();
        } catch (CjjClientException e) {
            log.warn("fileTmpId:{}，第{}个分片上传失败", fileTmpId, currentPart, e);
            throw e;
        } catch (Exception e) {
            log.error("fileTmpId:{}，第{}个分片上传失败", fileTmpId, currentPart, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
    }

    /**
     * 获取分片上传Id
     *
     * @param fileTmpId   文件Key
     * @param fileOssPath 文件OssKey
     * @return String 部分上传Id
     */
    private String getPartUploadId(String fileTmpId, String fileOssPath) {
        // 获取缓存
        String key = RedisCacheConfig.FILE_UPLOAD_ID.getCode() + fileTmpId;
        String uploadId = stringStringRedisClient.getRedisOps().opsForValue().get(key);
        if (StringUtils.isBlank(uploadId)) {
            // 初始化分片上传
            OssConfig ossConfig = configs.getOssConfig();
            uploadId = ossManager.tryInitiateMultipartUpload(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), fileOssPath);
            stringStringRedisClient.getRedisOps().opsForValue().set(key, uploadId,
                    RedisCacheConfig.FILE_UPLOAD_ID.getExpire(), RedisCacheConfig.FILE_UPLOAD_ID.getTimeUnit());
        }
        return uploadId;
    }

    /**
     * 获取分片上传Id(无缓存)
     *
     * @param fileOssPath 文件OssKey
     * @return String 部分上传Id
     */
    public String getPartUploadIdNoRedis(String fileOssPath) {
            // 初始化分片上传
            OssConfig ossConfig = configs.getOssConfig();
            return ossManager.tryInitiateMultipartUpload(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), fileOssPath);
    }

    /**
     * 获取分片上传Tag
     *
     * @param fileTmpId 文件Key
     * @return List<PartETag> 部分上传内容
     */
    private List<PartETag> getPartTags(String fileTmpId) {
        // 获取缓存
        String key = RedisCacheConfig.FILE_UPLOAD_PART_E_TAG.getCode() + fileTmpId;
        String json = stringStringRedisClient.getRedisOps().opsForValue().get(key);
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        } else {
            return JSON.parseArray(json, PartETag.class);
        }
    }

    /**
     * 删除分片上传缓存
     *
     * @param fileTmpId 文件Key
     */
    private void deletePartCache(String fileTmpId) {
        // 删除缓存
        String uploadIdKey = RedisCacheConfig.FILE_UPLOAD_ID.getCode() + fileTmpId;
        String uploadPartTagKey = RedisCacheConfig.FILE_UPLOAD_PART_E_TAG.getCode() + fileTmpId;
        stringStringRedisClient.delete(uploadIdKey, uploadPartTagKey);
    }

    /**
     * 更新分片上传Tag
     *
     * @param fileTmpId 文件Key
     * @param partTags  部分上传内容
     */
    private void updatePartTags(String fileTmpId, List<PartETag> partTags) {
        // 更新缓存
        String key = RedisCacheConfig.FILE_UPLOAD_PART_E_TAG.getCode() + fileTmpId;
        stringStringRedisClient.getRedisOps().opsForValue().set(key, JsonUtil.writeValueAsString(partTags),
                RedisCacheConfig.FILE_UPLOAD_PART_E_TAG.getExpire(), RedisCacheConfig.FILE_UPLOAD_PART_E_TAG.getTimeUnit());
    }

    /**
     * 记录临时文件
     *
     * @param fileName    文件名称
     * @param fileOssPath 文件Oss地址
     * @return Long 文件Id
     */
    public Long addFileUploadInfo(String fileName, String fileOssPath) {
        // 插入数据库
        FileUploadInfo fileUploadInfo = new FileUploadInfo();
        fileUploadInfo.setFileName(fileName);
        fileUploadInfo.setFilePath(fileOssPath);
        fileUploadInfo.setCreatedBy(UserContext.get().getRealName());
        fileUploadInfoDAO.insertSelective(fileUploadInfo);
        return fileUploadInfo.getId();
    }

    /**
     * 获取oss文件路径
     *
     * @param fileName 文件名称
     * @param id       文件Id
     * @return String oss文件路径
     */
    public String getOssPath(String fileName, String id) {
        // 获取oss文件路径
        return Constants.COMMON_FILE_PATH + Constants.SEPARATOR
                + NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now()) + Constants.SEPARATOR
                + id + Constants.LINE + fileName;
    }

    /**
     * 分片上传
     *
     * @param req 文件分片上传请求
     */
    public PartETag chunkFile(FilePartChunkReq req) {
        String uploadId = req.getUploadId();
        Integer currentPart = req.getPartNumber();
        String fileOssPath = req.getKey();
        MultipartFile file = req.getFile();
        // 获取上传Id
//        String partUploadId = this.getPartUploadId(fileTmpId, fileOssPath);
        OssConfig ossConfig = configs.getOssConfig();
        try {
            // 上传分片
            PartETag currPartEtag = ossManager.tryUploadPart(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), uploadId,
                    fileOssPath, file.getInputStream(), currentPart, file.getSize());
            if (currPartEtag == null) {
                log.info("currPartEtag is null,partUploadId:{}", uploadId);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
            }
            return currPartEtag;
        } catch (Exception e) {
            log.warn("fileTmpId:{}，第{}个分片上传失败", uploadId, currentPart, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
    }

    /**
     * 完成分片上传
     *
     * @param req 文件分片上传完成请求
     */
    public String finishChunkFile(FilePartChunkFinishReq req) {
        String uploadId = req.getUploadId();
        int currentPartSize = req.getPartList().size();
        String fileName = req.getFileName();
        List<PartETag> allPartTagList = req.getPartList().stream().map(eTagReq -> new PartETag(eTagReq.getPartNumber(), eTagReq.getETag(), eTagReq.getPartSize(), eTagReq.getPartCRC())).collect(Collectors.toList());
        // 全部完成上传
        OssConfig ossConfig = configs.getOssConfig();
        String fileOssPath = req.getKey();
        // 获取上传Id
//        String partUploadId = this.getPartUploadId(fileTmpId, fileOssPath);
        
        // 文件合并
        if (ossManager.tryCompleteMultipartUpload(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), uploadId,
                fileOssPath, allPartTagList)) {
            Long fileId = this.addFileUploadInfo(fileName, fileOssPath);
            log.debug("upload suc,fileTmpId:{},currentPartSize:{},fileId:{}", uploadId, currentPartSize, fileId);
            // 清理缓存
//            this.deletePartCache(uploadId);
            return enAndDecryptionManager.encryptFileId(fileId);
        }
        throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "文件分片上传合并失败");
    }
}
