package cn.caijiajia.collectionmeasure.feignclient;

import cn.caijiajia.collectionmeasure.dto.req.BadgeOthersHaveReq;
import cn.caijiajia.collectionmeasure.dto.req.BadgeTeamHaveReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.MyAdornBadgeResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfAndTeamBadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfBadgeShowResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 徽章服务
 */
@FeignClient(name = "collectionmeasure", path = "collectionmeasure/badge")
public interface BadgeFeignClient {

        /**
         * 我佩戴的徽章
         *
         * @param userName   用户名
         * @param tenantCode 业务线(租户)
         * @param count      显示数量
         * @param wearTypes  佩戴类型
         * @return List<MyAdornBadgeResp>
         */
        @ApiOperation(value = "我佩戴的徽章", notes = "我佩戴的徽章")
        @GetMapping("/wall/my/badge/adorn")
        List<MyAdornBadgeResp> myBadgeAdorn(@RequestParam(value = "userName") String userName,
                                            @RequestParam(value = "tenantCode") String tenantCode,
                                            @RequestParam(value = "count") Integer count,
                                            @RequestParam(value = "wearTypes") List<Integer> wearTypes);

        /**
         * 我的徽章墙展示
         *
         * @param userName   用户名
         * @param tenantCode 业务线(租户)
         * @param count      显示数量
         * @return List<BadgeShowResp>
         */
        @ApiOperation(value = "我的徽章墙展示", notes = "我的徽章墙展示")
        @GetMapping(value = "/wall/my/badge/have")
        SelfBadgeShowResp myBadgeShow(@RequestParam(value = "userName") String userName,
                                      @RequestParam(value = "tenantCode") String tenantCode,
                                      @RequestParam(value = "count") Integer count);
        
        /**
         * 未获得徽章墙展示
         *
         * @param userName   用户名
         * @param tenantCode 业务线(租户)
         * @return List<BadgeShowResp>
         */
        @ApiOperation(value = "未获得徽章墙展示", notes = "未获得徽章墙展示")
        @GetMapping(value = "/wall/my/badge/not/have")
        List<BadgeShowResp> myBadgeNotHave(@RequestParam(value = "userName") String userName,
                                           @RequestParam(value = "tenantCode") String tenantCode);

        /**
         * 领取徽章
         *
         * @param badgeSerial 徽章流水号
         * @param userName    用户名
         */
        @ApiOperation(value = "领取徽章", notes = "领取徽章")
        @GetMapping(value = "/wall/get/badge")
        void getBadge(@RequestParam(value = "badgeSerial") String badgeSerial, @RequestParam(value = "userName") String userName);

        /**
         * 佩戴/摘下徽章
         *
         * @param badgeSerial 徽章流水号
         * @param badgeKey    徽章key
         * @param adornStatus 佩戴状态
         * @param userName    用户名
         * @param wearType    佩戴类型
         * @param tenantCode  业务线(租户)
         * @param maxCount     最大数量
         */
        @ApiOperation(value = "佩戴/摘下徽章", notes = "佩戴/摘下徽章")
        @GetMapping(value = "/wall/isAdorn/badge")
        void isAdornBadge(@RequestParam(value = "badgeSerial") String badgeSerial,
                          @RequestParam(value = "badgeKey") String badgeKey,
                          @RequestParam(value = "adornStatus") Integer adornStatus,
                          @RequestParam(value = "userName") String userName,
                          @RequestParam(value = "wearType") Integer wearType,
                          @RequestParam(value = "tenantCode") String tenantCode,
                          @RequestParam(value = "maxCount") Integer maxCount);

        /**
         * 团队徽章墙展示
         * @param req BadgeTeamHaveReq
         * @return List<BadgeShowResp>
         */
        @ApiOperation(value = "团队徽章墙展示", notes = "团队徽章墙展示")
        @PostMapping(value = "/wall/team/badge/have")
        SelfAndTeamBadgeShowResp teambadgeShow(@Validated @RequestBody BadgeTeamHaveReq req);

        /**
         * 他人徽章墙展示
         * @param req req
         * @return List<ViewSimilarityResp>
         */
        @ApiOperation(value = "他人徽章墙展示", notes = "未获得徽章墙展示")
        @PostMapping(value = "/wall/others/badge/have")
        List<BadgeShowResp> otherbadgeHave(@Validated @RequestBody BadgeOthersHaveReq req);
}
