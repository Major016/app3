package cn.caijiajia.aresplus.controller.file;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.FileService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.CallRecordFileReq;
import cn.caijiajia.aresplus.dto.req.FileUnionReq;
import cn.caijiajia.aresplus.dto.req.FileUploadReq;
import cn.caijiajia.aresplus.dto.resp.CommonDownLoadResp;
import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * 文件处理器
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private FileService fileService;

    /**
     * 通用文件上传方法
     *
     * @param file 文件对象，用于接收上传的文件
     * @return 返回文件响应对象，包含上传文件的相关信息
     */
    @ApiOperation("基础上传文件")
    @PostMapping("/commonUploadFile")
    public FileResp commonUploadFile(@RequestPart("file") MultipartFile file,
                                     @RequestParam("category") String category,
                                     @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        return fileService.commonUploadFile(file, category, userModel);
    }

    @ApiOperation("基础下载oss文件")
    @GetMapping("/commonDownloadByFileIdEnWithOss")
    public void commonDownloadByFileIdEnWithOss(@RequestParam("fileIdEn") String fileIdEn,
                                                @RequestParam("category") String category,
                                                HttpServletResponse response) {
        fileService.commonDownloadByFileIdEnWithOss(fileIdEn, category, response);
    }

    /**
     * 通用文件上传方法【字节流】
     *
     * @param req req
     * @return 返回文件响应对象，包含上传文件的相关信息
     */
    @ApiOperation("基础上传文件")
    @PostMapping("/commonUploadFile/byte")
    public FileUploadResp commonUploadFile(@Valid @RequestBody FileUploadReq req) {
        return fileService.commonUploadFile(req);
    }

    /**
     * 流方式下载录音文件
     *
     * @param req req
     * @return CommonDownLoadResp
     */
    @ApiOperation(value = "流方式下载录音文件", notes = "流方式下载录音文件")
    @PostMapping(value = "/getCallRecordFile")
    public CommonDownLoadResp getCallRecordFile(@RequestBody CallRecordFileReq req) {
        if (Objects.isNull(req)) {
            return null;
        }
        return fileService.getCallRecordFileToId(req);
    }

    /**
     * 上传文件关联行为
     * @param req FileUnionReq
     * @return Boolean
     */
    @ApiOperation("上传文件关联行为")
    @PostMapping("/commonFileUnionFileCategory")
    public Boolean commonFileUnionFileCategory(@Valid @RequestBody FileUnionReq req) {
        return fileService.commonFileUnionFileCategory(req);
    }


    /**
     * 通过加密id获取文件(相似度查询表)
     * @param fileIdEn fileIdEn
     */
    @ApiOperation("通过加密id获取文件(相似度查询表)")
    @GetMapping("/getFileBySimilarityId")
    public String getFileBySimilarityId(@RequestParam("fileIdEn") String fileIdEn) {
        return fileService.getFileBySimilarityId(fileIdEn);
    }

    /**
     * 通过关联id获取文件数据
     * @param unionId   unionId
     * @param category  category
     * @return String
     */
    @ApiOperation("通过关联id获取文件数据")
    @GetMapping("/findOneByUnionIdAndCategory")
    public String findOneByUnionIdAndCategory(@RequestParam("unionId") Long unionId, @RequestParam("category")String category) {
        return fileService.findOneByUnionIdAndCategory(unionId, category);
    }

    /**
     * 基础下载oss文件，base64版
     * @param fileIdEn fileIdEn
     * @param category category
     * @return String
     */
    @ApiOperation("基础下载oss文件，base64版")
    @GetMapping("/commonDownloadForBase64")
    public String commonDownloadForBase64(@RequestParam("fileIdEn") String fileIdEn,
                                                @RequestParam("category") String category) {
        return fileService.commonDownloadForBase64(fileIdEn, category);
    }

//    @ApiOperation("基础下载文件")
//    @GetMapping("/test")
//    public void test(@RequestParam("fileName") String fileName,
//                                                @RequestParam("url") String url) {
//        fileService.test(fileName, url);
//    }
//
//    @ApiOperation("基础下载文件")
//    @GetMapping("/testdown")
//    public void testdown(@RequestParam("id") Long id,
//                     @RequestParam("category") String url,
//                     HttpServletResponse response) {
//        fileService.downloadFile(id, FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode(), response);
//    }
}
