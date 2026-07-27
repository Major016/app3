package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.FileUploadReq;
import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.dto.resp.person.AddPersonUploadResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.service.UploadFileService;
import cn.fintecher.fplms.service.utils.FeignClientUtils;
import cn.fintecher.fplms.service.utils.RandomValue;
import cn.fintecher.fplms.service.utils.ZipUtil;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author Created by ChenChang on 2017/12/26.
 */
@RestController
@RequestMapping("/api/uploadFileController")
@Api(value = "文件上传")
public class UploadFileController {

    private static final String DOWNLOAD_MESSAGE = "开始下载文件";
    private static final Logger logger = LoggerFactory.getLogger(UploadFileController.class);
    @Autowired
    private UploadFileService uploadFileService;

    @Value("${file.dir}")
    private String fileDir;
    @Value("${file.base.url}")
    private String baseUrl;

    @Value("${ares.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssService ossService;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    @ApiOperation(value = "文件上传", notes = "文件上传")
    @PostMapping("/uploadLocal")
    public ResponseEntity<UploadFile> upload(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            UploadFile uploadFile = uploadFileService.fileUpload(file);
            uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
            uploadFile.setFiledId(String.valueOf(uploadFile.getId()));
            return ResponseEntity.ok().body(uploadFile);
        } catch (Exception e) {
            if (e instanceof CjjException) {
                throw e;
            }
            logger.error("error", e);
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "文件上传", notes = "文件上传")
    @PostMapping("/upload")
    public ResponseEntity<Void> fileUpload(@RequestParam("file") MultipartFile file) {
        try {
            uploadFileService.fileUploadOss(file);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "通过文件名下载文件", notes = "通过文件名下载文件")
    @GetMapping("/getFile/{fileName}")
    public void getFile(@PathVariable String fileName, HttpServletResponse response) {
        logger.debug(DOWNLOAD_MESSAGE);
        try {
            fileName=URLDecoder.decode(fileName.substring(0,fileName.lastIndexOf(".")), "utf-8")+
                    fileName.substring(fileName.lastIndexOf("."));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        response.setContentType("application/octet-stream;charset=utf-8");
        try {
            response.setHeader("Content-Disposition", String.format("attachment; filename=\"%s\"",
                    new String(fileName.getBytes("UTF-8"), "iso-8859-1")));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        ServletOutputStream out;
        try {
            InputStream inputStream = uploadFileService.downOss(fileName);
            out = response.getOutputStream();
            int b = 0;
            byte[] buffer = new byte[1024];
            while ((b = inputStream.read(buffer)) != -1) {
                out.write(buffer, 0, b);
            }
            inputStream.close();
            out.close();
            out.flush();
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @ApiOperation(value = "文件上传指定文件名", notes = "文件上传")
    @PostMapping("/uploadByName")
    public ResponseEntity<UploadFile> fileUploadByName(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            UploadFile uploadFile = uploadFileService.fileUploadName(file);
            uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
            return ResponseEntity.ok().body(uploadFile);
        } catch (Exception e) {
            if (e instanceof CjjException) {
                throw e;
            }
            logger.error("error", e);
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "通过文件名下载文件", notes = "通过文件名下载文件")
    @GetMapping("/getFile1/{fileName}")
    public void getFile1(@PathVariable String fileName, HttpServletResponse response) {
        logger.debug(DOWNLOAD_MESSAGE);
        try {
            fileName=URLDecoder.decode(fileName.substring(0,fileName.lastIndexOf(".")), "utf-8")+
                    fileName.substring(fileName.lastIndexOf("."));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        File file = new File(fileDir + "/" + fileName);
        response.setContentType("application/octet-stream;charset=utf-8");
        try {
            response.setHeader("Content-Disposition", String.format("attachment; filename=\"%s\"",
                    new String(fileName.getBytes("UTF-8"), "iso-8859-1")));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        ServletOutputStream out;
        try {
            FileInputStream inputStream = new FileInputStream(file);
            out = response.getOutputStream();
            int b = 0;
            byte[] buffer = new byte[1024];
            while ((b = inputStream.read(buffer)) != -1) {
                out.write(buffer, 0, b);
            }
            inputStream.close();
            out.close();
            out.flush();

        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @ApiOperation(value = "通过文件ID载文件", notes = "通过文件ID载文件")
    @GetMapping("/getFileStreamById/{fileId}")
    public ResponseEntity<Void> getFileStreamById(@PathVariable Long fileId, HttpServletResponse response) {
        logger.debug(DOWNLOAD_MESSAGE);
        uploadFileService.getFileStreamById(fileId, response);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "通过文件ID下载文件", notes = "通过文件ID下载文件")
    @GetMapping("/getFileById/{fileId}")
    public ResponseEntity<String> getFileById(@PathVariable Long fileId) {
        logger.debug(DOWNLOAD_MESSAGE);
        try {
            File file = uploadFileService.findOneFileById(fileId);
            return ResponseEntity.ok().body(file.getPath());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new CjjServerException(ErrorResponseConstant.GET_FILE_ERROR_CODE,
                    ErrorResponseConstant.GET_FILE_ERROR_MSG);
        }

    }

    @ApiOperation(value = "按ID查询", notes = "按ID查询")
    @GetMapping("/getUploadFile/{id}")
    public ResponseEntity<UploadFile> getUploadFile(@PathVariable Long id) {
        logger.debug("REST request to get UploadFile : {}", id);
        UploadFile uploadFile = uploadFileService.findOne(id);
        uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
        return Optional.ofNullable(uploadFile)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @ApiOperation(value = "通过Ids批量获取文件信息", notes = "通过Ids批量获取文件信息")
    @GetMapping("/getAllUploadFileByIds/{ids}")
    public ResponseEntity<List<UploadFile>> getAllUploadFileByIds(@PathVariable String ids) {
        logger.debug("REST request to get UploadFile : {}", ids);
        List<UploadFile> uploadFiles = uploadFileService.findAllByIds(ids);
        return ResponseEntity.ok().body(uploadFiles);
    }

    @ApiOperation(value = "通过Ids批量删除文件信息", notes = "通过Ids批量删除文件信息")
    @GetMapping("/deleteAllByIds")
    public ResponseEntity<Void> deleteAllByIds(@RequestParam List<Long> fileIds) {
        logger.debug("REST request to deleteAllByIds : {}", fileIds);
        uploadFileService.deleteAllByIds(fileIds);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "通过id删除指定文件", notes = "通过id删除指定文件")
    @GetMapping("/deleteById")
    public ResponseEntity<Void> deleteById(@RequestParam Long fileId) {
        logger.debug("REST request to deleteById : {}", fileId);
        uploadFileService.deleteById(fileId);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "案件附件文件批量上传", notes = "案件附件文件批量上传")
    @PostMapping("/caseFileUpload")
    public UploadFile caseFileUpload(@RequestParam String filePath) throws Exception {
        try {
            File file = new File(filePath);
            InputStream inputStream = new FileInputStream(file);
            UploadFile uploadFile = uploadFileService.fileUpload(inputStream, file.getName());
            uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
            return uploadFile;
        } catch (Exception e) {
            if (e instanceof CjjException) {
                throw e;
            }
            logger.error("error,filePath:{}", filePath, e);
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "通过文件Name下载文件", notes = "通过文件Name下载文件")
    @GetMapping("/getFileStreamByName/{fileName}")
    public void getFileStreamByIdApk(@PathVariable String fileName, HttpServletResponse response) {
        File file = new File(fileDir + "/apk/" + fileName);
        response.setContentType("multipart/form-data");
        try {
            response.setHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(file.getName(), "utf-8"));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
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
            logger.error(e.getMessage(), e);
        } finally {
            try {
                if (Objects.nonNull(inputStream)) {
                    inputStream.close();
                }
                if (Objects.nonNull(out)) {
                    out.close();
                }
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    /**
     * 根据ID获取文件对象
     */
    @GetMapping("/getFileStreamById")
    @ApiOperation(value = "根据ID获取文件流", notes = "根据ID获取文件流")
    public ResponseEntity<File> getFileStreamById(@RequestParam(value = "fileId") Long fileId) {
        File file = uploadFileService.findOneFileById(fileId);
        return ResponseEntity.ok().body(file);
    }

    @ApiOperation(value = "试跑文件下载", notes = "试跑文件下载")
    @GetMapping("/tryFileDownByOss/{fileName}")
    public void tryFileDown(@PathVariable String fileName,HttpServletResponse response){
         uploadFileService.downLoad(fileName,response);
    }

    private UploadFile uploadFile;



    @ApiOperation(value = "文件上传", notes = "文件上传")
    @PostMapping("/uploadFile")
    public ResponseEntity<UploadFile> uploadFile(@RequestParam("file") MultipartFile file,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        try {
            logger.info("开始上传{}", userModel.getUserId());
            String extensionName = "xlsx";
            String fileName = RandomValue.getFileName(userModel.getUserId(), 18);
            String objectName = fileName +  "." + extensionName;
            //文件上传
            File ossFile = new File(file.getOriginalFilename());
            FileUtils.copyInputStreamToFile(file.getInputStream(), ossFile);
            Boolean isSuccess = ossService.uploadFile(bucketName, Constant.OSS_PATH + fileName +  "." + extensionName, ossFile);
            if (isSuccess) {
                uploadFile = uploadFileService.saveUploadFile(Long.parseLong(fileName), objectName, file.getOriginalFilename(), extensionName);
                uploadFile.setFiledId(String.valueOf(uploadFile.getId()));
            }
            logger.info("Test,上传完成{}", uploadFile.getUrl());
            return ResponseEntity.ok().body(uploadFile);
        } catch (Exception e) {
            logger.error("error", e);
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }


    @ApiOperation(value = "工作手机导入模板文件上传", notes = "工作手机导入模板文件上传")
    @PostMapping("/uploadFileOss")
    public ResponseEntity uploadFileOss(@RequestParam("file") MultipartFile file) {
            File ossFile = new File(file.getOriginalFilename());
        try {
            FileUtils.copyInputStreamToFile(file.getInputStream(), ossFile);
        } catch (IOException e) {
            throw new CjjServerException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
        //文件上传
        Boolean isSuccess = ossService.uploadFile(bucketName, Constant.WORK_PHONE_PATH,ossFile);
        if(isSuccess){
            return ResponseEntity.ok().body(null);
        }else {
            throw new CjjClientException(ErrorResponseConstant.FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.FILE_UPLOAD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "工作手机导入模板文件下载", notes = "工作手机导入模板文件下载")
    @GetMapping("/downloadFileOss/{fileName}")
    public ResponseEntity downloadFileOss(@PathVariable String fileName, HttpServletResponse response) {
        //文件下载
        InputStream inputStream = ossService.downloadFile(bucketName, Constant.WORK_PHONE_PATH + "/" +fileName);
        OutputStream out = null;
        try {
            out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+URLEncoder.encode(fileName, "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            logger.error("工作手机导入模板文件下载失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("下载失败！");
        }finally {
            if(Objects.nonNull(inputStream)){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * 文件上传
     *
     * @param file          file
     * @param category      category
     * @param userModel     userModel
     * @return ResponseEntity<AddPersonUploadResp>
     */
    @ApiOperation(value = "文件上传", notes = "文件上传")
    @PostMapping("/uploadFileStandard")
    public ResponseEntity<AddPersonUploadResp> uploadFileStandard(@RequestPart("file") MultipartFile file,
                                                                  @RequestParam("category") String category,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {

        //后缀
        uploadFileService.checkFile(file);
        return ResponseEntity.ok().body(caseInfoFeignClient.uploadAddPersonContact(file,category,userModel.getToken()));
    }

    @ApiOperation(value = "文件上传通用版", notes = "文件上传通用版")
    @PostMapping("/commonUploadFile")
    public ResponseEntity<FileResp> commonUploadFile(@RequestPart("file") MultipartFile file,
                                                       @RequestParam("category") String category,
                                                       @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {

        return ResponseEntity.ok().body(systemBasisFeignClient.commonUploadFile(file,category,userModel.getToken()));
    }

    /**
     * 多个文件上传通用版
     *
     * @param files     files
     * @param category  目录
     * @param userModel userModel
     * @return FileUploadResp
     */
    @ApiOperation(value = "多个文件上传通用版", notes = "多个文件上传通用版")
    @PostMapping("/multiple/commonUploadFile")
    public FileUploadResp commonUploadFile(@RequestPart("files") List<MultipartFile> files,
                                           @RequestParam("category") String category,
                                           @ApiParam(hidden = true) @CurrentOperator UserModel userModel) throws IOException {
        if (files.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择文件后上传！");
        }
        if (files.size() > 10) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一次最多可上传10个以内的文件，请检查后重试！");
        }
        // 压缩
        byte[] zipFile = ZipUtil.zipFiles(files);
        // 上传
        FileUploadReq req = new FileUploadReq();
        req.setCategory(category);
        req.setFile(zipFile);
        req.setFileName(RandomStringUtils.randomAlphabetic(10) + ".zip");
        return systemBasisFeignClient.commonUploadFile(req);
    }

    /**
     * 通过加密id获取文件(相似度查询表)
     * @return String
     */
    @ApiOperation(value = "通过加密id获取文件(相似度查询表)", notes = "通过加密id获取文件(相似度查询表)")
    @GetMapping("/getFileBySimilarityId/{id}")
    public String getFileById(@PathVariable String id) {
        return systemBasisFeignClient.getFileBySimilarityId(id);
    }

    /**
     * 基础下载oss文件，base64版
     * @param fileIdEn  fileIdEn
     * @param category  category
     * @return String
     */
    @ApiOperation("基础下载oss文件，base64版")
    @GetMapping("/commonDownloadForBase64")
    String commonDownloadForBase64(@RequestParam("fileIdEn") String fileIdEn,
                                   @RequestParam("category") String category){
        return systemBasisFeignClient.commonDownloadForBase64(fileIdEn,category);
    }


}
