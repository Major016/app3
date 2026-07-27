package cn.caijiajia.themis.application.service.file;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.req.FileUploadReq;
import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFileTemplateEnum;
import cn.caijiajia.themis.application.excel.listener.ExcelListenerSimpleFactory;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.file.PartUploadManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.utils.FileUtil;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.application.utils.Zip4jUtil;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.dto.req.file.FilePartChunkFinishReq;
import cn.caijiajia.themis.dto.req.file.FilePartChunkReq;
import cn.caijiajia.themis.dto.req.file.FilePartUploadReq;
import cn.caijiajia.themis.dto.req.file.FilePartUploadStartReq;
import cn.caijiajia.themis.dto.req.law.ExcelDataUploadReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.file.FilePartChunkFinishResp;
import cn.caijiajia.themis.dto.resp.file.FilePartChunkResp;
import cn.caijiajia.themis.dto.resp.file.FilePartUploadStartResp;
import cn.caijiajia.themis.dto.vo.file.FileTokenVo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfoExample;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.excel.util.MapUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.*;

/**
 * FileService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FileService{
    @Resource
    private PartUploadManager partUploadManager;
    @Resource
    private Configs configs;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;
    @Resource
    private OssManager ossManager;
    @Resource
    private ExcelListenerSimpleFactory excelListenerSimpleFactory;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;


    /**
     * 分片上传文件
     *
     * @param req req
     * @return CommonResp<?> common resp
     */
    public CommonResp<?> partUpload(FilePartUploadReq req) {
        return partUploadManager.partUpload(req);
    }

    /**
     * 生成文件Token
     *
     * @param fileIdEn 文件IdEn
     * @return String 文件Token
     */
    public String generateFileToken(String fileIdEn) {
        FileTokenVo fileNoLoginDownloadVo = new FileTokenVo();
        fileNoLoginDownloadVo.setFileIdEn(fileIdEn);
        fileNoLoginDownloadVo.setCreateTime(new Date());
        String json = JsonUtil.writeValueAsString(fileNoLoginDownloadVo);
        return enAndDecryptionManager.encrypt(json);
    }

    /**
     * 通过文件读取Token，下载文件
     *
     * @param fileToken 文件Token
     * @return ResponseEntity<?> response entity
     * @throws IOException e
     */
    public ResponseEntity<byte[]> downloadFileByToken(String fileToken) throws IOException {
        // 解密
        String str = enAndDecryptionManager.decrypt(fileToken);
        if (StringUtils.isBlank(str)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        FileTokenVo fileTokenVo = JsonUtil.readValue(str, FileTokenVo.class);
        if (fileTokenVo == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        String fileIdEn = fileTokenVo.getFileIdEn();
        if (StringUtils.isBlank(fileIdEn)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        // 下载
        return this.downloadFileByFileIdEn(fileIdEn);
    }

    /**
     * 通过fileIdEn，下载文件
     *
     * @param fileIdEn fileIdEn
     * @return ResponseEntity<byte [ ]> response entity
     * @throws IOException e
     */
    public ResponseEntity<byte[]> downloadFileByFileIdEn(String fileIdEn) throws IOException {
        String fileIdStr = enAndDecryptionManager.decrypt(fileIdEn);
        if (StringUtils.isBlank(fileIdStr)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        // 下载
        return this.downloadFileByFileId(Long.parseLong(fileIdStr));
    }

    /**
     * 通过fileId，下载文件
     *
     * @param fileId 文件Id
     * @return ResponseEntity<byte [ ]> response entity
     * @throws IOException e
     */
    public ResponseEntity<byte[]> downloadFileByFileId(Long fileId) throws IOException {
        // 查询
        FileUploadInfo fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(fileId);
        if (fileUploadInfo == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        String fileName = fileUploadInfo.getFileName();
        String filePath = fileUploadInfo.getFilePath();
        // 下载
        return this.downloadFile(fileName, filePath);
    }

    /**
     * 下载文件
     *
     * @param fileName 文件名称
     * @param filePath 文件路径
     * @return ResponseEntity<InputStreamResource>
     * @throws IOException e
     */
    private ResponseEntity<byte[]> downloadFile(String fileName, String filePath) throws IOException {
        // 读取
        byte[] fileBytes = this.getOssFileBody(filePath);
        if (fileBytes == null || fileBytes.length == 0) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + URLEncoder.encode(FilenameUtils.getName(fileName), "utf-8"));
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentLength(fileBytes.length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(fileBytes);
    }

    /**
     * 读取Oss文件Base64
     *
     * @param filePath 文件路径
     * @return String oss file body base 64
     */
    public String getOssFileBodyBase64(String filePath) {
        return Base64.getEncoder().encodeToString(this.getOssFileBody(filePath));
    }

    /**
     * 读取Oss文件
     *
     * @param filePath 文件路径
     * @return byte[]
     */
    public byte[] getOssFileBody(String filePath) {
        OssConfig ossConfig = configs.getOssConfig();
        // 下载
        InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), filePath);
        if (inputStream == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        return FileUtil.tryConvertToByte(inputStream);
    }

    /**
     * 读取Oss文件
     *
     * @param filePath 文件路径
     * @param bucketName bucketName
     * @return byte[]
     */
    public byte[] getOssFileBody(String filePath , String bucketName) {
        OssConfig ossConfig = configs.getOssConfig();
        // 下载
        InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, bucketName, filePath);
        if (inputStream == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        return FileUtil.tryConvertToByte(inputStream);
    }


    /**
     * Excel upload.
     *
     * @param req the req
     */
    public void excelUpload(ExcelDataUploadReq req) {
        String fileIdStr = enAndDecryptionManager.decrypt(req.getFileIdEn());
        if (StringUtils.isBlank(fileIdStr)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        FileUploadInfo fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(Long.parseLong(fileIdStr));
        if (fileUploadInfo == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        OssConfig ossConfig = configs.getOssConfig();
        InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), fileUploadInfo.getFilePath());
        EasyExcel.read(inputStream, getDataClass(req.getTemplateCode()), getExcelListener(req.getTemplateCode())).sheet().doRead();

    }


    /**
     * 获取监听器
     * @param templateCode templateCode
     * @return ReadListener
     */
    private ReadListener getExcelListener(String templateCode) {
        ExcelFileTemplateEnum excelFileTemplateEnum = this.getExcelFileTemplateEnum(templateCode);
        return excelListenerSimpleFactory.getListener(excelFileTemplateEnum);
    }

    private Class getDataClass(String templateCode) {
        return this.getExcelFileTemplateEnum(templateCode).getLineDataClass();
    }

    private ExcelFileTemplateEnum getExcelFileTemplateEnum(String templateCode) {
        ExcelFileTemplateEnum excelFileTemplateEnum = ExcelFileTemplateEnum.getByName(templateCode);
        if (excelFileTemplateEnum == null) {
            throw new CjjClientException(ResponseCode.EXCEL_FILE_TEMPLATE_NOT_EXIST.getCode(), ResponseCode.EXCEL_FILE_TEMPLATE_NOT_EXIST.getMsg());
        }
        return excelFileTemplateEnum;
    }

    /**
     * Template download.
     *
     * @param templateCode the template code
     * @param response     the response
     * @throws IOException the io exception
     */
    public void templateDownload(String templateCode, HttpServletResponse response) throws IOException {
        ExcelFileTemplateEnum excelFileTemplateEnum = ExcelFileTemplateEnum.getByName(templateCode);
        if (excelFileTemplateEnum == null) {
            throw new CjjClientException(ResponseCode.EXCEL_FILE_TEMPLATE_NOT_EXIST.getCode(), ResponseCode.EXCEL_FILE_TEMPLATE_NOT_EXIST.getMsg());
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(excelFileTemplateEnum.getDesc(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        try {
            EasyExcel.write(response.getOutputStream(), excelFileTemplateEnum.getLineDataClass()).autoCloseStream(Boolean.FALSE).sheet("模板")
                    .doWrite(ListUtils.newArrayList());
        } catch (Exception e) {
            // 重置response
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = MapUtils.newHashMap();
            map.put("status", "failure");
            map.put("message", "模板文件下载失败" + e.getMessage());
            response.getWriter().println(JSON.toJSONString(map));
        }


    }

    /**
     * Part upload.
     *
     * @param req the req
     * @return FilePartUploadStartResp
     */
    public FilePartUploadStartResp startChunk(FilePartUploadStartReq req) {
        //第一步先落表
        String uuid = StringConvertUtil.getUUID();
        String ossPath = partUploadManager.getOssPath(req.getFileName(), uuid);
        String upload = partUploadManager.getPartUploadIdNoRedis(ossPath);
        return FilePartUploadStartResp.builder().uploadId(upload).key(ossPath).build();
    }

    /**
     * Part chunk.
     *
     * @param req the req
     * @return FilePartChunkResp
     */
    public FilePartChunkResp chunk(FilePartChunkReq req) {
        // 分片上传
        FilePartChunkResp filePartChunkResp = new FilePartChunkResp();
        PartETag partETag = partUploadManager.chunkFile(req);
        BeanUtil.copyProperties(partETag, filePartChunkResp);
        return filePartChunkResp;
    }

    /**
     * finishChunk.
     *
     * @param req the req
     * @return FilePartUploadStartResp
     */
    public FilePartChunkFinishResp finishChunk(FilePartChunkFinishReq req) {
        // 完成分片上传
        String fileIdEn = partUploadManager.finishChunkFile(req);
        // 返回
        return FilePartChunkFinishResp.builder().value(fileIdEn).build();
    }

    /**
     * getOneByLinkTypeAndLinkId.
     *
     * @param linkType the link type
     * @param linkId   the link id
     * @return FileUploadInfo
     */
    public FileUploadInfo getOneByLinkTypeAndLinkId(String linkType, Long linkId){
        if(Objects.isNull(linkType) || Objects.isNull(linkId)){
            return null;
        }
        FileUploadInfoExample example = new FileUploadInfoExample();
        FileUploadInfoExample.Criteria criteria = example.createCriteria();
        criteria.andLinkIdEqualTo(linkId).andLinkTypeEqualTo(linkType);
        example.setOrderByClause("updated_at desc, id desc");;
        List<FileUploadInfo> fileUploadInfos = fileUploadInfoDAO.selectByExample(example);
        return CollectionUtils.isEmpty(fileUploadInfos) ? null : fileUploadInfos.get(0);
    }

    /**
     * 多个文件上传通用版【文件保存在阿瑞斯系统】
     *
     * @param files    files
     * @param category category
     * @return FileUploadResp
     * @throws IOException the io exception
     */
    public FileUploadResp commonUploadFile(List<MultipartFile> files, String category) throws IOException {
        // 判断文件是否为空
        if (files.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择文件后上传！");
        }
        // 一次最多可上传10个以内的文件
        if (files.size() > 10) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一次最多可上传10个以内的文件，请检查后重试！");
        }
        // 压缩
        byte[] zipFile = Zip4jUtil.zipFiles(files);
        // 上传
        FileUploadReq req = new FileUploadReq();
        req.setCategory(category);
        req.setFile(zipFile);
        req.setFileName(RandomStringUtils.randomAlphabetic(10) + ".zip");
        return systemBasisFeignClient.commonUploadFile(req);
    }

}