package cn.caijiajia.themis.controller.file;

import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.themis.application.service.file.FileService;
import cn.caijiajia.themis.dto.req.file.FilePartChunkFinishReq;
import cn.caijiajia.themis.dto.req.file.FilePartChunkReq;
import cn.caijiajia.themis.dto.req.file.FilePartUploadReq;
import cn.caijiajia.themis.dto.req.file.FilePartUploadStartReq;
import cn.caijiajia.themis.dto.req.law.ExcelDataUploadReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.file.FilePartChunkFinishResp;
import cn.caijiajia.themis.dto.resp.file.FilePartChunkResp;
import cn.caijiajia.themis.dto.resp.file.FilePartUploadStartResp;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * FileController
 *
 * @author shijianpeng
 */
@Api(value = "文件相关接口")
@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {
    @Resource
    private FileService fileService;

    /**
     * Part upload common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "分片上传文件")
    @PostMapping("/part/upload")
    public CommonResp<?> partUpload(@Valid FilePartUploadReq req) {
        return fileService.partUpload(req);
    }

    /**
     * Download file by file id en response entity.
     *
     * @param fileIdEn the file id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ApiOperation(value = "通过fileIdEn，下载文件", notes = "通过fileIdEn，下载文件")
    @GetMapping("/download")
    public ResponseEntity<?> downloadFileByFileIdEn(@RequestParam String fileIdEn) throws IOException {
        return fileService.downloadFileByFileIdEn(fileIdEn);
    }

    /**
     * Download file by token response entity.
     *
     * @param token the token
     * @return the response entity
     * @throws IOException the io exception
     */
    @ApiOperation(value = "通过文件读取Token，下载文件", notes = "通过文件读取Token，下载文件")
    @GetMapping("/download/byToken")
    public ResponseEntity<?> downloadFileByToken(@RequestParam String token) throws IOException {
        return fileService.downloadFileByToken(token);
    }

    /**
     * 所有excel文件上传可使用该接口，实现自定义ReadListener即可
     *
     * @param req the req
     * @return common resp
     */
    @PostMapping("/excel/upload")
    @ApiOperation(value = "通用excel文件数据上传接口", notes = "通用excel文件数据上传接口")
    public CommonResp upload(@Valid @RequestBody ExcelDataUploadReq req) {
        log.info("excelDataUploadReq{}", JSONObject.toJSONString(req));
        fileService.excelUpload(req);
        return CommonResp.ok();
    }

    /**
     * REPAYMENT_STATEMENT "还款流水模板号"
     * LITIGATION_PRESERVATION "诉讼保全模板号"
     * LITIGATION_MEDIATION  "诉讼调解模板号"
     * APPLY_FOR_FILING "申请立案模板号"
     * REGISTERED "已立案模板号"
     * PRESERVATION_IN_LITIGATION "诉中保全模板号"
     * PRE_COURT_MEDIATION "庭前调解模板号"
     * TRIAL_HAS_BEEN_HELD "已开庭模板号"
     * ADJUDGED "已判决模板号"
     * EXECUTED "已执行模板号"
     * RESCINDED "已撤销模板号"
     *
     * @param templateCode the template code
     * @param response     the response
     * @return
     * @throws IOException the io exception
     */
    @ApiOperation(value = "通用模板下载接口", notes = "模板下载")
    @GetMapping("/template/download")
    public void templateDownload(@RequestParam String templateCode, HttpServletResponse response) throws IOException {
         fileService.templateDownload(templateCode,response);
    }

    /**
     * 分片上传文件第一步：获取文件的唯一id
     *
     * @param req 分片上传启动请求
     * @return CommonResp 包含文件唯一id的响应
     */
    @ApiOperation(value = "分片上传文件第一步：获取文件的唯一id")
    @PostMapping("/part/startChunk")
    public CommonResp<FilePartUploadStartResp> startChunk(@Valid @RequestBody FilePartUploadStartReq req) {
        FilePartUploadStartResp resp = fileService.startChunk(req);
        return CommonResp.ok(resp);
    }

    /**
     * 分片上传文件第2步：分块上传
     *
     * @param req 分块上传请求
     * @return CommonResp 分块上传结果
     */
    @ApiOperation(value = "分片上传文件第2步：分块上传")
    @PostMapping("/part/chunk")
    public CommonResp<FilePartChunkResp> chunk(@Valid FilePartChunkReq req) {
        FilePartChunkResp resp = fileService.chunk(req);
        return CommonResp.ok(resp);
    }

    /**
     * 分片上传文件第3步：合并分块数据
     *
     * @param req 合并分块请求
     * @return CommonResp 合并结果
     */
    @ApiOperation(value = "分片上传文件第3步：合并分块数据")
    @PostMapping("/part/finishChunk")
    public CommonResp<FilePartChunkFinishResp> finishChunk(@Valid @RequestBody FilePartChunkFinishReq req) {
        FilePartChunkFinishResp resp = fileService.finishChunk(req);
        return CommonResp.ok(resp);
    }

    /**
     * 多个文件上传通用版【文件保存在阿瑞斯系统】
     *
     * @param files    files
     * @param category 目录
     * @return FileUploadResp
     * @throws IOException the io exception
     */
    @ApiOperation(value = "多个文件上传通用版【文件保存在阿瑞斯系统】", notes = "多个文件上传通用版【文件保存在阿瑞斯系统】")
    @PostMapping("/multiple/commonUploadFile")
    public FileUploadResp commonUploadFile(@RequestPart("files") List<MultipartFile> files,
                                           @RequestParam("category") String category) throws IOException {
        return fileService.commonUploadFile(files, category);
    }

}
