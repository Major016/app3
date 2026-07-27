package cn.caijiajia.collection.controller;


import cn.caijiajia.collection.bo.PageBean;
import cn.caijiajia.collection.dto.UserMonitorRequest;
import cn.caijiajia.collection.dto.UserMonitorResponse;
import cn.caijiajia.collection.service.UserMonitoringService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public PageBean<UserMonitorResponse> userMonitor(@RequestBody UserMonitorRequest userMonitorRequest) throws Exception {
        log.info("用户监控查询条件"+ JSON.toJSONString(userMonitorRequest));
        PageBean<UserMonitorResponse> pageBean=userMonitoringService.queryMonitorDateV2(userMonitorRequest);
        return pageBean;
    }

}
