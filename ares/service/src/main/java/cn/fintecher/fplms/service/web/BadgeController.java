package cn.fintecher.fplms.service.web;

import cn.caijiajia.collectionmeasure.dto.req.BadgeOthersHaveReq;
import cn.caijiajia.collectionmeasure.dto.req.BadgeTeamHaveReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.MyAdornBadgeResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfAndTeamBadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfBadgeShowResp;
import cn.caijiajia.collectionmeasure.feignclient.BadgeFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.RoleService;
import cn.fintecher.fplms.service.service.UserService;
import cn.hutool.core.lang.Pair;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户徽章
 */
@Slf4j
@RestController
@RequestMapping("/api/badge")
public class BadgeController {

    @Resource
    private BadgeFeignClient badgeFeignClient;

    @Resource
    private Configs configs;

    @Resource
    private UserRepository userRepository;

    @Resource
    private DepartmentRepository departmentRepository;

    @Resource
    private RoleService roleService;

    @Resource
    private UserService userService;

    /**
     * 我佩戴的徽章
     * @param userModel     userModel
     * @return List<ViewSimilarityResp>
     */
    @ApiOperation(value = "我佩戴的徽章", notes = "我佩戴的徽章")
    @GetMapping("/my/badge/adorn")
    public List<MyAdornBadgeResp> myBadgeAdorn(@ApiIgnore @CurrentOperator UserModel userModel) {
        return badgeFeignClient.myBadgeAdorn(userModel.getUserName(), AresContstant.POST_LOAN, 5, Lists.newArrayList(1));
    }

    /**
     * 我的徽章墙展示
     * @param userModel userModel
     * @return SelfAndTeamBadgeShowResp
     */
    @ApiOperation(value = "我的徽章墙展示", notes = "我的徽章墙展示")
    @GetMapping(value = "/my/badge/have")
    public SelfBadgeShowResp myBadgeShow(@ApiIgnore @CurrentOperator UserModel userModel){
        Map<String, Integer> aresBadgeWearMaxCount = configs.getAresBadgeWearMaxCount();
        Integer count = aresBadgeWearMaxCount.get("251560012259");
        return badgeFeignClient.myBadgeShow(userModel.getUserName(), AresContstant.POST_LOAN, count);
    }

    /**
     * 团队徽章墙展示
     * @param userModel userModel
     * @return SelfAndTeamBadgeShowResp
     */
    @ApiOperation(value = "团队徽章墙展示", notes = "团队徽章墙展示")
    @GetMapping(value = "/team/badge/have")
    public SelfAndTeamBadgeShowResp teamBadgeShow(@ApiIgnore @CurrentOperator UserModel userModel){
        //判断登录人是不是机构负责人
        Map<String, Integer> aresBadgeWearMaxCount = configs.getAresBadgeWearMaxCount();
        Integer count = aresBadgeWearMaxCount.get("251560012260");
        Long deptId = userModel.getDeptId();
        String deptOwnerUserName = departmentRepository.queryDeptOwnerUserNameById(deptId);
        String userName = userModel.getUserName();
        if(StringUtils.isEmpty(deptOwnerUserName) || !deptOwnerUserName.equals(userName)){
            //说明不是机构负责人。就不能展示团队徽章
            count = aresBadgeWearMaxCount.get("251560012259");
            SelfBadgeShowResp selfBadgeShowResp = badgeFeignClient.myBadgeShow(userName, AresContstant.POST_LOAN, count);
            SelfAndTeamBadgeShowResp selfAndTeamBadgeShowResp = new SelfAndTeamBadgeShowResp();
            selfAndTeamBadgeShowResp.setSelfShowResp(selfBadgeShowResp.getSelfShowResp());
            selfAndTeamBadgeShowResp.setTeamShowResp(new ArrayList<>());
            selfAndTeamBadgeShowResp.setIsMaxEqualWear(selfBadgeShowResp.getIsMaxEqualWear());
            return selfAndTeamBadgeShowResp;
        }

        //获取登录人当前机构和子机构的所有人
        List<String> userNamesByDeptOwner = getUserNamesByDeptOwner(userModel);
        //userNamesByDeptOwner中剔除自己
        userNamesByDeptOwner = userNamesByDeptOwner.stream().filter(name -> !name.equals(userName)).collect(Collectors.toList());

        //下属员工的数量不能大于 badgeTeamUserCountMax
        if (userNamesByDeptOwner.size() > configs.getBadgeTeamUserCountMax()) {
            //只能查询个人徽章不能查询团队徽章
            SelfBadgeShowResp selfBadgeShowResp = badgeFeignClient.myBadgeShow(userName, AresContstant.POST_LOAN, count);
            SelfAndTeamBadgeShowResp selfAndTeamBadgeShowResp = new SelfAndTeamBadgeShowResp();
            selfAndTeamBadgeShowResp.setSelfShowResp(selfBadgeShowResp.getSelfShowResp());
            selfAndTeamBadgeShowResp.setTeamShowResp(new ArrayList<>());
            selfAndTeamBadgeShowResp.setIsMaxEqualWear(selfBadgeShowResp.getIsMaxEqualWear());
            selfAndTeamBadgeShowResp.setTeamErrorMsg("您的机构下人力大于" + configs.getBadgeTeamUserCountMax() + "，徽章无法计算！");
            return selfAndTeamBadgeShowResp;
        }

        BadgeTeamHaveReq req = new BadgeTeamHaveReq();
        req.setUserName(userName);
        req.setTenantCode(AresContstant.POST_LOAN);
        req.setUnderlingNames(userNamesByDeptOwner);
        req.setCount(count);
        return badgeFeignClient.teambadgeShow(req);
    }

    /**
     * 未获得徽章墙展示
     * @param userModel userModel
     * @return List<BadgeShowResp>
     */
    @ApiOperation(value = "未获得徽章墙展示", notes = "未获得徽章墙展示")
    @GetMapping(value = "/my/badge/not/have")
    public List<BadgeShowResp> myBadgeNotHave(@ApiIgnore @CurrentOperator UserModel userModel){
        return badgeFeignClient.myBadgeNotHave(userModel.getUserName(), AresContstant.POST_LOAN);
    }

    /**
     * 他人徽章墙展示
     * @param userName userName
     * @return List<BadgeShowResp>
     */
    @ApiOperation(value = "他人徽章墙展示", notes = "未获得徽章墙展示")
    @GetMapping(value = "/others/badge/have")
    public List<BadgeShowResp> otherBadgeHave(@RequestParam(value = "userName", required = false) String userName){
        //判断用户是否为空
        if(StringUtils.isEmpty(userName)){
            return new ArrayList<>();
        }
        //判断用户是否存在
        User user = userRepository.findOnJobUserByUserName(userName);
        if(Objects.isNull(user)){
            log.info("用户不存在,用户名:{}", userName);
            return new ArrayList<>();
        }
        //然后再判断用户是否有相应的的权限
        Long userId = user.getId();
        Department department = user.getDepartment();
        //先判断是否有组织
        if(Objects.isNull(department)){
            log.info("用户组织不存在,用户id:{}", userId);
            return new ArrayList<>();
        }
        String deptOwnerUserName = department.getDeptOwnerUserName();
        //获取配置
        Map<String, Integer> aresBadgeWearMaxCount = configs.getAresBadgeWearMaxCount();
        Integer count = aresBadgeWearMaxCount.get("251560012259");

        BadgeOthersHaveReq req = new BadgeOthersHaveReq();
        req.setUserName(userName);
        req.setTenantCode(AresContstant.POST_LOAN);
        if(StringUtils.isEmpty(deptOwnerUserName) || !deptOwnerUserName.equals(userName)){
            //说明是经办，只能展示自己的
            req.setCount(count);
            req.setWearTypes(Lists.newArrayList(1));
            req.setUnderlingNames(new ArrayList<>());
            return badgeFeignClient.otherbadgeHave(req);
        } else {
            //是机构负责人 还要看他是否有权限
            Pair<Integer, List<Integer>> wearMaxCount = roleService.getWearMaxCount(userId);
            if (Objects.isNull(wearMaxCount) || Objects.isNull(wearMaxCount.getKey())) {
                return new ArrayList<>();
            }
            Integer key = wearMaxCount.getKey();
            if (5 == key) {
                req.setCount(key);
                req.setWearTypes(Lists.newArrayList(1));
                req.setUnderlingNames(new ArrayList<>());
                return badgeFeignClient.otherbadgeHave(req);
            } else {
                //先获取机构下所有的员工
                List<String> deptAllUserNames = userService.getDeptAllUserNames(department.getId());
                deptAllUserNames = deptAllUserNames.stream().filter(name -> !name.equals(userName)).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(deptAllUserNames)) {
                    req.setCount(key);
                    req.setWearTypes(Lists.newArrayList(1));
                    req.setUnderlingNames(new ArrayList<>());
                    return badgeFeignClient.otherbadgeHave(req);
                }
                //下属员工的数量不能大于 badgeTeamUserCountMax
                if (deptAllUserNames.size() > configs.getBadgeTeamUserCountMax()) {
                    throw new CjjClientException(10007005, "您查询用户的机构下人力大于" + configs.getBadgeTeamUserCountMax() +"，徽章无法计算！");
                }
                req.setCount(key);
                req.setWearTypes(wearMaxCount.getValue());
                return badgeFeignClient.otherbadgeHave(req);
            }
        }

    }

    /**
     * 领取徽章
     * @param badgeSerial badgeSerial
     * @param userModel   userModel
     */
    @ApiOperation(value = "领取徽章", notes = "领取徽章")
    @GetMapping(value = "/get/badge")
    public void getBadge(@RequestParam(value = "badgeSerial") String badgeSerial, @ApiIgnore @CurrentOperator UserModel userModel){
        badgeFeignClient.getBadge(badgeSerial, userModel.getUserName());
    }

    /**
     * 佩戴/摘下徽章
     * @param badgeSerial badgeSerial
     * @param userModel   userModel
     */
    @ApiOperation(value = "佩戴/摘下徽章", notes = "佩戴/摘下徽章")
    @GetMapping(value = "/isAdorn/badge")
    public void isAdornBadge(@RequestParam(value = "badgeSerial") String badgeSerial,
                             @RequestParam(value = "adornStatus") Integer adornStatus,
                             @RequestParam(value = "badgeKey") String badgeKey,
                             @RequestParam(value = "wearType") Integer wearType,
                             @ApiIgnore @CurrentOperator UserModel userModel){
        //判断登录人是不是机构负责人
        Map<String, Integer> aresBadgeWearMaxCount = configs.getAresBadgeWearMaxCount();
        Integer count;
        Long deptId = userModel.getDeptId();
        String deptOwnerUserName = departmentRepository.queryDeptOwnerUserNameById(deptId);
        String userName = userModel.getUserName();
        if(StringUtils.isEmpty(deptOwnerUserName) || !deptOwnerUserName.equals(userName)){
            //说明不是机构负责人。就不能展示团队徽章
            count = aresBadgeWearMaxCount.get("251560012259");
        } else {
            //是机构负责人 还要看他是否有权限
            Pair<Integer, List<Integer>> wearMaxCount = roleService.getWearMaxCount(userModel.getUserId());
            if (Objects.isNull(wearMaxCount) || Objects.isNull(wearMaxCount.getKey())) {
                log.info("isAdornbadge：用户权限获取失败。 userID：{}", userModel.getUserId());
                throw new CjjClientException(10007002, "徽章佩戴/摘下操作失败，请稍后重试！");
            }
            count = wearMaxCount.getKey();
        }
        badgeFeignClient.isAdornBadge(badgeSerial, badgeKey, adornStatus, userModel.getUserName(), wearType, AresContstant.POST_LOAN, count);
    }

    /**
     * 获取徽章相关配置
     * @param configCode configCode
     * @return Integer
     */
    @ApiOperation(value = "获取徽章相关配置", notes = "获取徽章相关配置")
    @GetMapping(value = "/get/badge/config")
    public Integer getBadgeConfig(@RequestParam(value = "configCode") String configCode){
        if("aresBadgeShowMaxCount".equals(configCode)){
            return configs.getAresBadgeShowMaxCount();
        }
        return null;
    }

    /**
     * 获取部门负责人下的 用户
     * @param userModel userModel
     * @return List<String>
     */
    private List<String> getUserNamesByDeptOwner(UserModel userModel) {
        //先获取机构下所有的员工
        return userService.getDeptAllUserNames(userModel.getDeptId());
    }

}
