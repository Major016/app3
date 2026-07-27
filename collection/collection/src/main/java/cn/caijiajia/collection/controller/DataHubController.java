package cn.caijiajia.collection.controller;

import cn.caijiajia.autoaudit.common.req.GetItemValueReq;
import cn.caijiajia.collection.bo.BatchNoTableEnum;
import cn.caijiajia.collection.common.req.QueryValueListReq;
import cn.caijiajia.collection.common.req.ProductAdjustInfoReq;
import cn.caijiajia.collection.common.resp.BScore;
import cn.caijiajia.collection.datahub.domain.ContactList;
import cn.caijiajia.collection.datahub.domain.RiskCustomBehaviorScoreCard;
import cn.caijiajia.collection.datahub.domain.RiskProductAdjustInfo;
import cn.caijiajia.collection.service.DataHubService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

/**
 * Created by roderickWang on 9/11/17.
 */
@RestController
public class DataHubController {
    @Autowired
    private DataHubService dataHubService;

    @RequestMapping(value = "/{uid}/BScore", method = RequestMethod.GET)
    public BScore getBScore(@PathVariable String uid) {
        return dataHubService.getBScore(uid);
    }

    @RequestMapping(value = "/BScore", method = RequestMethod.POST)
    public Map<String, Object> getRiskBscoreCard(String uid) {
        return dataHubService.getRiskBscoreCard(uid);
    }

    @RequestMapping(value = "/BScore", method = RequestMethod.GET)
    public Map<String, Object> getRiskBscoreCardByGet(String uid) {
        return dataHubService.getRiskBscoreCard(uid);
    }

    @RequestMapping(value = "/{uid}/label", method = RequestMethod.GET)
    public Map<String, String> getLabel(@PathVariable String uid) {
        return dataHubService.getLabelScore(uid);
    }

    @RequestMapping(value = "/user/labels", method = RequestMethod.POST)
    public Map<String, String> getInputItemValues(@RequestBody List<JSONObject> inputItemReqList) throws Exception {
        GetItemValueReq getItemValueReq = GetItemValueReq.builder().inputItemReqList(inputItemReqList).build();
        getItemValueReq.initReq();
        if (StringUtils.isEmpty(getItemValueReq.getUid())) {
            getItemValueReq.setUid(ParameterThreadLocal.getUid());
        }
        return dataHubService.getLabelScore(getItemValueReq.getUid());
    }

    @RequestMapping(value = "/adjustInfo/{batchNo}/{cursor}", method = RequestMethod.GET)
    public List<RiskProductAdjustInfo> getAdjustInfo(@PathVariable @NotBlank String batchNo, @PathVariable Integer cursor) {
        return dataHubService.getAdjustInfo(batchNo, cursor);
    }

    @RequestMapping(value = "/adjustInfo/lastCursor", method = RequestMethod.POST)
    public Integer getLastAdjustCursor(@RequestBody @Valid ProductAdjustInfoReq productAdjustInfoReq) {
        return dataHubService.getLastAdjustCursor(productAdjustInfoReq);
    }

    @RequestMapping(value = "/batchNos/daily", method = RequestMethod.GET)
    public Object getDailyBatchNos(String date, BatchNoTableEnum table) throws Exception {
        return dataHubService.getDailyBatchNos(new SimpleDateFormat("yyyyMMdd").parse(date), table);
    }

    @RequestMapping(value = "/batchNos/count", method = RequestMethod.GET)
    public Object getBatchNoCount(String batchNo, BatchNoTableEnum table) {
        return dataHubService.getBatchNoCount(batchNo, table);
    }

    @RequestMapping(value = "/batchNos/data", method = RequestMethod.GET)
    public Object getDailyBatchNosData(String batchNo, Integer etlId, Integer limit, BatchNoTableEnum table) {
        return dataHubService.getBatchNoData(table, batchNo, etlId, limit);
    }

    @RequestMapping(value = "/preLoanLabel/{uid}", method = RequestMethod.GET)
    public Object getPreLoanLabel(@PathVariable @NotEmpty String uid) {
        return dataHubService.getPreLoanLabel(uid);
    }


    @RequestMapping(value = "/{uid}/userContact", method = RequestMethod.GET)
    public Object getUserContact(@PathVariable String uid) {
        return dataHubService.getUserContactByUid(uid);
    }

    @RequestMapping(value = "collection/contactList", method = RequestMethod.GET)
    public List<ContactList> getContactListByCustNo(String customerNo) {
        return dataHubService.getContactListByCustNo(customerNo);
    }

    @RequestMapping(value = "/riskCustomBehaviorScoreCard", method = RequestMethod.GET)
    public List<RiskCustomBehaviorScoreCard> getRiskCustomBehaviorScoreCardList(Integer etlId, String size){
        return dataHubService.queryBscoreBatchFromDatahub(etlId,size);
    }



    /**
     * 获取离线结果的输入项的接口
     * @param uid
     * @return
     */
    @RequestMapping(value = "/offlineBScoreResult", method = RequestMethod.GET)
    public Map<String, Object> getCustomOfflineScoreResult(String uid) {
        return dataHubService.getCustomOfflineScoreResult(uid);
    }

    @PostMapping("/queryValueListByUid")
    public Map<String,String> queryValueListByUid(@RequestBody QueryValueListReq req){
        return dataHubService.queryValueListByUid(req);
    }
}
