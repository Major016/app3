package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.model.request.CaseAndContactInfoResp;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.service.model.response.PredictCallBlackListResultResp;
import cn.fintecher.fplms.service.service.PredictCallCommonInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 *
 * @author xiongzixuan.
 * @date 2022/2/21.
 */
@RestController
@RequestMapping(value = "/predict/call/common")
public class PredictCallCommonInfoController {

    @Autowired
    private PredictCallCommonInfoService predictCallCommonInfoService;



    /**
     * 查询案件最近的电话码
     * @param caseNumber
     * @param phone
     * @return
     */
    @GetMapping("/latest/phone/code")
    public String getLatestPhoneCode(@RequestParam("caseNumber") String caseNumber, @RequestParam("phone") String phone){
        return predictCallCommonInfoService.getLatestPhoneCode(caseNumber,phone);
    }

    /**
     * 黑名单判断
     * @param caseNumber
     * @param phone
     * @return
     */
    @GetMapping("/black/list/judge")
    public PredictCallBlackListResultResp getBlackListResult(@RequestParam("caseNumber") String caseNumber,  @RequestParam("phone")String phone, @RequestParam("contactType")String contactType) {
        return predictCallCommonInfoService.getBlackListResult(caseNumber,phone, contactType);
    }




    /**
     * 查询案件及联系人信息
     * @param caseNumber
     */
    @GetMapping("/case/contact/{caseNumber}")
    public CaseAndContactInfoResp getCaseAndContactInfo(@PathVariable("caseNumber")String caseNumber){
        return predictCallCommonInfoService.getCaseAndContactInfo(caseNumber);
    }

    /**
     * 根据客户号获取城市
     * @param caseNumber
     */
    @GetMapping("/case/getZhuCuiCity/{caseNumber}")
    public String getZhuCuiCity(@PathVariable("caseNumber")String caseNumber){
        return predictCallCommonInfoService.getZhuCuiCity(caseNumber);
    }


}
