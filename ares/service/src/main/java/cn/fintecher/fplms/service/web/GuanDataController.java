package cn.fintecher.fplms.service.web;



import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.response.PredictCallQueryDataResponse;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.service.UserIFrameService;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/16 10:39
 * @Description:
 */
@RestController
@RequestMapping("/api/guanData")
@Api(value = "观远地址登录")
public class GuanDataController {
    private static final Logger logger = LoggerFactory.getLogger(GuanDataController.class);
      @Autowired
      private  UserIFrameService userIFrameService ;
      @Autowired
      private Configs configs ;
      @Autowired
      private RuleCodeRepository ruleCodeRepository;

      @GetMapping("/getPageId")
      @ApiOperation(value = "获得页面pageId",notes = "获得页面pageId")
      public ResponseEntity<HashMap<Long, List<String>>> allotCaseByRuleCode(  @ApiIgnore @CurrentOperator UserModel userModel ){
          Set<Long> roleIds = userModel.getRoleIds();
          return  ResponseEntity.ok().body(userIFrameService.getGuan(roleIds));
      }

      @GetMapping("/geturl")
      @ApiOperation(value = "访问观远报表url",notes = "访问观远报表url")
      public ResponseEntity<String> allotCaseByRuleCodes(String pageId,@ApiIgnore @CurrentOperator UserModel userModel){
          return   ResponseEntity.ok().body(userIFrameService.getGuan(pageId,userModel,""));
      }

    @GetMapping("/getUrlList")
    @ApiOperation(value = "访问观远报表url",notes = "访问观远报表url")
    public ResponseEntity<List<String>> geturlList(@RequestParam("baseUrl") String baseUrl,@ApiIgnore @CurrentOperator UserModel userModel){
        Set<Long> roleIds = userModel.getRoleIds();
        Set<String> pageIds = userIFrameService.getGuanSet(roleIds);
        List<String> list = new ArrayList<>();
        pageIds.forEach(pageId -> {
            // 获取url
            String url = userIFrameService.getGuan(pageId, userModel, baseUrl);
            // 判断url
            if (StringUtils.isNotBlank(url)) {
                list.add(url);
            }
        });
        return ResponseEntity.ok().body(list);
    }

    @GetMapping("/getPredictCount")
    @ApiOperation(value = "观远报表获取预测外呼剩余名单量", notes = "观远报表获取预测外呼剩余名单量")
    public ResponseEntity<String> getPredictCount(@ApiIgnore @CurrentOperator UserModel userModel,String cityIdentity) {
        String aresPredictQueryUrl = configs.getAresPredictQueryUrl();
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.FORECAST)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        List<String> aresPredictRuleCode = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("queryCampaignList",aresPredictRuleCode);
        logger.info("入参：{}",jsonObject.toJSONString());
        if(ObjectUtil.isNotEmpty(cityIdentity)){
            jsonObject.put("cityIdentity",cityIdentity);
        }
        String result = HttpUtil.doPostJson(aresPredictQueryUrl, jsonObject.toJSONString());
        return ResponseEntity.ok().body(result);
    }
}

