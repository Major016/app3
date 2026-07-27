package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.service.service.PTPService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Api("PTPController")
public class PTPController {

    @Autowired
    private PTPService ptpService;

    @ApiOperation("获取承诺还款留存天数")
    @GetMapping("/retained/days")
    public String getRetainedDays(@RequestParam("caseNumber") String caseNumber){
        return ptpService.getRetainedDays(caseNumber);
    }
}
