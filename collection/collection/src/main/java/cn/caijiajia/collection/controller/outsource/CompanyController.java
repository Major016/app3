package cn.caijiajia.collection.controller.outsource;

import cn.caijiajia.collection.common.req.OutsourceCompanyReq;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Preconditions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/outsource/companies")
@Api(tags = "委外自动化-委外公司管理")
public class CompanyController {
    @Autowired OutSourceCollectionService outSourceCollectionService;

    @ApiOperation(value = "同步委外公司列表", notes = "同步委外公司列表", httpMethod = "POST")
    @PostMapping(value = "/sync")
    public Object syncCompanyList() {
        return outSourceCollectionService.syncCompanyList();
    }

    @ApiOperation(value = "获得委外公司分页数据", notes = "获得委外公司分页数据", httpMethod = "GET")
    @GetMapping(value = "")
    public Object getCompanyList(
            @RequestParam(value = "unitName", required = false) String unitName,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum
    ) {
        Preconditions.checkArgument(pageSize <= 50, "每页数据不能超过 50");

        return outSourceCollectionService.getCompanyList(unitName, pageSize, pageNum);
    }

    @ApiOperation(value = "修改委外公司信息", notes = "修改委外公司信息", httpMethod = "POST")
    @PostMapping(value = "/{id}")
    public int updateCompanyById(
            @PathVariable(value = "id") Long id,
            @RequestBody @Valid OutsourceCompanyReq req
    ) {
        req.setId(id);
        if (!req.isValidEmailList()) {
            throw new CjjClientException(500, String.format("邮箱格式错误 (%s)", req.getEmail()));
        }

        return outSourceCollectionService.updateCompanyById(req);
    }
}
