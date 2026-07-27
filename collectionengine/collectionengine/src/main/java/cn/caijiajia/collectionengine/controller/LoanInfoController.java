package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.dto.LoanInfoDto;
import cn.caijiajia.collectionengine.service.LoanInfoService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * loancore  tnqBill 包装接口
 */
@Log4j2
@RestController
@RequestMapping("loanInfo")
public class LoanInfoController {

    @Autowired
    private LoanInfoService loanInfoService;

    /**
     * 根据传入uid、渠道、状态查询loancore对应订单，调用channelCore 查询二级渠道
     * @param loanInfo
     * @return
     */
    @PostMapping("getLoanCoreData")
    public Map<String, List<Map<String, Object>>> getLoanCoreData(@RequestBody LoanInfoDto loanInfo) {
        return loanInfoService.getLoanCoreData(loanInfo);
    }

}
