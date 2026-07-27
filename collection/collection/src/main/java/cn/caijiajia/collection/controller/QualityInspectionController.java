package cn.caijiajia.collection.controller;


import cn.caijiajia.collection.dto.QualityInspectionReq;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.service.QualityInspectionService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/qi")
@Slf4j
@Api(description = "接收质检回调接口")
public class QualityInspectionController {

    @Autowired
    private QualityInspectionService qualityInspectionService;

    @RequestMapping(value = "/callback/{supplierCode}/insert", method = RequestMethod.POST)
    public Object insert(@PathVariable String supplierCode, @RequestBody@Valid QualityInspectionReq qualityInspectionReq) {
        try {
            qualityInspectionService.save(supplierCode, qualityInspectionReq);
        } catch (Exception e) {
            log.error("实时催记记录保存出错={}", e);
            return new CommonResult(false, 500, "接收失败");
        }
        return new CommonResult(true, 0, "接收成功");
    }
}

