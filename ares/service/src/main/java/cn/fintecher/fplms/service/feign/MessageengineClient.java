package cn.fintecher.fplms.service.feign;

import cn.caijiajia.messageengine.common.response.MessageRecordResp;
import cn.caijiajia.messageengine.common.response.PageResp;
import cn.caijiajia.messageengine.common.response.sms.SmsInboundResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * MessageengineClient
 */
@FeignClient(
        name = "messageengine",
        path = "/messageengine"
)
public interface MessageengineClient {

    /**
     * 分页查询消息通道任务
     *
     * @param uid            客户UID
     * @param receiver       接收人
     * @param messageChannel 触达任务通道
     * @param status         状态
     * @param startDate      开始时间
     * @param endDate        结束时间
     * @param pageNum        当前页
     * @param pageSize       每页大小
     * @return PageResp<MessageRecordResp>
     */
    @GetMapping({"/query/records"})
    PageResp<MessageRecordResp> queryMessageChannelTasksByPage(@RequestParam("uid") String uid,
                                                               @RequestParam("receiver") String receiver,
                                                               @RequestParam("messageChannel") String messageChannel,
                                                               @RequestParam("status") String status,
                                                               @RequestParam("startDate") String startDate,
                                                               @RequestParam("endDate") String endDate,
                                                               @RequestParam("pageNum") Integer pageNum,
                                                               @RequestParam("pageSize") Integer pageSize
    );

    /**
     * 查询短信
     *
     * @param mobiles   mobiles
     * @param startDate startDate
     * @param endDate   endDate
     * @param pageNum   pageNum
     * @param pageSize  pageSize
     * @return PageResp<SmsInboundResp>
     */
    @GetMapping({"/query/sms/inbounds"})
    PageResp<SmsInboundResp> querySmsInbounds(@RequestParam("mobile") String mobiles, @RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate, @RequestParam("pageNum") Integer pageNum, @RequestParam("pageSize") Integer pageSize);
}
