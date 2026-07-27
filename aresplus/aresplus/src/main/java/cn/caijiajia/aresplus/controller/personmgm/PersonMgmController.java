package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmService;
import cn.caijiajia.aresplus.application.service.personmgm.SchedulingCheckService;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.req.personmgm.BatchStopReq;
import cn.caijiajia.aresplus.dto.req.personmgm.RuleConfigReq;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementRuleConfigExample;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleShiftType.*;

@RestController
@RequestMapping("/api/peopleManage/ruleConfig")
public class PersonMgmController {

    @Resource
    private PersonMgmService personMgmService;

    @Resource
    private SchedulingCheckService schedulingCheckService;

    @ApiOperation(value = "保存规则配置", notes = "保存规则配置项")
    @PostMapping(value = "/save")
    public ResponseEntity<Object> saveRuleConfig(@RequestBody RuleConfigReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        personMgmService.saveRuleConfig(req, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "查询规则配置", notes = "查询规则配置项")
    @GetMapping(value = "/query")
    public ResponseEntity<PageInfo<RuleConfigResponse>> queryRuleConfig(@RequestParam(required = true) int page, @RequestParam(required = true) int size,
                                                                        @RequestParam(required = false, defaultValue = "") String ruleName,
                                                                        @RequestParam(required = false, defaultValue = "") String ruleConfigType,
                                                                        @RequestParam(required = false, defaultValue = "") String status,
                                                                        @RequestParam(required = false, defaultValue = "") String bpmSecondCategory,
                                                                        @RequestParam(required = false, defaultValue = "") String bpmThirdCategory){
        PersonManagementRuleConfigExample queryVo = personMgmService.packageQueryVo(ruleName, ruleConfigType, status, bpmSecondCategory, bpmThirdCategory);
        PageInfo<RuleConfigResponse> responsePageInfo = personMgmService.queryRuleConfigByParam(queryVo, page, size);
        return ResponseEntity.ok().body(responsePageInfo);
    }

    @ApiOperation(value = "编辑规则配置", notes = "编辑规则配置项")
    @PostMapping(value = "/update")
    public ResponseEntity<Object> updateRuleConfig(@RequestBody RuleConfigReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        personMgmService.updateRuleConfig(req, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "批量停用规则配置", notes = "批量停用规则配置项")
    @PostMapping(value = "/batchStop")
    public ResponseEntity<Object> batchStopRuleConfig(@RequestBody BatchStopReq batchStopReq, @ApiIgnore @CurrentOperator UserModel userModel){
        personMgmService.batchStopRuleConfig(batchStopReq.getRuleConfiglist(), userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "复制规则配置", notes = "复制规则配置")
    @GetMapping(value = "/copy")
    public ResponseEntity<RuleConfigResponse> copyRuleConfig(@RequestParam("ruleConfigId") Long ruleConfigId){
        return ResponseEntity.ok().body(personMgmService.copyRuleConfig(ruleConfigId));
    }


    @PostMapping(value = "/checkSchedulingTemplate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "班表调整文件校验", notes = "班表调整上传文件校验")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkSchedulingTemplate(@RequestPart(value = "file") MultipartFile multipartFile,
                                                                       @RequestParam("itemCode") String itemCode,
                                                                       @RequestParam(value = "primaryUserIds", required = false) List<String> primaryUserIds,
                                                                       @RequestParam(value = "replaceUserIds", required = false) List<String> replaceUserIds,
                                                                       @RequestParam(value = "configId", required = false) Long configId,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel){
        if(PERSON_INFO_SCHEDULE_ADJUST.getCode().equals(itemCode) || REPLACE_SCHEDULE_ADJUST.getCode().equals(itemCode)){
            return personMgmService.checkSchedulingExcel(multipartFile, primaryUserIds, replaceUserIds, userModel, itemCode);
        }else{
            return schedulingCheckService.checkSchedulingExcel(multipartFile, itemCode, userModel, configId);
        }
    }

    @GetMapping(value = "/downloadSchedulingTemplate")
    @ApiOperation(value = "班表调整文件下载", notes = "班表调整文件下载")
    @ResponseBody
    public String downloadSchedulingTemplate(@RequestParam(value = "itemCode") String itemCode){
        if(PERSON_INFO_SCHEDULE_ADJUST.getCode().equals(itemCode) || REPLACE_SCHEDULE_ADJUST.getCode().equals(itemCode)){
            return schedulingCheckService.downloadUserTemplateFile();
        }else{
            return  schedulingCheckService.downloadPersonTemplateFile();
        }
    }

    @ApiOperation(value = "获取班表信息", notes = "获取班表信息")
    @GetMapping(value = "/queryPersonExcelModel")
    public List<UserSchedulingExcelModel> getPersonExcelModel(@RequestParam("bucketName") String bucketName,
                                                              @RequestParam("folder") String folder,
                                                              @RequestParam("fileName") String fileName) {
        return personMgmService.getPersonExcelModel(bucketName, folder, fileName);
    }

    @ApiOperation(value = "获取排班信息", notes = "获取排班信息")
    @GetMapping(value = "/queryScheduleExcelModel")
    public List<PersonSchedulingExcelModel> getScheduleExcelModel(@RequestParam("bucketName") String bucketName,
                                                                @RequestParam("folder") String folder,
                                                                @RequestParam("fileName") String fileName,
                                                                @RequestParam("itemCode") String itemCode) {
        return schedulingCheckService.getScheduleExcelModel(bucketName, folder, fileName,itemCode);
    }



}
