package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.personmgm.BatchStopReq;
import cn.caijiajia.aresplus.dto.req.personmgm.RuleConfigReq;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleTaskResponse;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.dto.resp.userManage.SubDepartmentResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.PersonManageStopTaskRequest;
import cn.fintecher.fplms.service.model.response.PageDataResponse;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping()
@Api(value = "人员管理自动化转发")
@Slf4j
public class PersonMgmController {

    @Autowired
    public AresPlusFeignClient feignClient;
    @Resource
    public SystemBasisFeignClient systemBasisFeignClient;

    @ApiOperation(value = "保存规则配置", notes = "保存规则配置项")
    @PostMapping(value = "/api/aresplus/peopleManage/ruleConfig/save")
    public ResponseEntity<Object> saveRuleConfig(@RequestBody RuleConfigReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        return feignClient.saveRuleConfig(req, userModel.getToken());
    }

    @ApiOperation(value = "查询规则配置", notes = "查询规则配置项")
    @GetMapping(value = "/api/aresplus/peopleManage/ruleConfig/query")
    public ResponseEntity<?> queryRuleConfig(Pageable pageable,
                                             @RequestParam(required = false, value = "allSize", defaultValue = "") Integer allSize,
                                             @RequestParam(required = false, defaultValue = "") String ruleName,
                                             @RequestParam(required = false, defaultValue = "") String ruleConfigType,
                                             @RequestParam(required = false, defaultValue = "") String status,
                                             @RequestParam(required = false, defaultValue = "") String bpmSecondCategory,
                                             @RequestParam(required = false, defaultValue = "") String bpmThirdCategory){
        int pageNumber = pageable.getPageNumber();
        int pageSize = 0;
        pageSize =  allSize != null ? allSize : pageable.getPageSize();

        ResponseEntity<PageInfo<RuleConfigResponse>> responseEntity =
                feignClient.queryRuleConfig(pageNumber, pageSize, ruleName, ruleConfigType, status, bpmSecondCategory, bpmThirdCategory);

        PageInfo<RuleConfigResponse> response = responseEntity.getBody();

        PageDataResponse<RuleConfigResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());

        return ResponseEntity.ok(pageDataResponse);
    }

    @ApiOperation(value = "编辑规则配置", notes = "编辑规则配置项")
    @PostMapping(value = "/api/aresplus/peopleManage/ruleConfig/update")
    public ResponseEntity<Object> updateRuleConfig(@RequestBody RuleConfigReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        return  feignClient.updateRuleConfig(req, userModel.getToken());
    }

    @ApiOperation(value = "批量停用规则配置", notes = "批量停用规则配置项")
    @PostMapping(value = "/api/aresplus/peopleManage/ruleConfig/batchStop")
    public ResponseEntity<Object> batchStopRuleConfig(@RequestBody BatchStopReq batchStopReq, @ApiIgnore @CurrentOperator UserModel userModel){
        return feignClient.batchStopRuleConfig(batchStopReq, userModel.getToken());
    }

    @ApiOperation(value = "复制规则配置", notes = "复制规则配置")
    @GetMapping(value = "/api/aresplus/peopleManage/ruleConfig/copy")
    public ResponseEntity<RuleConfigResponse> copyRuleConfig(@RequestParam("ruleConfigId") Long ruleConfigId){
        return  feignClient.copyRuleConfig(ruleConfigId);
    }

    @PostMapping("/api/aresplus/peopleManage/ruleConfig/importSchedulingTemplate")
    @ApiOperation(value = "文件校验", notes = "上传文件校验")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> importSchedulingTemplate(@RequestParam(value = "file") MultipartFile multipartFile,
                                                                        @RequestParam(value = "itemCode") String itemCode,
                                                                        @RequestParam(value = "primaryUsersNames", required = false) List<String> primaryUsersNames,
                                                                        @RequestParam(value = "replaceUserNames", required = false) List<String> replaceUserNames,
                                                                        @RequestParam(value = "configId", required = false) Long configId,
                                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        MockMultipartFile mockMultipartFile = null;
        try {
            mockMultipartFile =
                    new MockMultipartFile(multipartFile.getName(), multipartFile.getOriginalFilename(), multipartFile.getContentType(), multipartFile.getBytes());
        } catch (IOException e) {
            throw new CjjClientException(ErrorResponseConstant.COPY_FILE_ERROR_CODE, ErrorResponseConstant.COPY_FILE_ERROR_MSG);
        }
        return feignClient.checkSchedulingTemplate(mockMultipartFile, itemCode, primaryUsersNames, replaceUserNames, configId, userModel.getToken());
    }

    @ApiOperation(value = "查询所有规则码", notes = "试跑规则码查询")
    @GetMapping(value = "/api/aresplus/rule/getEnableRule")
    public ResponseEntity<List<RuleCodeResponse>> getAllRuleCodes(@ApiIgnore @CurrentOperator UserModel userModel) {
        return feignClient.getAllRuleCodes(userModel.getToken());
    }

    @ApiOperation(value = "查询所有的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/aresplus/role/getAllRoles")
    public ResponseEntity<List<RoleModel>> getAllRoles(@ApiIgnore @CurrentOperator UserModel userModel){
        return feignClient.getAllRoles(userModel.getToken());
    }

    @ApiOperation(value = "常量查询/子常量进入接口", notes = "常量查询/子常量进入接口")
    @GetMapping(value = "/api/aresplus/constantconfig/query")
    public List<ConstantConfigResponse> query(ConstantRequest req) {
        return systemBasisFeignClient.queryConstantByParamCache(req);
    }

    @ApiOperation(value = "获取所有所属机构", notes = "获取所有所属机构")
    @GetMapping(value = "/api/aresplus/department/queryAllDepartments")
    public List<SubDepartmentResponse> queryAllDepartments() {
        return systemBasisFeignClient.queryAllDepartments();
    }

    @GetMapping(value = "/api/aresplus/peopleManage/downloadSchedulingTemplate")
    @ApiOperation(value = "班表调整文件下载", notes = "班表调整文件下载")
    @ResponseBody
    public String downloadSchedulingTemplate(@RequestParam(value = "itemCode") String itemCode){
        return feignClient.downloadSchedulingTemplate(itemCode);
    }

    @ApiOperation(value = "变更任务信息查看", notes = "变更任务信息查看")
    @GetMapping(value = "/api/aresplus/peopleManage/ruleTask/query")
    public ResponseEntity<PageDataResponse<RuleTaskResponse>> queryRuleTask(@RequestParam(required = true) Integer page,
                                                                            @RequestParam(required = true) Integer size,
                                                                            @RequestParam(required = false, value = "bpmOrderNo") String bpmOrderNo,
                                                                            @RequestParam(required = false, value = "bpmStatus") String bpmStatus,
                                                                            @RequestParam(required = false, value = "createdBy") String createdBy,
                                                                            @RequestParam(required = false, value = "startingTime") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startingTime,
                                                                            @RequestParam(required = false, value = "endingTime") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endingTime,
                                                                            @RequestParam(required = false, value = "startEffectiveTime") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startEffectiveTime,
                                                                            @RequestParam(required = false, value = "endEffectiveTime") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endEffectiveTime,
                                                                            @RequestParam(required = false, value = "ruleName") String ruleName,
                                                                            @RequestParam(required = false, value = "mainRuleCategory") String mainRuleCategory,
                                                                            @RequestParam(required = false, value = "subRuleCategory") String subRuleCategory,
                                                                            @RequestParam(required = false, value = "ruleConfigType") String ruleConfigType,
                                                                            @RequestParam(required = false, value = "executionState") String executionState,
                                                                            @RequestParam(required = false, value = "taskId") Long taskId){
        ResponseEntity<PageInfo<RuleTaskResponse>> pageInfoResponseEntity = feignClient.queryRuleTask(page,
                size, bpmOrderNo, bpmStatus, createdBy,
                Objects.nonNull(startingTime) ? DateUtils.convert2Str(startingTime, DateUtils.YMD2) : null,
                Objects.nonNull(endingTime) ? DateUtils.convert2Str(endingTime, DateUtils.YMD2) : null,
                Objects.nonNull(startEffectiveTime) ? DateUtils.convert2Str(startEffectiveTime, DateUtils.YMD2) : null,
                Objects.nonNull(endEffectiveTime) ? DateUtils.convert2Str(endEffectiveTime, DateUtils.YMD2) : null,
                ruleName, mainRuleCategory, subRuleCategory, ruleConfigType, executionState, taskId);
        PageInfo<RuleTaskResponse> pageInfo = pageInfoResponseEntity.getBody();

        PageDataResponse<RuleTaskResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(pageInfo.getPages());
        pageDataResponse.setTotalElements(pageInfo.getTotal());
        pageDataResponse.setContent(pageInfo.getList());

        return ResponseEntity.ok(pageDataResponse);
    }


    @ApiOperation(value = "中止任务执行", notes = "中止任务执行")
    @PostMapping(value = "/api/aresplus/peopleManage/ruleTask/suspend")
    public ResponseEntity<Object> stopTask(@RequestBody(required = true)PersonManageStopTaskRequest personManageStopTaskRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        feignClient.stopTask(personManageStopTaskRequest.getTaskIds(), userModel.getToken());
        return ResponseEntity.ok("任务中止成功！");
    }

    @ApiOperation(value = "查看任务执行明细", notes = "查看任务执行明细")
    @GetMapping(value = "/api/aresplus/peopleManage/taskInfo/detail")
    public ResponseEntity<Object> queryTaskDetails(@RequestParam(required = true, value = "taskId") Long taskId){
        return feignClient.queryTaskDetails(taskId);
    }

    @ApiOperation(value = "查看上传Excel文件", notes = "查看上传Excel文件")
    @GetMapping(value = "/api/aresplus/peopleManage/taskInfo/file")
    public void getUploadFile(@RequestParam(required = true, value = "taskId") Long taskId,
                              @RequestParam(required = true, value = "itemCode") String itemCode,
                              HttpServletResponse httpServletResponse){
        String url = feignClient.getUploadFile(taskId, itemCode);
        if(StringUtil.isNotEmpty(url)){
            httpServletResponse.setContentType("application/octet-stream;charset=utf-8");
            try {
                httpServletResponse.setHeader("Content-Disposition", String.format("attachment; filename=\"%s\"",
                        new String("排班调整.xlsx".getBytes("UTF-8"), "iso-8859-1")));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }

            OkHttpClient client = new OkHttpClient();

            Request req = new Request.Builder()
                    .url(url)
                    .build();

            Call call = client.newCall(req);

            try(Response response = call.execute()) {

                InputStream inputStream = null;
                if (response.body() != null) {
                    inputStream = response.body().byteStream();

                    ServletOutputStream out = httpServletResponse.getOutputStream();
                    int b = 0;
                    byte[] buffer = new byte[1024];
                    while ((b = inputStream.read(buffer)) != -1) {
                        out.write(buffer, 0, b);
                    }
                    inputStream.close();
                    out.close();
                    out.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }else{
            throw new CjjClientException(ErrorResponseConstant.GET_FILE_ERROR_CODE, ErrorResponseConstant.GET_FILE_ERROR_MSG);
        }
    }

    @ApiOperation(value = "查看上传Excel文件", notes = "查看上传Excel文件")
    @GetMapping(value = "/api/aresplus/peopleManage/taskInfo/fileUrl")
    public String getUploadFileUrl(@RequestParam(required = true, value = "taskId") Long taskId,
                                   @RequestParam(required = true, value = "itemCode") String itemCode){
        String url = feignClient.getUploadFile(taskId, itemCode);
        if(StringUtil.isNotEmpty(url)){
            return url;
        }else{
            throw new CjjClientException(ErrorResponseConstant.GET_FILE_ERROR_CODE, ErrorResponseConstant.GET_FILE_ERROR_MSG);
        }
    }



}
