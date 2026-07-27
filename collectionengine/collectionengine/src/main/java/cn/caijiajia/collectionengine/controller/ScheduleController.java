package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.dto.OutSourceScheduleConfigDto;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.req.ScheduleBatchDelReq;
import cn.caijiajia.collectionengine.req.ScheduleImportReq;
import cn.caijiajia.collectionengine.service.ScheduleRegularService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * 排班接口
 * Created by xxx on 2021/05/11.
 */
@RestController
@RequestMapping(value = "/attendance/schedule")
@Api(description = "排班任务接口")
@Slf4j
public class ScheduleController {
    private final Logger logger = LoggerFactory.getLogger(ScheduleController.class);

    @Autowired
    ScheduleRegularService  scheduleRegularService;

    /**
     * 创建排班任务配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "创建排班任务", notes = "创建排班任务", httpMethod = "POST")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public Object createSchedule(@RequestBody OutSourceScheduleConfigDto configDto) throws Exception {
        int scheduleRegular = 0;
        try {
            scheduleRegular = scheduleRegularService.createScheduleRegular(configDto);
        } catch (Exception e) {
            logger.error("创建排班任务失败" , e);
            return new CommonResult(false, 500, "创建排班任务失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "创建排班任务成功");
    }

    /**
     * 更新排班任务配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "更新排班任务配置", notes = "更新排班任务配置", httpMethod = "POST")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateSchedule(@RequestBody List<OutSourceScheduleConfigDto> configDtoList) throws Exception {
        int scheduleRegular = 0;
        try {
            for (OutSourceScheduleConfigDto configDto : configDtoList) {
                scheduleRegular = scheduleRegularService.updateScheduleRegular(configDto);
            }
        } catch (Exception e) {
            logger.error("排班任务更新失败",e);
            return new CommonResult(false, 500, "排班任务更新失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "排班任务更新成功");
    }

    /**
     * 查询排班任务
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "查询排班任务", notes = "查询排班任务", httpMethod = "POST")
    @RequestMapping(value = "/query", method = RequestMethod.POST)
    public Object querySchedule(@RequestBody OutSourceScheduleConfigDto configDto) throws Exception {
        JSONObject result = scheduleRegularService.queryScheduleRegular(configDto);
        return result;
    }

    /**
     * 出勤率概览文件下载
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "查询出勤率概览", notes = "出勤率概览文件下载", httpMethod = "POST")
    @RequestMapping(value = "/overview", method = RequestMethod.GET)
    public void attendanceOverview(@RequestParam(value = "scheduleCode", required = true) String scheduleCode, HttpServletResponse response) throws Exception {
        //对是否相同排班月份进行判断
//        List<String> collectList = configDtoList.stream().map(OutSourceScheduleConfigDto::getScheduleMonths)
//                .collect(Collectors.toList());
//        long count = collectList.stream().distinct().count();
//        if(count > 1){
//            return new CommonResult(false, 500, "所选排班月份不同");
//        }
        String overview = scheduleRegularService.overview(scheduleCode);
        response.setHeader("content-type", "text/plain");
        response.setHeader("content-type", "application/x-msdownload;");
        response.setContentType("application/csv");
        response.setHeader("content-disposition", "attachment; filename=overview.csv");
        byte[] buff = new byte[1024];
        ByteArrayInputStream bas = null;
        OutputStream os = null;

        try {
            os = response.getOutputStream();
            bas = new ByteArrayInputStream(overview.getBytes("UTF-8"));

            int i ;

            while ( (i = bas.read(buff)) != -1) {
                os.write(buff, 0, i);
//                os.flush();
//                i = bas.read(buff);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (bas != null) {
                try {
                    bas.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
    }


    /**
     * 排班人数计算
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "排班人数计算", notes = "排班人数计算", httpMethod = "POST")
    @RequestMapping(value = "/calculate", method = RequestMethod.POST)
    public Object attendanceCalculate(@RequestBody OutSourceScheduleConfigDto configDto) throws Exception {

        return scheduleRegularService.attendanceCalculate(configDto);
    }

    /**
     * 人员排班文件下载
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "人员排班文件下载", notes = "人员排班文件下载", httpMethod = "GET")
    @RequestMapping(value = "/arrange", method = RequestMethod.GET)
    public void scheduleArrange(@RequestParam(value = "scheduleCode", required = true) String scheduleCode, HttpServletResponse res) throws Exception {
        scheduleRegularService.arrangeDownload(scheduleCode,res);
    }


    /**
     * 预估案件信息查询
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "预估案件信息查询", notes = "预估案件信息查询", httpMethod = "POST")
    @RequestMapping(value = "/configQuery", method = RequestMethod.POST)
    public Object configQuery(@RequestBody OutSourceScheduleConfigDto configDto) throws Exception {

        return scheduleRegularService.configQuery(configDto);
    }

    /**
     * 排班队列信息查询
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "排班队列信息查询", notes = "排班队列信息查询", httpMethod = "POST")
    @RequestMapping(value = "/queueQuery", method = RequestMethod.GET)
    public Object queueQuery() throws Exception {
        return scheduleRegularService.queueQuery();
    }

    /**
     * 预估案件信息查询
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "排班检查", notes = "排班检查", httpMethod = "POST")
    @RequestMapping(value = "/scheduleCheck", method = RequestMethod.POST)
    public JSONObject scheduleCheck(@RequestBody OutSourceScheduleConfigDto configDto) throws Exception {

        return scheduleRegularService.scheduleCheck(configDto);
    }

    @ApiOperation(value = "批量删除排班任务", notes = "创建排班任务", httpMethod = "POST")
    @PostMapping("/batchDel")
    public CommonResult scheduleBatchDel(@RequestBody ScheduleBatchDelReq req) {
        scheduleRegularService.scheduleBatchDel(req.getScheduleCodeList());
        return new CommonResult(true, 200, "批量删除排班任务成功");
    }

    @ApiOperation(value = "批量模板下载", notes = "批量模板下载", httpMethod = "POST")
    @GetMapping("/template/download")
    public void templateDownload(@NotNull(message = "排班月份不能为空") @RequestParam("scheduleMonth") String scheduleMonth,
                                 @NotNull(message = "排班年份不能为空") @RequestParam("scheduleYear") String scheduleYear,
                                         HttpServletResponse response) {
        scheduleRegularService.templateDownload(scheduleMonth, scheduleYear, response);
    }

    @ApiOperation(value = "排班任务批量导入", notes = "排班任务批量导入", httpMethod = "POST")
    @PostMapping("/import")
    public CommonResult scheduleImport(@RequestPart("file") MultipartFile file,
                                       @RequestParam("scheduleYear") String scheduleYear,
                                       @RequestParam("scheduleMonth") String scheduleMonth) {
        scheduleRegularService.scheduleImport(file, scheduleYear, scheduleMonth);
        return new CommonResult(true, 200, "排班任务批量导入成功");
    }

}
