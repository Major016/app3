package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.dto.OutSourceAttendanceConfigDto;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.service.AttendanceRegularService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 固定出勤率接口
 * Created by xxx on 2021/05/11.
 */
@RestController
@RequestMapping(value = "/attendance/regular")
@Api(description = "固定出勤率接口")
public class AttendanceController {
    private final Logger logger = LoggerFactory.getLogger(AttendanceController.class);

    @Autowired
    public AttendanceRegularService attendanceRegularService;

    /**
     * 创建固定出勤率配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "创建固定出勤率", notes = "创建固定出勤率", httpMethod = "POST")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public Object createAttendance(@RequestBody OutSourceAttendanceConfigDto configDto)  {
        int attendanceRegular = 0;
        try {
            attendanceRegular = attendanceRegularService.createAttendanceRegular(configDto);
        } catch (Exception e) {
            return new CommonResult(false, 500, "固定出勤率创建失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "固定出勤率创建成功");
    }

    /**
     * 更新出勤率配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "更新出勤率配置", notes = "更新出勤率配置", httpMethod = "POST")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateAttendance(@RequestBody OutSourceAttendanceConfigDto configDto) throws Exception {
        int attendanceRegular = 0;
        try {
            attendanceRegular = attendanceRegularService.updateAttendanceRegular(configDto);
        } catch (Exception e) {
            return new CommonResult(false, 500, "固定出勤率更新失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "固定出勤率更新成功");
    }

    /**
     * 查询出勤率配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "查询出勤率配置", notes = "查询出勤率配置", httpMethod = "POST")
    @RequestMapping(value = "/query", method = RequestMethod.POST)
    public Object queryAttendance(@RequestBody OutSourceAttendanceConfigDto configDto) throws Exception {
        List<OutSourceAttendanceConfigDto> outSourceAttendanceConfigs = attendanceRegularService.queryAttendanceRegular(configDto);
        JSONArray array= JSONArray.parseArray(JSON.toJSONString(outSourceAttendanceConfigs));
        return array;
    }

    /**
     * 分页查询出勤率配置
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "分页查询出勤率配置", notes = "分页查询出勤率配置", httpMethod = "POST")
    @RequestMapping(value = "/queryByPage", method = RequestMethod.POST)
    public Object queryAttendanceByPage(@RequestBody OutSourceAttendanceConfigDto configDto) throws Exception {
        JSONObject result= attendanceRegularService.queryAttendanceRegularPages(configDto);
        return result;
    }

    /**
     * 出勤率删除检查
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "出勤率删除检查", notes = "分页查询出勤率配置", httpMethod = "POST")
    @RequestMapping(value = "/checkAttendanceUse", method = RequestMethod.POST)
    public Object checkAttendanceUse(@RequestBody OutSourceAttendanceConfigDto configDto) throws Exception {
        JSONArray result= attendanceRegularService.checkAttendanceUse(configDto);
        return result;
    }

}
