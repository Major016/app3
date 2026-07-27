package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.SaveSchedulingRequest;
import cn.fintecher.fplms.service.model.request.SchedulingRequest;
import cn.fintecher.fplms.service.model.response.UserSchedulingResponse;
import cn.fintecher.fplms.service.service.UserSchedulingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * @Author: hankins
 * @Description:
 */
@RestController
@RequestMapping("/api/schedulingController")
@Api(value = "排班管理")
public class SchedulingController {

    @Autowired
    private UserSchedulingService userSchedulingService;

    @PostMapping(value = "/findScheduling")
    @ApiOperation(value = "排班查询", notes = "排班查询")
    @ResponseBody
    public ResponseEntity<Page<UserSchedulingResponse>> findScheduling(@RequestBody SchedulingRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return userSchedulingService.findScheduling(request, userModel);
    }

    @PostMapping(value = "/saveScheduling")
    @ApiOperation(value = "排班设置", notes = "排班设置")
    @ResponseBody
    public ResponseEntity<Void> saveScheduling(@Validated @RequestBody SaveSchedulingRequest request) {
        return userSchedulingService.saveScheduling(request);
    }


    @PostMapping("/importSchedulingTemplate")
    @ApiOperation(value = "用户导入", notes = "用户导入")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> importSchedulingTemplate(@RequestParam("file") MultipartFile multipartFile, @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        return userSchedulingService.tryUserSchedulingExcel(multipartFile, userModel);
    }

    @ApiOperation(value = "排班导出", notes = "排班导出")
    @PostMapping(value = "/exportSchedulingTemplate")
    public void exportSchedulingTemplate(@RequestBody SchedulingRequest request, HttpServletResponse response, @ApiIgnore @CurrentOperator UserModel userModel) {
        userSchedulingService.exportScheduLingDown(request, response, userModel);
    }
}
