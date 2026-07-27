package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.application.service.pressingkey.PressingKeyService;
import cn.caijiajia.collectionchannel.dto.req.pressingkey.PressingKeyByDayReq;
import cn.caijiajia.collectionchannel.dto.req.pressingkey.PressingKeyByMonthReq;
import cn.caijiajia.collectionchannel.dto.resp.pressingkey.PressingKeyByDayResp;
import cn.caijiajia.collectionchannel.dto.resp.pressingkey.PressingKeyByMonthResp;
import cn.caijiajia.collectionchannel.dto.resp.pressingkey.PressingKeyResp;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Objects;

/**
 * The type Pressing key controller.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/28
 */
@Api(value = "施压点相关接口")
@RestController
@Slf4j
public class PressingKeyController {
    @Autowired
    private PressingKeyService pressingKeyService;

    /**
     * Query pressing key month summary pressing key resp.
     *
     * @param pressingKeyByMonthReq the pressing key by month req
     * @return the pressing key resp
     */
    @GetMapping("/pressingKeyByMonth")
    public PressingKeyResp queryPressingKeyMonthSummary(@Valid PressingKeyByMonthReq pressingKeyByMonthReq) {
        try {
            PressingKeyByMonthResp pressingKeyByMonthResp = pressingKeyService.queryPressingKeyMonthSummary(pressingKeyByMonthReq);
            return PressingKeyResp.success(Objects.nonNull(pressingKeyByMonthResp)?pressingKeyByMonthResp.getData():null);
        } catch (Exception e) {
            log.error("pressingKeyByMonth 异常");
        }
        return PressingKeyResp.error();
    }

    /**
     * Query pressing key day summary pressing key resp.
     *
     * @param pressingKeyByDayReq the pressing key by day req
     * @return the pressing key resp
     */
    @GetMapping("/pressingKeyByDay")
    public PressingKeyResp queryPressingKeyDaySummary(@Valid PressingKeyByDayReq pressingKeyByDayReq) {
        try {
            PressingKeyByDayResp pressingKeyByDayResp = pressingKeyService.queryPressingKeyDaySummary(pressingKeyByDayReq);
            return PressingKeyResp.success(Objects.nonNull(pressingKeyByDayResp)?pressingKeyByDayResp.getData():null);
        } catch (Exception e) {
            log.error("pressingKeyByDay 异常");
        }
        return PressingKeyResp.error();
    }

}
