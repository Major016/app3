package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.service.service.CaseInitDataResourceService;
import cn.fintecher.fplms.service.service.OutsourceSyncService;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/caseUpdateController")
@Api(value = "案件更新相关接口")
public class CaseUpdateController {

    @Autowired
    private CaseInitDataResourceService dataResourceService;

    @Autowired
    private OutsourceSyncService outsourceSyncService;


    @GetMapping("/manualUpdateCase")
    @ApiOperation(value = "上游数据手动更新", notes = "上游数据手动更新")
    public void manualUpdateCase() {
        dataResourceService.doOverdueCaseUpdate();
        //同步数据
        outsourceSyncService.dataToOutsource();
    }

    @GetMapping("/repeatHandle")
    @ApiOperation(value = "模拟决策引擎重组分案", notes = "模拟决策引擎重组分案")
    public void repeatHandle() {
        dataResourceService.repeatHandle();
    }

}
