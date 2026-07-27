package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.UserMigrateDataRequest;
import cn.fintecher.fplms.service.model.response.UserMigrateDataResponse;
import cn.fintecher.fplms.service.service.user.AbstractUserMigrateDataHandler;
import cn.fintecher.fplms.service.service.user.UserMigrateDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;

/**
 * 离职递补用户数据迁移
 *
 * @author shijianpeng
 */
@Api(value = "离职递补用户数据迁移")
@RestController
@RequestMapping("/api/userMigrateDataController")
public class UserMigrateDataController {
    @Resource
    private UserMigrateDataService userMigrateDataService;

    /**
     * 迁移
     *
     * @param userMigrateDataRequest 输入数据
     * @param userModel              当前用户
     * @return UserMigrateDataOutputDTO 输出数据
     */
    @ApiOperation(value = "迁移", notes = "迁移")
    @PostMapping("/migrate")
    public UserMigrateDataResponse migrateUserData(@Valid @RequestBody UserMigrateDataRequest userMigrateDataRequest,
                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        userMigrateDataRequest.setMigrateDataTypeList(Collections.singletonList(AbstractUserMigrateDataHandler.MigrateDataType.MONTH_ALLOCATED_REC));
        userMigrateDataService.migrateData(userMigrateDataRequest, userModel);
        return UserMigrateDataResponse.builder().code(HttpStatus.OK.value()).build();
    }

}
