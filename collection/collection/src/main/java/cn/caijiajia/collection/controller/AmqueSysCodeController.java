package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.amque.domain.TSysCode;
import cn.caijiajia.collection.service.AmqueSysCodeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/amque/code")
public class AmqueSysCodeController {


    @Autowired
    private AmqueSysCodeService amqueSysCodeService;

    @GetMapping("/sysCode")
    @ApiOperation(value = "查询amque字典", httpMethod = "GET")
    public List<TSysCode> getAmqueSysCode(@RequestParam("codeCategory") String codeCategory){
        return amqueSysCodeService.getAmqueSysCode(codeCategory);
    }

}
