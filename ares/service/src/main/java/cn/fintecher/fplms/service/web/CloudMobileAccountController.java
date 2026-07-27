package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccountQueryInfo;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileSimCallInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.model.response.TmpltReceiveListResponse;
import cn.fintecher.fplms.service.model.response.TmpltSendListResponse;
import cn.fintecher.fplms.service.service.CloudMobileAccountService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * 云手机账户管理
 * @Author: wangtianqi
 * @Date: 2024/11/18 17:05
 * @Project: ares
 */
@RestController
@RequestMapping("/api/cloudMobileAccount")
@Api(value = "云手机账户管理")
@Slf4j
public class CloudMobileAccountController {

    // 入参数最大数量限制
    private final static int QUERY_PARAM_MAX_LIMIT = 500;

    @Autowired
    private CloudMobileAccountService cloudMobileAccountService;

    @Autowired
    private Configs configs;


    /**
     * 移除云手机账号
     *
     * @param request 包含待移除云手机账号信息的请求对象
     * @param userModel 当前操作者的信息，用于权限验证
     * @return 返回一个空的响应体，表示操作成功
     *
     */
    @PostMapping("/remove")
    @ApiOperation(value = "云手机账号移除", notes = "云手机账号移除")
    public ResponseEntity<Void> remove(@RequestBody CloudMobileAccountRemoveRequest request,
                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        // 调用服务层方法，执行云手机账号移除操作
        cloudMobileAccountService.remove(request.getUserName(), userModel.getUserName());
        // 返回200 OK响应，表示移除操作成功
        return ResponseEntity.ok().build();
    }

    /**
     * 处理云手机账号分配的请求
     *
     * @param request 包含用户名和手机账号信息的请求对象，用于指定分配的账号和接收分配的用户
     * @param userModel 当前操作者的用户模型，用于记录操作者的信息
     * @return 返回一个ResponseEntity<Void>对象，表示处理结果
     */
    @PostMapping("/add")
    @ApiOperation(value = "云手机账号分配", notes = "云手机账号分配")
    public ResponseEntity<Void> add(@RequestBody CloudMobileAccountAddRequest request,
                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        // 检查请求对象是否为空或手机账号是否有效，如果无效则抛出异常
        if(Objects.isNull(request) || !cloudMobileAccountService.isValidStr(request.getMobileAccount())) {
            log.warn("CloudMobileAccountController.add fail param error, request:{}", JSON.toJSONString(request));
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "仅限大小写字母、阿拉伯数字、半角符号，至多100字！");
        }
        cloudMobileAccountService.addCloudMobileAccount(request.getUserName(), request.getMobileAccount(), userModel.getUserName());
        return ResponseEntity.ok().build();
    }



    /**
     * 查询云手机账户信息
     *
     * @param request 云手机账户列表请求对象，包含查询参数
     * @param pageable 分页信息
     * @param userModel 当前操作者用户模型，用于识别操作者信息
     * @return 返回云手机账户信息的分页列表
     *
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询云手机账户信息", notes = "查询云手机账户信息")
    public ResponseEntity<Page<PlcCloudMobileAccountQueryInfo>> list(@RequestBody CloudMobileAccountListRequest request,
                     Pageable pageable,
                     @ApiIgnore @CurrentOperator UserModel userModel) {

        // 检验单次查询的云手机账号数量是否超过上限
        if(CollectionUtils.isNotEmpty(request.getMobileAccounts()) && request.getMobileAccounts().size() > QUERY_PARAM_MAX_LIMIT) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "云手机账号最多传入500条！");
        }
        // 检验单次查询的用户名数量是否超过上限
        if(CollectionUtils.isNotEmpty(request.getUserNames()) && request.getUserNames().size() > QUERY_PARAM_MAX_LIMIT) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名最多传入500条！");
        }
        // 调用服务层方法执行查询并返回结果
        return ResponseEntity.ok().body(cloudMobileAccountService.listCloudMobileAccount(request, pageable));
    }


    /**
     * 导入移动云账号信息
     * 该方法用于解析上传的文件，根据文件内容和指定的类型导入移动云账号信息
     *
     * @param file 用户上传的文件，包含账号信息
     * @param type 指定的导入类型，用于确定如何解析文件
     * @param userModel 当前操作者的信息，用于记录操作日志或进行权限验证
     * @return 返回导入操作的结果，包括HTTP状态码和可能的响应体
     *
     * 注意：该方法使用了@ApiIgnore注解来忽略当前用户模型，以避免在API文档中暴露敏感信息
     *       使用@CurrentOperator注解来获取当前操作者的信息
     */
    @ApiOperation(value = "导入手机账号", notes = "导入手机账号")
    @PostMapping("/import")
    public ResponseEntity importCloudMobileAccount(@RequestParam("file") MultipartFile file, @RequestParam("type") String type, @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        if("add".equals(type)) {
            return cloudMobileAccountService.importAddCloudMobileAccount(file, userModel);
        } else if("remove".equals(type)) {
            return cloudMobileAccountService.importRemoveCloudMobileAccount(file, userModel);
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无效的类型！");
    }


    /**
     * 查询当前用户云手机账号对应的手机号
     *
     * @param userModel 当前操作者用户模型，用于识别操作者信息
     * @return 返回当前云手机账号对应的手机号
     */
    @ApiOperation(value = "查询当前用户云手机账号对应的手机号", notes = "查询当前用户云手机账号对应的手机号")
    @GetMapping("/queryByUser")
    public ResponseEntity<String> queryByUser(@ApiIgnore @CurrentOperator UserModel userModel)  {
        return ResponseEntity.ok().body(cloudMobileAccountService.queryDeviceByUserName(userModel.getUserName()));
    }

    /**
     * 查询当前用户云手机账号
     *
     * @param userModel 当前操作者用户模型，用于识别操作者信息
     * @return 返回当前云手机账号
     */
    @ApiOperation(value = "查询当前用户云手机账号", notes = "查询当前用户云手机账号")
    @GetMapping("/queryMobileAccountByUser")
    public ResponseEntity<String> queryMobileAccountByUser(@ApiIgnore @CurrentOperator UserModel userModel)  {
        return ResponseEntity.ok().body(cloudMobileAccountService.queryMobileAccountByUserName(userModel.getUserName()));
    }




    /**
     * 处理关机或重启请求的操作
     *
     * 该方法允许系统执行关机或重启操作，根据客户端发送的请求内容而定
     * 它接收一个包含关机或重启请求的JSON对象，并根据当前操作者的信息进行处理
     *
     * @param shutDownOrRestartReq 包含关机或重启请求详细信息的请求体
     * @param userModel 当前操作者的用户模型，用于记录操作日志或进行权限验证
     * @return 返回一个通用结果对象，表示操作的成功与否及可能的提示信息
     */
    @PostMapping("/shutDownOrRestart")
    @ApiOperation(value = "shutDownOrRestart", notes = "关机/重启")
    public CommonResult shutDownOrRestart(@RequestBody ShutDownOrRestartReq shutDownOrRestartReq, @ApiIgnore @CurrentOperator UserModel userModel)  {
        //功能是否启用
        String isUsed=configs.getWorkPphoneShutdownRestartUsedKey();
        if(StringUtils.isNotBlank(isUsed) && "false".equals(isUsed)){
            throw new CjjClientException(1000200,"功能暂未开启，敬请期待！");
        }
       return cloudMobileAccountService.shutdownOrRestart(shutDownOrRestartReq, userModel);
    }


    /**
     * 发送短信接口
     *
     * 该方法用于发送短信给指定的设备此方法主要用于模拟发送短信的场景，常用于测试或特定的业务场景中
     *
     * @param simSendMsgReq 短信发送请求对象，包含短信内容、接收者等信息
     * @param userModel 当前操作者用户模型，用于获取当前用户的相关信息，该参数由后端框架自动解析
     * @return ResponseEntity<Void> 表示HTTP响应的状态码和头部信息，不返回具体的身体内容
     */
    @ApiOperation(value = "封卡短信发起", notes = "封卡短信发起")
    @PostMapping("/simSendSms")
    public ResponseEntity<Void> simSendSms(@RequestBody SimSendMsgReq simSendMsgReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        cloudMobileAccountService.simSendSms(simSendMsgReq, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 提供SIM卡调用信息的方法
     * 该方法主要用于处理SIM卡调用信息请求，返回相应的调用信息对象
     *
     * @param simSendMsgReq 包含SIM卡调用信息请求的主体对象
     * @param userModel 当前操作者的用户模型，用于识别和认证操作者身份
     * @return 返回一个包含SIM卡调用信息的ResponseEntity对象
     */
    @ApiOperation(value = "封卡电话测试", notes = "封卡电话测试")
    @PostMapping("/simCallInfo")
    public ResponseEntity<PlcCloudMobileSimCallInfo> simCallInfo(@RequestBody SimSendMsgReq simSendMsgReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(cloudMobileAccountService.simCall(simSendMsgReq, userModel));
    }


    /**
     * 查询模板发送列表
     *
     * @param userModel 当前操作用户的信息
     * @return ResponseEntity 包含模板发送列表的响应体，其中List<TmpltSendListResponse>是具体的发送列表数据
     */
    @ApiOperation(value = "模版测试发起记录", notes = "模版测试发起记录")
    @PostMapping(value = "/tmpltSendList")
    public ResponseEntity<List<TmpltSendListResponse>> tmpltSendList(@CurrentOperator UserModel userModel) {

        return ResponseEntity.ok(cloudMobileAccountService.tmpltSendList(userModel));
    }

    /**
     * 查询模板接收列表。
     *
     * @param userModel 当前操作用户的信息。
     * @return ResponseEntity 包含模板接收列表的响应体，列表类型为TmpltReceiveListResponse。
     */
    @ApiOperation(value = "模版测试接收记录", notes = "模版测试接收记录")
    @GetMapping(value = "/tmpltReceiveList")
    public ResponseEntity<List<TmpltReceiveListResponse>> tmpltReceiveList(@CurrentOperator UserModel userModel) {

        return ResponseEntity.ok(cloudMobileAccountService.tmpltReceiveList(userModel));
    }

    /**
     * 发送模板消息。
     *
     * 通过此接口，可以向指定用户发送预定义的模板消息。模板消息是一种预先配置好的消息格式，
     * 可以通过替换模板中的变量来实现个性化消息推送，常用于订单通知、活动推广等场景。
     *
     * @param tmpltSendMsgReq 包含模板消息发送所需信息的请求对象。
     * @param userModel 当前操作用户的模型，用于权限验证和日志记录。
     * @return 返回 ResponseEntity 对象，包含操作结果和HTTP状态码。
     */
    @ApiOperation(value = "模版测试发起", notes = "模版测试发起")
    @PostMapping(value = "/tmpltSendMsg")
    public ResponseEntity<String> tmpltSendMsg(@RequestBody TmpltSendMsgReq tmpltSendMsgReq,@CurrentOperator UserModel userModel) {
        cloudMobileAccountService.tmpltSendMsg(tmpltSendMsgReq,userModel);
        return ResponseEntity.ok("success");
    }


}
