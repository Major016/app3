package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.resp.AresCaseInfoResp;
import cn.caijiajia.collectionengine.service.AresCaseInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AresCaseInfoController {

    @Autowired
    private AresCaseInfoService aresCaseInfoService;

    @GetMapping("/ares/case/info")
    public AresCaseInfoResp getCaseInfo(@RequestParam(value = "uid") String uid){
        return aresCaseInfoService.getCaseInfo(uid);
    }

}
