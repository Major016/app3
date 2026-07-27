package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.domain.CollectionFAmqueOperationLableAll;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryDto;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryReq;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryResp;
import cn.caijiajia.collection.service.AmqueOpLabelService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/amque/oplabel")
@Api(description = "查询贷后标签")
public class AmqueOpLabelController {

    @Autowired
    AmqueOpLabelService amqueOpLabelService;

    @ApiOperation(value = "查询用户贷后标签", notes = "查询用户贷后标签", httpMethod = "GET")
    @RequestMapping(value = "/query/{cttPhnNo}", method = RequestMethod.GET)
    @ApiImplicitParam(name = "cttPhnNo", value = "手机号", dataType = "STRING")
    public CollectionFAmqueOperationLableAll receiveRecord(@PathVariable("cttPhnNo") String cttPhnNo) {
        return amqueOpLabelService.queryByPhn(cttPhnNo);
    }

    @ApiOperation(value = "查询AmQue历史催记", notes = "查询AmQue历史催记", httpMethod = "POST")
    @RequestMapping(value = "/queryHistory", method = RequestMethod.POST)
    public JSONObject queryHistory(@RequestBody AmqueCuiJiHistoryReq req) {
        return amqueOpLabelService.queryHistory(req);
    }
}
