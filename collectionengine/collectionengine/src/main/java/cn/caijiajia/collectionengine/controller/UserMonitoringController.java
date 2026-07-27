package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.dto.OutSourceScheduleConfigDto;
import cn.caijiajia.collectionengine.dto.UserMonitorRequest;
import cn.caijiajia.collectionengine.dto.UserMonitorResponse;
import cn.caijiajia.collectionengine.form.BaseResponse;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.service.UserMonitoringService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/10/25 16:28
 */

@RestController
@RequestMapping("/userMonitoring")
@Api("用户监控接口")
@Slf4j
public class UserMonitoringController {

    @Autowired
    private UserMonitoringService userMonitoringService;

    /**
     * 用户监控接口
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "经办监控数据查询", notes = "经办监控数据查询", httpMethod = "post")
    @PostMapping(value = "/query")
    public Object createSchedule(@RequestBody UserMonitorRequest userMonitorRequest) throws Exception {
        log.info("用户监控查询条件"+ JSON.toJSONString(userMonitorRequest));
        PageBean<UserMonitorResponse> pageBean=userMonitoringService.queryMonitorData(userMonitorRequest);
        return pageBean;
    }

}
