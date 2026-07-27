package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.AllPlcUserHccRequest;
import cn.fintecher.fplms.service.model.request.AllUserHccQueryRequest;
import cn.fintecher.fplms.service.model.response.PlcUserHccWithNotMatchResponse;
import cn.fintecher.fplms.service.service.PlcUserHccService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;
import org.springframework.data.domain.Pageable;
import java.util.List;

/**
 * 呼叫中心用户账号管理
 *
 * @ClassName PlcUserHccController
 * @Author liuyafei
 * @Date 2025 /6/30 14:41
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/PlcUserHccController")
@Api(value = "呼叫中心用户账号管理")
public class PlcUserHccController {

    @Autowired
    private PlcUserHccService plcUserHccService;

    /**
     * 坐席批量分配
     *
     * @param employeeNumber the employee number
     * @param userModel      the user model
     * @return the list
     */
    @ApiOperation(value = "坐席批量分配", notes = "坐席批量分配")
    @PostMapping(value = "/batchAllocate")
    public List<String> batchAllocate(@Validated @RequestBody AllPlcUserHccRequest employeeNumber, @ApiIgnore @CurrentOperator UserModel userModel) {
        return plcUserHccService.batchAllocate(employeeNumber, userModel);
    }

    /**
     * 坐席批量移除
     *
     * @param employeeNumber the employee number
     * @param userModel      the user model
     * @return the list
     */
    @ApiOperation(value = "坐席批量移除", notes = "坐席批量移除")
    @PostMapping(value = "/batchRemove")
    public List<String> batchRemove(@RequestBody AllPlcUserHccRequest employeeNumber, @ApiIgnore @CurrentOperator UserModel userModel) {

        return plcUserHccService.batchRemove(employeeNumber, userModel);
    }


    /**
     * 坐席查询
     *
     * @param allUserAgentQueryRequest the all user agent query request
     * @param userModel                the user model
     * @param pageable                 the pageable
     * @return the response entity
     */
    @ApiOperation(value = "坐席查询", notes = "坐席查询")
    @PostMapping(value = "/listAgent")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<PlcUserHccWithNotMatchResponse> listAgent(@RequestBody AllUserHccQueryRequest allUserAgentQueryRequest,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        return ResponseEntity.ok(plcUserHccService.listagent(allUserAgentQueryRequest, pageable));
    }

}
