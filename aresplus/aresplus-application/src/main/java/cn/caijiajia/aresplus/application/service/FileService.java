package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.feignclient.CertificatedetectionFeignClient;
import cn.caijiajia.aresplus.application.manager.OssManager;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.file.FileOssInfo;
import cn.caijiajia.aresplus.domain.bo.file.FileUrlInfo;
import cn.caijiajia.aresplus.dto.common.CallRecordFileDTO;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.oss.OssPath;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.CallRecordFileReq;
import cn.caijiajia.aresplus.dto.req.FileUnionReq;
import cn.caijiajia.aresplus.dto.req.FileUploadReq;
import cn.caijiajia.aresplus.dto.resp.CommonDownLoadResp;
import cn.caijiajia.aresplus.dto.resp.FeignCommonResult;
import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.encrypt.EncryptUtil;
import cn.caijiajia.collectionbase.enums.EncryptArithmetic;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 文件服务
 *
 */
@Slf4j
@Service
public class FileService {

    @Autowired
    private Configs configs;

    @Resource
    private OssService ossService;

    @Resource
    private EncryptService encryptService;

    @Value("${aresplus.oss.buketName}")
    private String bucketName;

    @Value("${ares.collection.record.file.bucketName}")
    private String recordBucketName;

    @Value("${ares.oss.bucketName}")
    private String workPhoneBucketName;

    @Autowired
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

    @Autowired
    private PlcCallRecordMapper plcCallRecordMapper;

    @Autowired
    private PlcCallRecordHistoryMapper plcCallRecordHistoryMapper;

    @Autowired
    private PlcSimilarImagesOperateLogMapper plcSimilarImagesOperateLogMapper;

    @Resource
    private OssManager ossManager;

    /**
     * 通用文件上传方法
     *
     * 此方法负责将用户选择的文件上传到指定的存储位置，并返回上传结果的信息
     * 它被设计为一个公共方法，可以在不同的场景下使用，只要需要上传文件
     *
     * @param file      要上传的文件对象，类型为MultipartFile，用于获取文件信息
     * @param category  文件类别字符串，用于确定文件的分类，比如图片、文档等
     * @param userModel 用户模型对象，包含用户的相关信息，用于关联上传文件的用户
     * @return 返回一个FileResp对象，包含上传文件的相关响应信息，如文件路径等
     * @throws IOException 如果在文件读写过程中发生错误，会抛出IOException
     */
    public FileResp commonUploadFile(MultipartFile file, String category, UserModel userModel) throws IOException {
        Map<String, String> aresplusOssPathFileCategory = configs.getAresplusOssPathFileCategory();

        FileCategoryEnum fileCategoryEnum = FileCategoryEnum.getByCode(category);
        if (Objects.isNull(fileCategoryEnum)) {
            log.warn("uploadFile is fail, fileCategoryEnum is null, category:{}", category);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }

        // req
        byte[] fileBytes = file.getBytes();
        String fileName = file.getOriginalFilename();
        String fileContentType = file.getContentType();
        Long userId = userModel.getUserId();
        // do
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        String fileOssPath = aresplusOssPathFileCategory.get(category);
        if (StringUtils.isEmpty(fileOssPath)) {
            log.warn("addPerson upload fail,fileOssPath is null,fileName:{},userId:{},category:{}", fileName, userId, category);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        boolean uploadResult;
        try {
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(fileBytes), fileContentType);
        } catch (Exception e) {
            log.info("addPerson upload fail,fileName:{},userId:{}", fileName, userId);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(category);
        plcCollectionFileInfo.setFileName(fileName);
        plcCollectionFileInfo.setFilePath(fileOssPath + cn.caijiajia.aresplus.dto.common.Constants.SEPARATOR + newFileName);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
        Long id = plcCollectionFileInfo.getId();
        log.info("upload suc,fileId:{},userId:{},category:{}", id, userId, category);
        // resp
        FileResp resp = new FileResp();
        resp.setFileIdEn(encryptService.encrypt(id));
        resp.setFileName(newFileName);
        resp.setFileId(id);
        return resp;
    }

    /**
     * 上传文件
     *
     * @param req req
     * @return FileResp
     */
    public FileUploadResp commonUploadFile(FileUploadReq req) {
        String category = req.getCategory();
        FileCategoryEnum fileCategoryEnum = FileCategoryEnum.getByCode(category);
        if (Objects.isNull(fileCategoryEnum)) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        // req
        byte[] fileBytes = req.getFile();
        String fileName = req.getFileName();
        String fileContentType = req.getFileContentType();
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        Map<String, String> ossPathFileCategory = configs.getAresplusOssPathFileCategory();
        String fileOssPath = ossPathFileCategory.get(category);
        if (StringUtils.isBlank(fileOssPath)) {
            log.error("addPerson upload fail,fileOssPath is null,fileName:{},category:{}", fileName, category);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        // 上传
        boolean uploadResult;
        try {
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(fileBytes), fileContentType);
        } catch (Exception e) {
            log.info("addPerson upload fail,fileName:{}", fileName);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        // save db
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(category);
        plcCollectionFileInfo.setFileName(fileName);
        plcCollectionFileInfo.setFilePath(fileOssPath + Constants.SEPARATOR + newFileName);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
        // resp
        Long id = plcCollectionFileInfo.getId();
        log.info("upload suc,fileId:{},category:{}", id, category);
        // resp
        FileUploadResp resp = new FileUploadResp();
        resp.setFileIdEn(encryptService.encrypt(id));
        return resp;
    }

    /**
     * 上传文件
     *
     * @param fileUrlInfoList 文件下载Url
     * @param category        类型
     * @return List<Long>
     */
    public List<Long> uploadFile(List<FileUrlInfo> fileUrlInfoList, String category) {
        // Oss地址
        String ossPath = OssPath.COMMON_FILE_PATH.getPath() + Constants.SEPARATOR + DateUtils.convert2Str(new Date(), DateUtils.YMD);
        // 本地临时文件地址
        String tmpPath = Constants.TMP_FOLDER;
        // 遍历下载文件并上传到Oss
        List<Long> longList = fileUrlInfoList.stream().map(fileUrlInfo -> {
            String fileName = fileUrlInfo.getFileName();
            String fileDownLoadUrl = fileUrlInfo.getFileDownLoadUrl();
            try {
                log.info("fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl);
                // 下载文件
                String newFileName = IdUtil.fastSimpleUUID();
                Runnable runnable = () -> HttpClientUtils.downloadFileForHttps(fileDownLoadUrl, tmpPath, newFileName);
                RetryUtils.retryCallWhenException(runnable, Constants.DEFAULT_RETRY_TIMES);
                File tmpFile = new File(tmpPath + newFileName);
                // 上传文件
                String fullOssPath = ossPath + Constants.SEPARATOR + newFileName;
                ossService.uploadFile(bucketName, ossPath, tmpFile);
                // 保存文件
                PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
                plcCollectionFileInfo.setCategory(category);
                plcCollectionFileInfo.setFileName(fileName);
                plcCollectionFileInfo.setFilePath(fullOssPath);
                plcCollectionFileInfo.setBucketName(bucketName);
                plcCollectionFileInfo.setStatus(true);
                plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
                return plcCollectionFileInfo.getId();
            } catch (Exception e) {
                log.error("downLoad error,fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl, e);
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());

        File file = new File(tmpPath);
        //删除文件夹
        try {
            FileUtils.deleteDirectory(file);
        } catch (IOException e) {
            log.error("deleteDirectory error,tmpPath:{}", tmpPath, e);
        } finally {
            //检查文件夹是否存在
            boolean exists = file.exists();
            log.debug("deleteDirectory exists:{}", exists);
        }
        return longList;
    }

    /**
     * 上传文件
     *
     * @param fileUrlInfoList 文件下载Url
     * @param category        类型
     * @return List<Long>
     */
    public List<Long> saveOssInfo(List<FileOssInfo> fileUrlInfoList, String category) {

        List<Long> longList = fileUrlInfoList.stream().map(fileUrlInfo -> {
            try {

                // 保存文件
                PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
                plcCollectionFileInfo.setCategory(category);
                plcCollectionFileInfo.setFileName(fileUrlInfo.getFileName());
                plcCollectionFileInfo.setFilePath(fileUrlInfo.getOssPath());
                plcCollectionFileInfo.setBucketName(fileUrlInfo.getBucketName());
                plcCollectionFileInfo.setStatus(true);
                plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
                return plcCollectionFileInfo.getId();
            } catch (Exception e) {
                log.error("downLoad error,fileName:{},fileDownLoadUrl:{}", fileUrlInfo.getFileName(), fileUrlInfo.getOssPath(), e);
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
        return longList;
    }

    /**
     * 通用文件下载方法
     * @param fileIdEn fileIdEn
     * @param category category
     * @param response response
     */
    public void commonDownloadByFileIdEnWithOss(String fileIdEn, String category, HttpServletResponse response) {
        String commonAesKey = configs.getCommonAesKey();
        String idStr;
        try {
            idStr = EncryptUtil.base64DecodeAndDecrypt(EncryptArithmetic.AES, fileIdEn, commonAesKey);
        } catch (Exception e) {
            log.error("decrypt error,fileIdEn:{}", fileIdEn, e);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        Long id = Long.parseLong(idStr);
        this.downloadFile(id, category, response);
    }

    /**
     * 下载文件
     * @param id        id
     * @param category  category
     * @param response  response
     */
    public void downloadFile(Long id, String category, HttpServletResponse response) {
        PlcCollectionFileInfo fileInfo = plcCollectionFileInfoMapper.findByIdAndCategory(id, category);
        if (Objects.isNull(fileInfo) || StringUtils.isAnyEmpty(fileInfo.getBucketName(), fileInfo.getFilePath())) {
            log.warn("downloadFile is fail, fileInfo is null, id:{},category:{}", id, category);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        //开始下载oss文件
        try {
            InputStream inputStream = ossService.downloadFile(fileInfo.getBucketName(), fileInfo.getFilePath());
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileInfo.getFileName(), "utf-8"));
            out.write(bytes);
            out.flush();
            out.close();
            inputStream.close();
        } catch (IOException e) {
            log.warn("downloadFile is error, id:{},category:{}", id, category, e);
            throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_MSG);
        }
    }

    /**
     * 关联文件
     *
     * @param unionId  unionId
     * @param fileIdEn fileIdEn
     */
    public void tryLinkFile(Long unionId, String fileIdEn) {
        if (unionId == null) {
            return;
        }
        if (StringUtils.isBlank(fileIdEn)) {
            return;
        }
        Long fileId = encryptService.decrypt(fileIdEn);
        PlcCollectionFileInfo plcCollectionFileInfo = plcCollectionFileInfoMapper.selectByPrimaryKey(fileId);
        if (plcCollectionFileInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请重新上传文件，该文件不存在！");
        }
        if (plcCollectionFileInfo.getUnionId() != null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请重新上传文件，该文件已被关联其他工单！");
        }
        PlcCollectionFileInfo updatePlcCollectionFileInfo = new PlcCollectionFileInfo();
        updatePlcCollectionFileInfo.setId(plcCollectionFileInfo.getId());
        updatePlcCollectionFileInfo.setUnionId(unionId);
        plcCollectionFileInfoMapper.updateByPrimaryKeySelective(updatePlcCollectionFileInfo);
    }

    /**
     * 地址
     *
     * @param req req
     * @return CommonDownLoadResp
     */
    public CommonDownLoadResp getCallRecordFileToId(CallRecordFileReq req) {
        log.debug("流方式下载录音文件Id :{}", req.getId());
        // 获取录音文件信息
        CallRecordFileDTO callRecordFileDTO = this.getCallRecordFileDTO(req);
        if (callRecordFileDTO == null) {
            log.info("get callRecordFileDTO null,req:{}", req);
            return null;
        }
        String recordFileUrl = callRecordFileDTO.getRecordFileUrl();
        String callType = callRecordFileDTO.getCallType();
        String telService = callRecordFileDTO.getTelService();
        CommonDownLoadResp response = new CommonDownLoadResp();
        response.setRecordFileUrl(recordFileUrl);
        response.setCallType(callType);
        response.setTelService(telService);
        return response;
        // 下载录音
//        if (StringUtils.isNotBlank(recordFileUrl)) {
//            log.debug("流方式下载录音文件地址 :{}", recordFileUrl);
//            String ossBucketName=recordBucketName;
//            if("4".equals(callType)||"5".equals(callType)){
//                ossBucketName=workPhoneBucketName;
//            }else if(CallServiceType.DUYAN.getCode().equals(telService)){
//                ossBucketName=configs.getDuyanBucketName();
//            }
//            InputStream inputStream = ossService.downloadFile(ossBucketName, recordFileUrl);
//            try {
//                byte[] bytes = IOUtils.toByteArray(inputStream);
//                CommonDownLoadResp response = new CommonDownLoadResp();
//                String contentType = "audio/wav; charset=utf-8";
//                if("4".equals(callType)||"5".equals(callType)){
//                    String suffix = recordFileUrl.substring(recordFileUrl.lastIndexOf(".")+1);
//                    contentType = "audio/"+suffix+"; charset=utf-8";
//                }
//                response.setContentType(contentType);
//                response.setBytes(bytes);
//                return response;
//            } catch (IOException e) {
//                log.error("getCallRecordFileToId error,req:{}", req, e);
//            } finally {
//                if (inputStream != null) {
//                    try {
//                        inputStream.close();
//                    } catch (IOException e) {
//                        log.error("getCallRecordFileToId error,req:{}", req, e);
//                    }
//                }
//            }
//        }
    }

    /**
     * 获取CallRecordFileDTO
     *
     * @param req req
     * @return CallRecordFileDTO
     */
    private CallRecordFileDTO getCallRecordFileDTO(CallRecordFileReq req) {
        Long id = req.getId();
        // 优先根据Id获取
        if (id != null) {
            CallRecordFileDTO callRecordFileDTO = new CallRecordFileDTO();
            // 优先根据Id查询非归档数据
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByPrimaryKey(id);
            if (Objects.nonNull(plcCallRecord)) {
                // 组装数据
                callRecordFileDTO.setRecordFileUrl(plcCallRecord.getRecordFileUrl());
                callRecordFileDTO.setCallType(String.valueOf(plcCallRecord.getCallType()));
                callRecordFileDTO.setTelService(plcCallRecord.getTelService());
                return callRecordFileDTO;
            }
            // 其次根据Id查询归档数据
            PlcCallRecordHistory plcCallRecordHistory = plcCallRecordHistoryMapper.selectByPrimaryKey(id);
            if (Objects.nonNull(plcCallRecordHistory)) {
                // 组装数据
                callRecordFileDTO.setRecordFileUrl(plcCallRecordHistory.getRecordFileUrl());
                callRecordFileDTO.setCallType(String.valueOf(plcCallRecordHistory.getCallType()));
                callRecordFileDTO.setTelService(plcCallRecordHistory.getTelService());
                return callRecordFileDTO;
            }
        }
        // 其次根据CallId获取
        String callId = req.getCallId();
        if (StringUtils.isBlank(callId)) {
            log.info("id、callId all null,req:{}", req);
            return null;
        }
        // 优先根据callId查询非归档数据
        PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
        CallRecordFileDTO callRecordFileDTO = new CallRecordFileDTO();
        if (plcCallRecord != null) {
            callRecordFileDTO.setRecordFileUrl(plcCallRecord.getRecordFileUrl());
            callRecordFileDTO.setCallType(String.valueOf(plcCallRecord.getCallType()));
            callRecordFileDTO.setTelService(plcCallRecord.getTelService());
            return callRecordFileDTO;
        }
        // 其次根据callId查询归档数据
        PlcCallRecordHistory plcCallRecordHistory = plcCallRecordHistoryMapper.findFirstByCallIdOrderByCreatedAtDesc(callId);
        if (plcCallRecordHistory == null) {
            return null;
        }
        // 组装
        callRecordFileDTO.setRecordFileUrl(plcCallRecordHistory.getRecordFileUrl());
        callRecordFileDTO.setCallType(String.valueOf(plcCallRecordHistory.getCallType()));
        callRecordFileDTO.setTelService(plcCallRecordHistory.getTelService());
        return callRecordFileDTO;
    }

    /**
     * 上传文件
     * @param fileUrlInfoList fileUrlInfoList
     * @param category category
     * @return Long
     */
    public Long uploadZipFile(List<FileUrlInfo> fileUrlInfoList, String category) {
        // Oss地址
        String ossPath = OssPath.COMMON_FILE_PATH.getPath() + Constants.SEPARATOR + DateUtils.convert2Str(new Date(), DateUtils.YMD);
        // 本地临时文件地址
        String tmpPath = Constants.TMP_FOLDER_ORDER_URGE + RandomStringUtils.randomAlphabetic(10) + Constants.SEPARATOR;
        //文件集合
        List<File> fileList = new ArrayList<>();
        // 遍历下载文件并上传到Oss
         fileUrlInfoList.stream().forEach(fileUrlInfo -> {
            String fileName = fileUrlInfo.getFileName();
             String fileDownLoadUrl = fileUrlInfo.getFileDownLoadUrl();
            try {
                log.info("fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl);
                File file = HttpClientUtils.downloadFileForHttpsWithFileType(fileDownLoadUrl, tmpPath, fileName);
                if(Objects.nonNull(file)){
                    fileList.add(file);
                }
            } catch (Exception e) {
                log.error("downLoad error,fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl, e);
            }
        });
        String newFileName = IdUtil.fastSimpleUUID() + ".zip";
        // 上传文件
        String fullOssPath = ossPath + Constants.SEPARATOR + newFileName;
        // 压缩
        ZipParameters parameters = new ZipParameters();
        parameters.setCompressionLevel(CompressionLevel.NORMAL); // 设置压缩级别
        parameters.setEncryptFiles(false);
        //创建压缩文件
        String zipPath = tmpPath + newFileName;
        ZipFile zipFile = new ZipFile(zipPath);
        //添加文件到压缩文件
        try {
            zipFile.addFiles(fileList, parameters);
        } catch (ZipException e) {
            log.error("压缩文件异常：{}", zipPath, e);
            return null;
        }
        File newZipFile = new File(zipPath);
        ossService.uploadFile(bucketName, ossPath, newZipFile);
        // 保存文件
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(category);
        plcCollectionFileInfo.setFileName(newFileName);
        plcCollectionFileInfo.setFilePath(fullOssPath);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfo.setStatus(true);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);

        //删除文件夹
        try {
            FileUtils.deleteDirectory( new File(tmpPath));
        } catch (IOException e) {
            log.error("deleteDirectory error,tmpPath:{}", tmpPath, e);
        } finally {
            //检查文件夹是否存在
            boolean exists = newZipFile.exists();
            log.debug("deleteDirectory exists:{}", exists);
        }

        return plcCollectionFileInfo.getId();
    }

    /**
     * 上传文件
     * @param fileUrlInfoList fileUrlInfoList
     * @param category category
     * @return Long
     */
    public Long uploadZipByOss(List<FileOssInfo> fileUrlInfoList, String category) {
        // Oss地址
        String ossPath = OssPath.COMMON_FILE_PATH.getPath() + Constants.SEPARATOR + DateUtils.convert2Str(new Date(), DateUtils.YMD);
        // 本地临时文件地址
        String tmpPath = Constants.TMP_FOLDER_ORDER_URGE + RandomStringUtils.randomAlphabetic(10) + Constants.SEPARATOR;
        //创建文件目录
        HttpClientUtils.createFileIfNotExists(tmpPath);
        //文件集合
        List<File> fileList = new ArrayList<>();
        // 遍历下载文件并上传到Oss
        fileUrlInfoList.stream().forEach(fileUrlInfo -> {
            String fileName = fileUrlInfo.getFileName();

            try {
                File file = new File(tmpPath + fileName);
                FileUtils.copyInputStreamToFile(ossService.downloadFile(fileUrlInfo.getBucketName(), fileUrlInfo.getOssPath()),file);
                if(Objects.nonNull(file)){
                    fileList.add(file);
                }
            } catch (Exception e) {
                log.error("downLoad error,fileName:{},fileDownLoadUrl:{}", fileName, fileUrlInfo.getOssPath(), e);
            }
        });
        String newFileName = IdUtil.fastSimpleUUID() + ".zip";
        // 上传文件
        String fullOssPath = ossPath + Constants.SEPARATOR + newFileName;
        // 压缩
        ZipParameters parameters = new ZipParameters();
        parameters.setCompressionLevel(CompressionLevel.NORMAL); // 设置压缩级别
        parameters.setEncryptFiles(false);
        //创建压缩文件
        String zipPath = tmpPath + newFileName;
        ZipFile zipFile = new ZipFile(zipPath);
        //添加文件到压缩文件
        try {
            zipFile.addFiles(fileList, parameters);
        } catch (ZipException e) {
            log.error("压缩文件异常：{}", zipPath, e);
            return null;
        }
        File newZipFile = new File(zipPath);
        ossService.uploadFile(bucketName, ossPath, newZipFile);
        // 保存文件
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(category);
        plcCollectionFileInfo.setFileName(newFileName);
        plcCollectionFileInfo.setFilePath(fullOssPath);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfo.setStatus(true);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);

        //删除文件夹
        try {
            for(int i=0;i<fileList.size();i++){
                FileUtils.deleteQuietly(fileList.get(i));
            }
        } catch (Exception e) {
            log.error("deleteDirectory error,tmpPath:{}", tmpPath, e);
        }
        return plcCollectionFileInfo.getId();
    }

    /**
     * 上传文件关联行为
     * @param req req
     * @return Boolean
     */
    public Boolean commonFileUnionFileCategory(FileUnionReq req) {
        log.info("commonFileUnionFileCategory req:{}", req);
        // 获取文件信息APPLY_PAUSE_CASE
        String code = FileCategoryEnum.APPLY_PAUSE_CASE.getCode();
        if(code.equals(req.getUnionType())){
            //说明是申请暂停案件
            Long id = req.getUnionId();
            this.tryLinkFile(id, req.getFileIdEn());
            return true;
        }
        return false;
    }

    /**
     * 通过加密id获取文件(相似度查询表)
     * @param fileIdEn fileIdEn
     */
    public String getFileBySimilarityId(String fileIdEn) {
        Long id = encryptService.decrypt(fileIdEn);
//        Long id = 7L;
        if(Objects.isNull(id)){
            log.warn("getFileBySimilarityId is fail, fileIdEn is null, id:{}", id);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        PlcSimilarImagesOperateLog plcSimilarImagesOperateLog = plcSimilarImagesOperateLogMapper.selectByPrimaryKey(id);
        if (Objects.isNull(plcSimilarImagesOperateLog) || StringUtils.isAnyEmpty((plcSimilarImagesOperateLog.getSimilarImageBucketName()), plcSimilarImagesOperateLog.getSimilarImageBucketPath())) {
            log.warn("downloadFile is fail, plcSimilarImagesOperateLog is null or url is null, id:{}", id);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        String similarImageBucketName = plcSimilarImagesOperateLog.getSimilarImageBucketName();
        String similarImageBucketPath = plcSimilarImagesOperateLog.getSimilarImageBucketPath();

        int index = similarImageBucketPath.lastIndexOf(".");
        String substring = similarImageBucketPath.substring(index);

        //先判断oss地址，是私有化还是生产环境
        Map<String, String> alicloudSsoPathAccountCorrelation = configs.getAlicloudSsoPathAccountCorrelation();
        //先判断这个对象是否为空，为空就跳过，不为空说明是私有化环境
        if (!MapUtil.isEmpty(alicloudSsoPathAccountCorrelation)) {
            String account = alicloudSsoPathAccountCorrelation.get(similarImageBucketName);
            if (StringUtils.isNotEmpty(account)) {
                //开始下载oss文件
                log.info("getFileBySimilarityId download file,account:{},bucketName:{},path:{}", account, similarImageBucketName, similarImageBucketPath);
                try (InputStream inputStream = ossManager.tryDownloadFile(account, similarImageBucketName, similarImageBucketPath)) {
                    byte[] bytes = IOUtils.toByteArray(inputStream);
                    String base64 = Base64.getEncoder().encodeToString(bytes);
                    return "data:image/" + substring + ";base64," + base64;
                } catch (Exception e) {
                    log.error("getFileBySimilarityId download file Error,bucketName:{},path:{}", similarImageBucketName, similarImageBucketPath, e);
                }
                return null;
            }
        }

        //开始下载oss文件 默认地址的下载
        log.info("getFileBySimilarityId download file,bucketName:{},path:{}", similarImageBucketName, similarImageBucketPath);
        try (InputStream inputStream = ossService.downloadFile(similarImageBucketName, similarImageBucketPath)) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/" + substring + ";base64," + base64;
        } catch (Exception e) {
            log.error("getFileBySimilarityId download file Error,bucketName:{},path:{}", similarImageBucketName, similarImageBucketPath, e);
        }
        return null;
    }

    /**
     * 通过关联id获取文件数据
     * @param unionId unionId
     * @param category category
     * @return String
     */
    public String findOneByUnionIdAndCategory(Long unionId, String category) {
        PlcCollectionFileInfo oneByUnionIdAndCategory = plcCollectionFileInfoMapper.findOneByUnionIdAndCategory(unionId, category);
        return Objects.isNull(oneByUnionIdAndCategory) ? null : encryptService.encrypt(oneByUnionIdAndCategory.getId());
    }

    /**
     * 下载文件
     * @param fileIdEn      fileIdEn
     * @param category      category
     * @return  String
     */
    public String commonDownloadForBase64(String fileIdEn, String category) {
        String commonAesKey = configs.getCommonAesKey();
        String idStr;
        try {
            idStr = EncryptUtil.base64DecodeAndDecrypt(EncryptArithmetic.AES, fileIdEn, commonAesKey);
        } catch (Exception e) {
            log.error("decrypt error,fileIdEn:{}", fileIdEn, e);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        Long id = Long.parseLong(idStr);
        return this.downloadFileForBase64(id, category);
    }

    /**
     * 下载文件
     * @param id            id
     * @param category      category
     * @return String
     */
    public String downloadFileForBase64(Long id, String category) {
        PlcCollectionFileInfo fileInfo = plcCollectionFileInfoMapper.findByIdAndCategory(id, category);
        if (Objects.isNull(fileInfo) || StringUtils.isAnyEmpty(fileInfo.getBucketName(), fileInfo.getFilePath())) {
            log.warn("downloadFile is fail, fileInfo is null, id:{},category:{}", id, category);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        //开始下载oss文件
        try (InputStream inputStream = ossService.downloadFile(fileInfo.getBucketName(), fileInfo.getFilePath())) {
            String fileName = fileInfo.getFileName();
            int index = fileName.lastIndexOf(".");
            String substring = fileName.substring(index);
            byte[] bytes = IOUtils.toByteArray(inputStream);
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/" + substring + ";base64," + base64;
        } catch (Exception e) {
            log.error("download file Error,bucketName:{},key:{}", fileInfo.getBucketName(), fileInfo.getFilePath(), e);
        }
        return null;
    }

//    public void test(String fileName, String fileDownLoadUrl) {
//        // Oss地址
//        String ossPath = OssPath.COMMON_FILE_PATH.getPath() + Constants.SEPARATOR + DateUtils.convert2Str(new Date(), DateUtils.YMD);
//        // 本地临时文件地址
//        String tmpPath = Constants.TMP_FOLDER_ORDER_URGE + RandomStringUtils.randomAlphabetic(10) + Constants.SEPARATOR;
//        //文件集合
//        try {
//            log.info("fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl);
//            File file = HttpClientUtils.downloadFileForHttpsWithFileType(fileDownLoadUrl, tmpPath, fileName);
//            // 压缩
//            ZipParameters parameters = new ZipParameters();
//            parameters.setCompressionLevel(CompressionLevel.NORMAL); // 设置压缩级别
//            parameters.setEncryptFiles(false);
//            //创建压缩文件
//            String newName = IdUtil.fastSimpleUUID() + ".zip";
//            String zipPath = tmpPath + newName;
//
//            // 上传文件
//            String fullOssPath = ossPath + Constants.SEPARATOR + newName;
//
//            ZipFile zipFile = new ZipFile(zipPath);
//            //添加文件到压缩文件
//            try {
//                zipFile.addFiles(Collections.singletonList(file), parameters);
//            } catch (ZipException e) {
//                log.error("压缩文件异常：{}", zipPath, e);
//            }
//            File newZipFile = new File(zipPath);
//            ossService.uploadFile(bucketName, ossPath, newZipFile);
//            // 保存文件
//            PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
//            plcCollectionFileInfo.setCategory(FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
//            plcCollectionFileInfo.setFileName(newName);
//            plcCollectionFileInfo.setFilePath(fullOssPath);
//            plcCollectionFileInfo.setBucketName(bucketName);
//            plcCollectionFileInfo.setStatus(true);
//            plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
//        } catch (Exception e) {
//            log.error("downLoad error,fileName:{},fileDownLoadUrl:{}", fileName, fileDownLoadUrl, e);
//        }
//    }
}
