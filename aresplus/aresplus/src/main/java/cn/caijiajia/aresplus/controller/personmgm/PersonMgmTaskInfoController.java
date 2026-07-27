package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmTaskInfoService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleTaskResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.TaskInfoWithDetailsResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementRuleConfigExample;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementTask;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleShiftType.PERSON_INFO_SCHEDULE_ADJUST;
import static cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleShiftType.REPLACE_SCHEDULE_ADJUST;

@RestController
@RequestMapping("/api/peopleManage/taskInfo")
public class PersonMgmTaskInfoController {

    @Resource
    private PersonMgmTaskInfoService personMgmTaskInfoService;

    @ApiOperation(value = "变更任务信息查看", notes = "变更任务信息查看")
    @GetMapping(value = "/query")
    public ResponseEntity<PageInfo<RuleTaskResponse>> queryRuleTask(@RequestParam(required = true) Integer page,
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
        PersonManagementTask personManagementTask = personMgmTaskInfoService.packageQueryParam(bpmOrderNo, bpmStatus, createdBy, ruleName,
                mainRuleCategory, subRuleCategory, ruleConfigType, executionState, taskId);

        PageInfo<RuleTaskResponse> taskPageInfo = personMgmTaskInfoService.queryTaskByParam(personManagementTask, page, size, startingTime, endingTime, startEffectiveTime, endEffectiveTime);

        return ResponseEntity.ok(taskPageInfo);
    }

    @ApiOperation(value = "中止任务执行", notes = "中止任务执行")
    @PostMapping(value = "/suspend")
    public ResponseEntity<Object> stopTask(@RequestParam(required = true) List<Long> taskIds){
        personMgmTaskInfoService.stopTask(taskIds);
        return  ResponseEntity.ok(null);
    }

    @ApiOperation(value = "查看任务执行明细", notes = "查看任务执行明细")
    @GetMapping(value = "/detail")
    public ResponseEntity<Object> queryTaskDetails(@RequestParam(required = true, value = "taskId") Long taskId){
        TaskInfoWithDetailsResponse taskInfoWithDetailsResponse = personMgmTaskInfoService.queryTaskDetails(taskId);
        return  ResponseEntity.ok(taskInfoWithDetailsResponse);
    }

    @ApiOperation(value = "查看上传Excel文件", notes = "查看上传Excel文件")
    @GetMapping(value = "/file")
    public String getUploadFile(@RequestParam(required = true, value = "taskId") Long taskId,
                              @RequestParam(required = true, value = "itemCode") String itemCode){
        return personMgmTaskInfoService.getUploadFile(taskId, itemCode);
    }

    @PostMapping(value = "/attachment/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "上传附件", notes = "上传附件")
    @ResponseBody
    public CommonResult uploadAttachment(@RequestPart(value = "file") MultipartFile multipartFile){
       return personMgmTaskInfoService.uploadAttachment(multipartFile);
    }

    @ApiOperation(value = "从oss下载文件 ", notes = "从oss下载文件")
    @GetMapping("/downLoadOSS")
    public void downLoadFromOss(@RequestParam(required = true, value = "ossKeyName") String ossKeyName,HttpServletResponse response){
         personMgmTaskInfoService.downLoadFromOss(ossKeyName,response);
    }
}
