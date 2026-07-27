package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.AllPlcUserAgentRequest;
import cn.fintecher.fplms.service.model.request.AllUserAgentQueryRequest;

import cn.fintecher.fplms.service.model.response.PlcUserAgentReWithNotMatchSponse;
import cn.fintecher.fplms.service.service.PlcUserAgentRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/18 16:07
 * @Desc
 */
@RestController
@RequestMapping("/api/PlcUserAgentRecordController")
@Api(value = "坐席分配相关接口")
public class PlcUserAgentRecordController {
    @Autowired
    private PlcUserAgentRecordService plcUserAgentRecordService;

    @ApiOperation(value = "坐席批量分配", notes = "坐席批量分配")
    @PostMapping(value = "/Batchallocation")
    public List<String> batchAllocate(@Validated @RequestBody AllPlcUserAgentRequest employeeNumber, @ApiIgnore @CurrentOperator UserModel userModel) {

        return plcUserAgentRecordService.batchAllocate(employeeNumber, userModel);
    }

    @ApiOperation(value = "坐席批量移除", notes = "坐席批量移除")
    @PutMapping(value = "/Batchdelreclined")
    public List<String> batchRemove(@RequestBody AllPlcUserAgentRequest employeeNumber, @ApiIgnore @CurrentOperator UserModel userModel) {

        return plcUserAgentRecordService.batchRemove(employeeNumber, userModel);
    }


    @ApiOperation(value = "坐席查询", notes = "坐席查询")
    @PostMapping(value = "/listagent")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<PlcUserAgentReWithNotMatchSponse> listagent(@RequestBody AllUserAgentQueryRequest allUserAgentQueryRequest,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        return ResponseEntity.ok().body(plcUserAgentRecordService.listagent(allUserAgentQueryRequest,pageable));
    }

}
