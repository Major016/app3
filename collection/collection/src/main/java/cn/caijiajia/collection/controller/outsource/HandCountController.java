package cn.caijiajia.collection.controller.outsource;

import cn.caijiajia.collection.common.req.outsource.HandCountReq;
import cn.caijiajia.collection.service.outsource.OutsourceHandCountService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/outsource")
@Api(description = "委外自动化-手别功能管理")
public class HandCountController {

    @Autowired
    private OutsourceHandCountService outsourceHandCountService;

    @ApiOperation(value = "查询手别分页数据", notes = "查询手别分页数据", httpMethod = "POST")
    @RequestMapping(value = "/hand_counts", method = RequestMethod.GET)
    public Object updateHandCount(
            @RequestParam(value = "unitId") Long unitId,
            @RequestParam(value = "pages", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo
    ) {
        if (pageSize > 50) {
            throw new CjjClientException(30000, "每页数据不能超过 50");
        }
        return outsourceHandCountService.getHandCountDataPage(unitId, pageSize, pageNo);
    }


    @ApiOperation(value = "根据委外公司增加手别", notes = "根据委外公司增加手别", httpMethod = "POST")
    @RequestMapping(value = "/{unit_id}/hand_counts", method = RequestMethod.POST)
    public Object addHandCount(
            @PathVariable("unit_id") Long unitId,
            @RequestBody HandCountReq handCountReq
    ) {
        return outsourceHandCountService.addHandCount(unitId, handCountReq);
    }

    @ApiOperation(value = "更新指定手别", notes = "更新指定手别", httpMethod = "POST")
    @RequestMapping(value = "/hand_counts/{id}", method = RequestMethod.POST)
    public Object updateHandCount(
            @PathVariable("id") Long id,
            @RequestBody HandCountReq handCountReq
    ) {
        return outsourceHandCountService.updateHandCount(id, handCountReq);
    }

    @ApiOperation(value = "更新指定手别管理的字段", notes = "更新指定手别管理的字段", httpMethod = "POST")
    @RequestMapping(value = "/hand_counts/{id}/dataCols", method = RequestMethod.POST)
    public Object updateHandCountDataCols(
            @PathVariable("id") Long id,
            @RequestBody HandCountReq handCountReq
    ) {
        return outsourceHandCountService.updateHandCountDataCols(id, handCountReq);
    }

    @ApiOperation(value = "删除指定手别", notes = "删除指定手别", httpMethod = "DELETE")
    @RequestMapping(value = "/hand_counts/{id}", method = RequestMethod.DELETE)
    public Object deleteHandCount(
            @PathVariable("id") Long id
    ) {
        return outsourceHandCountService.deleteHandCount(id);
    }
}
