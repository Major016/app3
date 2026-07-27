package cn.fintecher.fplms.service.web;

import cn.caijiajia.collectionchannel.dto.resp.pressingkey.PressingKeyResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import io.swagger.annotations.Api;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/3/31
 */
@Api(value = "施压点相关接口")
@RestController
@RequestMapping("/api/pressingKey")
public class PressingKeyController {
    private final static Logger logger = LoggerFactory.getLogger(PressingKeyController.class);
    @Autowired
    CollectionChannelFeignClient collectionChannelFeignClient;

    @GetMapping({"/pressingKeyByMonth"})
    public PressingKeyResp queryPressingKeyMonthSummary(@RequestParam("type") String type,
                                                 @RequestParam("uid") String uid) {
        try {
            return collectionChannelFeignClient.queryPressingKeyMonthSummary(type, uid);
        } catch (Exception e) {
            logger.error("调用collectionchannel 施压点月度汇总接口异常", e);
        }
        return null;
    }

    @GetMapping({"/pressingKeyByDay"})
    public PressingKeyResp queryPressingKeyDaySummary(@RequestParam("type") String type,
                                               @RequestParam("uid") String uid,
                                               @RequestParam("session_year") String session_year,
                                               @RequestParam("session_month") String session_month,
                                               @RequestParam(value = "pressing_tool",required = false) String pressing_tool) {
        try {
            return collectionChannelFeignClient.queryPressingKeyDaySummary(type, uid, session_year, session_month, pressing_tool);
        } catch (Exception e) {
            logger.error("调用collectionchannel 施压点每日汇总接口异常", e);
        }
        return null;
    }

}
