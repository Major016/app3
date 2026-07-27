package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.UserMonitorRequest;
import cn.fintecher.fplms.service.model.response.PageBean;
import cn.fintecher.fplms.service.model.response.UserMonitorResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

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

    @Resource
    private CollectionFeignClient collectionFeignClient;
    /**
     * 用户监控接口
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "经办监控数据查询", notes = "经办监控数据查询")
    @PostMapping(value = "/query")
    public Object createSchedule(@RequestBody UserMonitorRequest userMonitorRequest){
        PageBean<UserMonitorResponse> pageBean=null;
        try {
            pageBean=collectionFeignClient.userMonitor(userMonitorRequest);
        }catch (Exception e){
            log.info("调用collection用户监控接口异常",e);
        }
        return pageBean;
    }

}