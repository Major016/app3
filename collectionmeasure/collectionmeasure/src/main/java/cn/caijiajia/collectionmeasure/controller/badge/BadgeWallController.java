package cn.caijiajia.collectionmeasure.controller.badge;


import cn.caijiajia.collectionmeasure.application.service.badge.BadgeWearService;
import cn.caijiajia.collectionmeasure.dto.req.BadgeOthersHaveReq;
import cn.caijiajia.collectionmeasure.dto.req.BadgeTeamHaveReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.MyAdornBadgeResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfAndTeamBadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfBadgeShowResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 徽章墙
 */
@RestController
@Api(value = "徽章墙")
@RequestMapping("/badge/wall")
@Slf4j
public class BadgeWallController {

    @Resource
    private BadgeWearService badgeWearService;

    /**
     * 我佩戴的徽章
     * @param userName 用户名
     * @param tenantCode 业务线(租户)
     * @param count 显示数量
     * @param wearTypes 佩戴类型
     * @return List<MyAdornBadgeResp>
     */
    @ApiOperation(value = "我佩戴的徽章", notes = "我佩戴的徽章")
    @GetMapping("/my/badge/adorn")
    public List<MyAdornBadgeResp> myBadgeAdorn(@RequestParam(value = "userName") String userName,
                                               @RequestParam(value = "tenantCode") String tenantCode,
                                               @RequestParam(value = "count") Integer count,
                                               @RequestParam(value = "wearTypes") List<Integer> wearTypes) {
        return badgeWearService.myBadgeAdorn(userName, tenantCode,  count, wearTypes);
    }

    /**
     * 我的徽章墙展示
     * @param userName 用户名
     * @param tenantCode 业务线(租户)
     * @param count 显示数量
     * @return SelfBadgeShowResp
     */
    @ApiOperation(value = "我的徽章墙展示", notes = "我的徽章墙展示")
    @GetMapping(value = "/my/badge/have")
    public SelfBadgeShowResp mybadgeShow(@RequestParam(value = "userName") String userName,
                                         @RequestParam(value = "tenantCode") String tenantCode,
                                         @RequestParam(value = "count") Integer count){
        return badgeWearService.myBadgeShow(userName, tenantCode, count);
    }

    /**
     * 团队徽章墙展示
     * @param req BadgeTeamHaveReq
     * @return List<BadgeShowResp>
     */
    @ApiOperation(value = "团队徽章墙展示", notes = "团队徽章墙展示")
    @PostMapping(value = "/team/badge/have")
    public SelfAndTeamBadgeShowResp teamBadgeShow(@Validated @RequestBody BadgeTeamHaveReq req){
        return badgeWearService.teamBadgeShow(req);
    }

    /**
     * 未获得徽章墙展示
     * @param userName 用户名
     * @param tenantCode 业务线(租户)
     * @return List<BadgeShowResp>
     */
    @ApiOperation(value = "未获得徽章墙展示", notes = "未获得徽章墙展示")
    @GetMapping(value = "/my/badge/not/have")
    public List<BadgeShowResp> mybadgeNotHave(@RequestParam(value = "userName") String userName,
                                              @RequestParam(value = "tenantCode") String tenantCode){
        return badgeWearService.mybadgeNotHave(userName, tenantCode);
    }

    /**
     * 他人徽章墙展示
     * @param req req
     * @return List<ViewSimilarityResp>
     */
    @ApiOperation(value = "他人徽章墙展示", notes = "未获得徽章墙展示")
    @PostMapping(value = "/others/badge/have")
    public List<BadgeShowResp> otherbadgeHave(@Validated @RequestBody BadgeOthersHaveReq req){
        return badgeWearService.getOthersBadgeHave(req);
    }

    /**
     * 领取徽章
     * @param badgeSerial 徽章流水号
     * @param userName 用户名
     */
    @ApiOperation(value = "领取徽章", notes = "领取徽章")
    @GetMapping(value = "/get/badge")
    public void getbadge(@RequestParam(value = "badgeSerial") String badgeSerial,@RequestParam(value = "userName") String userName){
        badgeWearService.getbadge(badgeSerial, userName);
    }

    /**
     * 佩戴/摘下徽章
     * @param badgeSerial 徽章流水号
     * @param badgeKey 徽章key
     * @param adornStatus 佩戴状态
     * @param userName 用户名
     * @param wearType 佩戴类型
     * @param tenantCode 业务线(租户)
     * @param maxCount 显示数量
     */
    @ApiOperation(value = "佩戴/摘下徽章", notes = "佩戴/摘下徽章")
    @GetMapping(value = "/isAdorn/badge")
    public void isAdornbadge(@RequestParam(value = "badgeSerial") String badgeSerial,
                             @RequestParam(value = "badgeKey") String badgeKey,
                             @RequestParam(value = "adornStatus") Integer adornStatus,
                             @RequestParam(value = "userName") String userName,
                             @RequestParam(value = "wearType") Integer wearType,
                             @RequestParam(value = "tenantCode") String tenantCode,
                             @RequestParam(value = "maxCount") Integer maxCount){
        badgeWearService.isAdornbadge(badgeSerial, badgeKey, adornStatus, userName, wearType, tenantCode, maxCount);
    }
}
