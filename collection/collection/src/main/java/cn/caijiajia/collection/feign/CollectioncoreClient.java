package cn.caijiajia.collection.feign;

import cn.caijiajia.collectioncore.common.req.AsrTextReq;
import cn.caijiajia.collectioncore.common.resp.AsrText;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "collectioncore",path = "/collectioncore")
@Service
public interface CollectioncoreClient {

    @GetMapping("/queryConnectCountByUid")
    Map<String,Long> queryConnectCountByUid(@RequestParam("uid") String uid);

    @GetMapping("/getItemValueV2")
    String getItemValueV2(@RequestParam("uid") String uid);

    /**
     * 昨日注册本人电话接通次数AC
     *
     * @param uid uid
     * @return String
     */
    @GetMapping(value = "/getCallsSelfCntAcYd")
    String getCallsSelfCntAcYd(@RequestParam("uid") String uid);

    /**
     * 今日注册本人电话接通次数AC
     *
     * @param uid uid
     * @return String
     */
    @GetMapping(value = "/getCallsSelfCntAcTd")
    String getCallsSelfCntAcTd(@RequestParam("uid") String uid);

    /**
     * 客户当日转人工拨号结果
     * @param uid uid
     * @return String
     */
    @GetMapping(value = "/getToManualResult")
    String getToManualResult(@RequestParam("uid") String uid);

    /**
     * 工作手机输入项
     * http://wiki.caijj.net/pages/viewpage.action?pageId=255765327
     * @return 工作手机，当日客户最后一次回复后经办发送短信的次数
     */
    @GetMapping("/workphone/msg/replyCount/{phone}")
    String replyCount(@PathVariable("phone") String phone);

    @PostMapping(value = "/quality/asr/result")
    ResultDto<List<AsrText>> asrTextResult(@RequestBody AsrTextReq req);

}
