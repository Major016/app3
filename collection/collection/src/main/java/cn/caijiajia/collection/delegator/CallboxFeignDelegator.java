package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.CustomerInfo;
import cn.caijiajia.collection.dto.CustomerResp;
import cn.caijiajia.collection.dto.DeductForm;
import cn.caijiajia.collection.dto.RepaymentTrialForm;
import cn.caijiajia.collection.dto.StagePlanResp;
import cn.caijiajia.collection.form.Record;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Auther: roman.xu
 * @Date: 2019-06-20 20:03
 * @Description:
 */
@FeignClient(value = "callbox",path ="/callbox")
public interface CallboxFeignDelegator {

    @PutMapping(value = "/records/durations")
    int update_Durations(@RequestBody List<Record> records);

}
