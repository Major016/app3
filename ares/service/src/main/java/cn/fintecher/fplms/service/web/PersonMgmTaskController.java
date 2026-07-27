package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.personmgm.PersonManagementTaskCreateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/29
 */
@Api(value = "人员管理任务发起相关接口")
@RestController
@RequestMapping("/api/peopleManage")
public class PersonMgmTaskController {
    @Autowired
    public AresPlusFeignClient feignClient;

    @ApiOperation(value = "规则调用任务创建接口", notes = "规则调用任务创建接口")
    @PostMapping(value = "/taskInfo/create")
    public CommonResult personManagementTaskCreate(@RequestBody PersonManagementTaskCreateRequest personManagementTaskCreateRequest, @ApiIgnore @CurrentOperator UserModel userModel){

        return feignClient.personManagementTaskCreate(personManagementTaskCreateRequest,userModel.getToken());
    }

    @PostMapping(value = "/attachment/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "上传附件", notes = "上传附件")
    @ResponseBody
    public CommonResult uploadAttachment(@RequestPart(value = "file") MultipartFile multipartFile){
        return feignClient.uploadAttachment(multipartFile);
    }
}
