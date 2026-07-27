package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.personmgm.PersonManagementTaskService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.personmgm.PersonManagementTaskCreateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/18
 */
@RestController
@RequestMapping("/api/peopleManage/taskInfo")
@Api(value = "人员管理自动化任务相关接口")
public class PersonManagementTaskController {

    @Autowired
    private PersonManagementTaskService personManagementTaskService;

    @ApiOperation(value = "规则调用任务创建接口", notes = "规则调用任务创建接口")
    @PostMapping(value = "/create")
    public CommonResult personManagementTaskCreate(@Valid @RequestBody PersonManagementTaskCreateRequest personManagementTaskCreateRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        return personManagementTaskService.personManagementTaskCreate(personManagementTaskCreateRequest, userModel);
    }



}
