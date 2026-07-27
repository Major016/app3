package cn.caijiajia.collectionmeasure.controller.perform;

import cn.caijiajia.collectionmeasure.application.service.perform.BehaviorService;
import cn.caijiajia.collectionmeasure.application.utils.OssUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;

@RestController
@Api(value = "奖惩")
@RequestMapping("/behavior")
public class BehaviorController {

    @Autowired
    private BehaviorService behaviorService;

    @Value("${collectionmeasure.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssUtil ossUtil;

    @ApiOperation("奖惩查询")
    @GetMapping("/list")
    public CommonResult<PageResponse> list(@Valid BehaviorListReq req){
        PageResponse list = behaviorService.list(req);
        return CommonResult.ok(list);
    }

    @ApiOperation("奖惩添加")
    @PostMapping("/add")
    public CommonResult add(@Valid @RequestBody BehaviorAddReq req){
        behaviorService.add(req);
        return CommonResult.ok();
    }

    @ApiOperation("奖惩修改")
    @PostMapping("/update")
    public CommonResult update(@Valid @RequestBody BehaviorUpdateReq req){
        behaviorService.update(req);
        return CommonResult.ok();
    }

    @ApiOperation("奖惩删除")
    @PostMapping("/delete")
    public CommonResult delete(@Valid @RequestBody BehaviorDelReq req){
        behaviorService.delete(req);
        return CommonResult.ok();
    }

    @ApiOperation("奖惩批量删除")
    @PostMapping("/batchDelete")
    public CommonResult batchDelete(@Valid @RequestBody BehaviorBatchDelReq req){
        behaviorService.batchDelete(req);
        return CommonResult.ok();
    }

    @ApiOperation("奖惩导入")
    @PostMapping("/import")
    public CommonResult behaviorImport(@RequestPart(value = "file") MultipartFile file) throws IOException {
         behaviorService.behaviorImport(file);
        return CommonResult.ok();
    }

    /**
     * 奖惩员工查询
     * @param employeeNo 工号
     * @param dealDate 时间
     * @param tenantCode 业务线
     * @return  CommonResult<List<QueryUserInfoResp>>
     */
    @ApiOperation("奖惩员工查询")
    @GetMapping("/queryUserInfo")
    public CommonResult<List<QueryUserInfoResp>> queryUserInfo(@RequestParam("employeeNo") String employeeNo,
                                                               @RequestParam("dealDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date dealDate,
                                                               @RequestParam(name = "tenantCode", required = false) String tenantCode) {
        List<QueryUserInfoResp> res = behaviorService.queryUserInfo(employeeNo, dealDate, tenantCode);
        return CommonResult.ok(res);
    }


    @ApiModelProperty("奖惩模板文件下载")
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) throws IOException {
        InputStream inputStream = ossUtil.tryDownloadFile(Constants.HUAN_BEI, bucketName, Constants.FOLDER_NAME, fileName);
        OutputStream out = response.getOutputStream();
        byte[] bytes = IOUtils.toByteArray(inputStream);
        response.reset();
        response.setContentType("application/octet-stream; charset=utf-8");
        response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(fileName, "utf-8"));
        out.write(bytes);
        out.flush();
        inputStream.close();
        out.close();
    }

    @ApiModelProperty("奖惩模板文件上传")
    @PostMapping("/upload")
    public boolean upload(@RequestPart(value = "file") MultipartFile file) {
        return ossUtil.tryUploadFile(Constants.HUAN_BEI, bucketName, Constants.FOLDER_NAME, file);
    }
}
