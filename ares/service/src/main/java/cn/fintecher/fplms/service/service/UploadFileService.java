package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.Snowflake;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.common.UploadLocalFile;
import cn.fintecher.fplms.entity.domain.PlcCollectionFileInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.PlcCollectionFileInfoRepository;
import cn.fintecher.fplms.service.repository.UploadLocalFileRepository;
import com.google.common.base.Splitter;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author Created by ChenChang on 2017/12/26.
 */
@Service("uploadFileService")
public class UploadFileService {
    private final Logger log = LoggerFactory.getLogger(UploadFileService.class);
    @Autowired
    private UploadLocalFileRepository uploadLocalFileRepository;
    @Value("${file.dir}")
    private String fileDir;

    @Value("${file.base.url}")
    private String baseUrl;
    @Value("${ares.oss.bucketName}")
    private String bucketName;

    @Autowired
    private Snowflake snowflake;

    @Autowired
    private OssService ossService;

    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;

    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20MB

    public UploadFile findOne(Long id) {
        UploadLocalFile localFile = uploadLocalFileRepository.findById(id).get();
        UploadFile uploadFile = new UploadFile();
        MyBeanUtils.copyProperties(localFile, uploadFile);
        uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
        return uploadFile;
    }

    public List<UploadFile> findAllByIds(String ids) {
        List<UploadFile> uploadFiles = new ArrayList<>();
        Splitter splitter = Splitter.on(",").trimResults();
        List<String> fileIds = splitter.splitToList(ids).stream().filter(id -> !"".equals(id)).collect(Collectors.toList());
        List<UploadLocalFile> uploadLocalFiles = uploadLocalFileRepository.findAllById(fileIds.stream().map(e -> Long.parseLong(e)).collect(Collectors.toList()));
        for (UploadLocalFile uploadLocalFile : uploadLocalFiles) {
            UploadFile uploadFile = new UploadFile();
            MyBeanUtils.copyProperties(uploadLocalFile, uploadFile);
            uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
            uploadFiles.add(uploadFile);
        }
        return uploadFiles;
    }

    public File findOneFileById(Long id) {
        UploadFile uploadFile = findOne(id);
        File file = new File(fileDir + "/" + uploadFile.getFileName());
        return file;
    }

    public UploadFile fileUpload(MultipartFile file) throws Exception {
        UploadFile uploadFile = fileUpload(file.getInputStream(), file.getOriginalFilename());
        uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
        log.info("文件信息,{}", uploadFile.getUrl());
        return uploadFile;

    }
    public Boolean fileUploadOss(MultipartFile file) throws Exception {
        log.info("上传文件名,{}", file.getOriginalFilename());
        File ossFile = new File(file.getOriginalFilename());
        FileUtils.copyInputStreamToFile(file.getInputStream(), ossFile);
        //文件上传
        Boolean isSuccess=ossService.uploadFile(bucketName, Constant.OSS_PATH,ossFile);
        log.info("上传文件是否成功,{}", isSuccess);
        return true;
    }

    /**
     * 检查文件后缀名
     * @param file file
     */
    public void checkFile(MultipartFile file) {

        long fileSize = file.getSize(); // 获取文件大小（字节）
        ; // 判断是否超过限制
        if (fileSize > MAX_FILE_SIZE) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件大小不能大于20M");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.FILE_SUFFIX_ERROR_CODE, ErrorResponseConstant.FILE_SUFFIX_ERROR_MSG);
        }
        // 找到最后一个 "." 的位置
        int lastIndex = fileName.lastIndexOf(".");

        String suffix = "";
        // 如果文件名中包含 "." 且不在开头或结尾
        if (lastIndex != -1 && lastIndex < fileName.length() - 1) {
            suffix = fileName.substring(lastIndex + 1).toLowerCase(); // 返回后缀名并转为小写
        } else {
            throw new CjjClientException(ErrorResponseConstant.FILE_SUFFIX_ERROR_CODE, ErrorResponseConstant.FILE_SUFFIX_ERROR_MSG);
        }
        List<String> fileSuffixWhiteList = Lists.newArrayList("jpg","png","jpeg");
        if(!fileSuffixWhiteList.contains(suffix)){
            throw new CjjClientException(ErrorResponseConstant.FILE_SUFFIX_ERROR_CODE, ErrorResponseConstant.FILE_SUFFIX_ERROR_MSG);
        }
    }

    public InputStream downOss(String fileName) {
        log.info("下载文件名,{}/{}", Constant.OSS_PATH, fileName);
        //文件下载
        InputStream input = ossService.downloadFile(bucketName, Constant.OSS_PATH + "/" +fileName);
        return input;
    }
    public UploadFile fileUploadName(MultipartFile file) throws Exception {
        UploadFile uploadFile = fileUploadName(file.getInputStream(), file.getOriginalFilename());
        uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
        log.info("文件信息,{}", uploadFile.getUrl());
        return uploadFile;

    }

    public UploadFile fileUpload(InputStream inputStream, String originalName) throws Exception {
        String extensionName = originalName.substring(originalName.lastIndexOf(".") + 1);
        Long fileId = snowflake.next();
        String fileName = fileId + "." + extensionName;
        saveToDisk(inputStream, extensionName, String.valueOf(fileId));
        UploadFile uploadFile = saveUploadFile(fileId, fileName, originalName, extensionName);
        inputStream.close();
        return uploadFile;

    }
    public UploadFile fileUploadName(InputStream inputStream, String originalName) throws Exception {
        String extensionName = originalName.substring(originalName.lastIndexOf(".") + 1);
        Long fileId = snowflake.next();
        String fileName = originalName;
        saveToDisk(inputStream, extensionName, String.valueOf(originalName.substring(0,originalName.lastIndexOf("."))));
        UploadFile uploadFile = saveUploadFile(fileId, fileName, originalName, extensionName);
        inputStream.close();
        return uploadFile;

    }

    /**
     * 文件写入硬盘
     *
     * @param inputStream
     * @param extensionName
     * @param fileId
     * @throws IOException
     */
    private void saveToDisk(InputStream inputStream, String extensionName, String fileId) throws Exception {
        File outFile = null;
        OutputStream ot = null;
        try {
            outFile = new File(fileDir);
            if (!outFile.exists()) {
                outFile.mkdirs();
            }
            String fileName = fileId + "." + extensionName;
            ot = new FileOutputStream(fileDir + "/" + fileName);
            byte[] buffer = new byte[1024];
            int len;
            while ((-1 != (len = inputStream.read(buffer)))) {
                ot.write(buffer, 0, len);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new CjjServerException(ErrorResponseConstant.FILE_SAVE_DISK_ERROR_CODE, ErrorResponseConstant.FILE_SAVE_DISK_ERROR_MSG);
        } finally {
            if (Objects.nonNull(ot)) {
                ot.close();
            }
        }
    }

    /**
     * 保存文件记录到数据库
     *
     * @param fileId
     * @param fileName
     * @param originalName
     * @param extensionName
     * @return
     */
    public UploadFile saveUploadFile(Long fileId, String fileName, String originalName, String extensionName) throws Exception {
        UploadLocalFile uploadFile = new UploadLocalFile();
        uploadFile.setOriginalName(originalName);
        uploadFile.setExtensionName(extensionName);
        uploadFile.setFileName(fileName);
        uploadFile.setId(fileId);
        uploadFile.setUrl(Constant.OSS_PATH + fileName);
        uploadFile.setTimeCreated(ZwDateUtil.getNowDateTime());
        UploadLocalFile localFile = uploadLocalFileRepository.save(uploadFile);
        UploadFile file = new UploadFile();
        MyBeanUtils.copyProperties(localFile, file);
        return file;
    }

    /**
     * 批量删除文件
     *
     * @param ids
     */
    public void deleteAllByIds(List<Long> ids) {
        List<UploadLocalFile> uploadLocalFiles = uploadLocalFileRepository.findAllById(ids);
        uploadLocalFiles.forEach(e -> {
            File file = new File(fileDir + "/" + e.getFileName());
            if (file.isFile() && file.exists()) {
                try {
                    Files.delete(Paths.get(fileDir + "/" + e.getFileName()));
                    log.debug("文件删除成功！");
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        });
        uploadLocalFileRepository.deleteInBatch(uploadLocalFiles);
    }

    /**
     * 通过id删除文件
     *
     * @param fileId
     */
    public void deleteById(Long fileId) {
        Optional<UploadLocalFile> uploadLocalFile = uploadLocalFileRepository.findById(fileId);
        if (uploadLocalFile.isPresent()) {
            File file = new File(fileDir + "/" + uploadLocalFile.get().getFileName());
            if (file.isFile() && file.exists()) {
//                boolean delete = file.delete();
//                if (delete) {
                try {
                    Files.delete(Paths.get(fileDir + "/" + uploadLocalFile.get().getFileName()));
                    log.debug("文件删除成功！");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            uploadLocalFileRepository.delete(uploadLocalFile.get());
        }
    }

    /**
     * 获取文件流
     */
    public void getFileStreamById(Long fileId, HttpServletResponse response){
        UploadFile uploadFile = findOne(fileId);
        if (Objects.isNull(uploadFile)) {
            throw new CjjClientException(ErrorResponseConstant.GET_FILE_NOT_EXIST_CODE,
                    ErrorResponseConstant.GET_FILE_NOT_EXIST_MSG);
        }
        if (Objects.equals(uploadFile.getExtensionName(), "avi") || Objects.equals(uploadFile.getExtensionName(), "mp4") || Objects.equals(uploadFile.getExtensionName(), "wmv")) {
            byte[] bytes = file2byte(fileDir + "/" + uploadFile.getFileName());
            response.setContentType("application/octet-stream");
            if (null != bytes && bytes.length > 0){
                response.setContentLength(bytes.length);
            }
            try {
                response.getOutputStream().write(bytes);
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
        } else {
            File file = new File(fileDir + "/" + uploadFile.getFileName());
            response.setContentType("multipart/form-data");
            try {
                response.setHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(uploadFile.getOriginalName(), StandardCharsets.UTF_8.toString()));
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
            ServletOutputStream out = null;
            FileInputStream inputStream = null;
            try {
                inputStream = new FileInputStream(file);
                out = response.getOutputStream();
                int b = 0;
                byte[] buffer = new byte[1024];
                while (b != -1) {
                    b = inputStream.read(buffer);
                    out.write(buffer, 0, b);
                }
                out.flush();
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            } finally {
                try {
                    if (Objects.nonNull(inputStream)) {
                        inputStream.close();
                    }
                    if (Objects.nonNull(out)) {
                        out.close();
                    }
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }

    private byte[] file2byte(String filePath) {
        byte[] buffer = null;
        try {
            File file = new File(filePath);
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            bos.close();
            buffer = bos.toByteArray();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return buffer;
    }

    public void downLoad(String fileName,HttpServletResponse response){
        try {
            fileName= URLDecoder.decode(fileName.substring(0,fileName.lastIndexOf(".")), "utf-8")+
                    fileName.substring(fileName.lastIndexOf("."));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        InputStream inputStream = ossService.downloadFile(bucketName,Constant.OSS_PATH + "/" + fileName);
        try {
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+URLEncoder.encode(fileName, "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
            log.info("试跑文件：{}下载失败",fileName);
        }finally {
            if (inputStream!=null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
   }

    /**
     * convertBase64ToMultipartFile
     * @param base64String base64String
     * @param filename filename
     * @return MultipartFile
     */
    public MultipartFile convertBase64ToMultipartFile(String base64String, String filename) {
        byte[] fileContent = java.util.Base64.getDecoder().decode(base64String);
        return new MockMultipartFile(filename, fileContent);
    }

    /**
     * commonFileUpload
     * @param file file
     * @param category category
     * @param token token
     */
    public FileResp commonFileUpload(MultipartFile file, String category, String token ){
         return systemBasisFeignClient.commonUploadFile(file, category, token);
    }
}
