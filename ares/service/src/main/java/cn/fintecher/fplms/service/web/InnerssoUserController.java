package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import cn.fintecher.fplms.service.service.InnerssoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(value = "innerssoUser用户信息")
@RequestMapping("/api/innerssoUser")
public class InnerssoUserController {

    @Autowired
    private InnerssoService innerssoService;

    @GetMapping("/getInnerssoUser")
    @ApiOperation(value = "innersso用户信息", notes = "innersso用户信息")
    public ResponseEntity getInnerssoUser(@RequestParam("userName") String userName){
        InnerssoUser innerssoUser = innerssoService.getInnerssoUser(userName);
        return ResponseEntity.ok().body(innerssoUser);
    }
}
