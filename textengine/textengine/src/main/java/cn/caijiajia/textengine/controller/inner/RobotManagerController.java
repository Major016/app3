package cn.caijiajia.textengine.controller.inner;

import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.inner.RobotPromptInfoResp;
import cn.caijiajia.textengine.common.resp.inner.RobotRelationResp;
import cn.caijiajia.textengine.service.robotmanage.RobotManagerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 机器人管理
 *
 * @author yaosongbing
 **/
@Slf4j
@RestController
@RequestMapping("/inner/robot/manager")
@Api(tags = "机器人管理", description = "机器人管理")
public class RobotManagerController {


    @Autowired
    private RobotManagerService robotManagerService;


    /**
     * 根据类型获取机器人与模型的关系列表
     *
     * @param relationType relationType
     * @param businessType businessType
     * @return 关系列表
     */
    @ApiOperation(value = "根据类型获取机器人与模型的关系列表")
    @GetMapping(value = "/get_robot_relation")
    public ResultResp<List<RobotRelationResp>> getRobotRelation(
            @ApiParam(value = "关系类型:DH、DX、KF", required = true)
            @RequestParam("relationType") String relationType,
            @ApiParam(value = "业务场景:DHS3BR、DHS3SF、DHS1BR、DHS1SF等等", required = true)
            @RequestParam("businessType") String businessType) {

        return ResultResp.success(robotManagerService.getRobotRelation(relationType, businessType));
    }


    /**
     * 获取模型的提示词信息
     *
     * @param robotRelationUuid robotRelationUuid
     * @return 提示词信息
     */
    @ApiOperation(value = "获取模型的提示词信息")
    @GetMapping(value = "/get_robot_prompt")
    public ResultResp<RobotPromptInfoResp> getRobotPromptInfo(@ApiParam(value = "机器人与模型的关系uuid", required = true)
                                                              @RequestParam("robotRelationUuid") String robotRelationUuid) {

        return ResultResp.success(robotManagerService.getRobotPromptInfo(robotRelationUuid));
    }


}
