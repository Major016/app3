package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.form.BaseResponse;
import cn.caijiajia.collectionengine.form.schedule.BatchSaveStaffReq;
import cn.caijiajia.collectionengine.form.schedule.DeleteStaffListReq;
import cn.caijiajia.collectionengine.form.schedule.QueryStaffListReq;
import cn.caijiajia.collectionengine.service.ScheduleStaffService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/schedule/staff")
@Api("排班人员业务接口")
public class ScheduleStaffController {

    @Autowired
    private ScheduleStaffService scheduleStaffService;

    @ApiOperation(value = "通过excel批量导入排班人员", notes = "通过excel批量导入排班人员", httpMethod = "POST")
    @PostMapping("batchSave")
    public BaseResponse batchSaveByExcel(@RequestParam(value = "file") MultipartFile file,
                                         @RequestParam(value = "type", required = true) Integer type) {
        scheduleStaffService.batchSave(file, type);
        return BaseResponse.success();
    }

    @ApiOperation(value = "查询排班人员列表", notes = "查询排班人员列表", httpMethod = "GET")
    @PostMapping("list")
    public BaseResponse queryList(@RequestBody QueryStaffListReq req) {
        return BaseResponse.success(scheduleStaffService.queryList(req));
    }

    @ApiOperation(value = "批量删除排班人员列表", notes = "批量删除排班人员列表", httpMethod = "POST")
    @PostMapping("delete")
    public BaseResponse deleteList(@RequestBody DeleteStaffListReq req) {
        if (CollectionUtils.isNotEmpty((req.getStaffIdList()))) {
            scheduleStaffService.deleteStaffList(req);
        }
        return BaseResponse.success();
    }

}
