package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmBpmService;
import cn.caijiajia.aresplus.application.service.personmgm.ScheduleRateService;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/16
 */
@RestController
@RequestMapping("/api/peopleManage")
@Api(value = "人员管理自动化bpm任务相关接口")
public class BpmScheduleController {
    @Autowired
    private PersonMgmBpmService personMgmBpmService;

    @Autowired
    private ScheduleRateService scheduleRateService;

    @ApiOperation(value = "获取排班调整后的排班率和加班天数信息", notes = "获取排班调整后的排班率和加班天数信息")
    @GetMapping(value = "/scheduleRate")
    public Object personManagementTaskCreate(@RequestParam(value = "bpmNo",required = true) String bpmNo,
                                                 @RequestParam(value = "type",required = false) String type){
        return scheduleRateService.getScheduleRate(bpmNo, type);
    }

    @GetMapping(value = "/buildBpm")
    public Object buildBpm(@RequestParam(value = "taskId",required = true) Long taskId){
        ProcessInstanceReq processInstanceReq = personMgmBpmService.buildBpmFromTaskId(taskId);
        return processInstanceReq;
    }
}
