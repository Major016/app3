package cn.caijiajia.collection.controller.outsource;

import cn.caijiajia.collection.service.outsource.DictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/outsource/dicts")
@Api(description = "委外自动化-字典管理")
public class DIctController {

    @Autowired
    private DictService dictService;

    @ApiOperation(value = "获得手别管理字段数据", notes = "获得手别管理字段数据", httpMethod = "GET")
    @RequestMapping(value = "/customer_field", method = RequestMethod.GET)
    public Object getCustomerInfoField() {
        return dictService.getHandCountField();
    }

    @ApiOperation(value = "获得手别管理字段数据", notes = "获得手别管理字段数据", httpMethod = "GET")
    @RequestMapping(value = "/companies", method = RequestMethod.GET)
    public Object getCompanyDict() {
        return dictService.getCompanyDict();
    }

    @ApiOperation(value = "获得客户状态", notes = "获得客户状态", httpMethod = "GET")
    @RequestMapping(value = "/customers/status", method = RequestMethod.GET)
    public Object getCustomerStatusDict() {
        return dictService.getCustomerStatusDict();
    }

    @ApiOperation(value = "获得客户状态", notes = "获得客户状态", httpMethod = "GET")
    @RequestMapping(value = "/batches/status", method = RequestMethod.GET)
    public Object getBatchStatusDict() {
        return dictService.getBatchStatusDict();
    }
}
