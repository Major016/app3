package cn.caijiajia.aresplus.controller.outsource;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.outsource.OutSourceAllotService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/outSource")
public class OutSourceAllotController {

    @Autowired
    private OutSourceAllotService outSourceAllotService;


    @ApiOperation(value = "委外手动分案", notes = "委外主催及协催分案")
    @PostMapping("/allot")
    public void outSourceManualAllot(@RequestBody @Valid ManualAllotRequest request, @ApiIgnore @CurrentOperator UserModel userModel){
        outSourceAllotService.outSourceManualAllot(request, userModel);
    }


}
