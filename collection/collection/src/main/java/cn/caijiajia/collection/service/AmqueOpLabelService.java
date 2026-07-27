package cn.caijiajia.collection.service;

import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionFAmqueOperationLableAll;
import cn.caijiajia.collection.domain.CollectionFAmqueOperationLableAllExample;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryDto;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryReq;
import cn.caijiajia.collection.dto.AmqueCuiJiHistoryResp;
import cn.caijiajia.collection.mapper.CollectionFAmqueOperationLableAllMapper;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.hutool.extra.emoji.EmojiUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.vdurmont.emoji.EmojiParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class AmqueOpLabelService {

    @Autowired
    private CollectionFAmqueOperationLableAllMapper collectionFAmqueOperationLableAllMapper;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;


    @Autowired
    private Configs configs;

    public CollectionFAmqueOperationLableAll queryByPhn(String cttPhnNo) {
        log.info("cttPhnNo={}", cttPhnNo);
        if (StringUtils.isNotBlank(cttPhnNo)) {
            CollectionFAmqueOperationLableAllExample example = new CollectionFAmqueOperationLableAllExample();
            example.createCriteria().andCttPhnNoEqualTo(cttPhnNo.trim());
            List<CollectionFAmqueOperationLableAll> collectionFAmqueOperationLableAlls = collectionFAmqueOperationLableAllMapper.selectByExample(example);
            if (CollectionUtil.isNotEmpty(collectionFAmqueOperationLableAlls)) {
                CollectionFAmqueOperationLableAll collectionFAmqueOperationLableAll = collectionFAmqueOperationLableAlls.get(0);
                collectionFAmqueOperationLableAll.setHisLbl(transLable(collectionFAmqueOperationLableAll.getHisLbl()));
                collectionFAmqueOperationLableAll.setRecLbl(transLable(collectionFAmqueOperationLableAll.getRecLbl()));
                log.info("collectionFAmqueOperationLableAll={}", collectionFAmqueOperationLableAll);
                return collectionFAmqueOperationLableAll;
            }
        }
        return null;
    }

    public void batchInsert(List<cn.caijiajia.collection.datahub.domain.CollectionFAmqueOperationLableAll> lists) {
        if (CollectionUtil.isEmpty(lists)) {
            log.info("empty data");
            return;
        }
        List<CollectionFAmqueOperationLableAll> tempList = new ArrayList<>();
        for (cn.caijiajia.collection.datahub.domain.CollectionFAmqueOperationLableAll temp : lists) {
            CollectionFAmqueOperationLableAll collectionFAmqueOperationLableAll = new CollectionFAmqueOperationLableAll();
            BeanUtils.copyProperties(temp, collectionFAmqueOperationLableAll);
            tempList.add(collectionFAmqueOperationLableAll);
        }
        collectionFAmqueOperationLableAllMapper.batchInsert(tempList);
    }

    public void deleteAll() {
        collectionFAmqueOperationLableAllMapper.deleteAll();
    }

    private String transLable(String lable) {
        if (StringUtils.isNotBlank(lable)) {
            if (configs.getEffectiveContactStr().contains(lable + ",")) {
                return "有效联络_" + lable;
            } else if (configs.getInvalidContactStr().contains(lable + ",")) {
                return "非有效联络_" + lable;
            } else {
                return lable;
            }
        }
        return "NULL";
    }

    public JSONObject queryHistory(AmqueCuiJiHistoryReq req) {
        JSONObject result = new JSONObject();
        result.put("pages",req.getPages() != null ? req.getPages() : 10);
        result.put("pageNo",req.getPageNo() != null ? req.getPageNo() :1);
        Date startDate = req.getStartDate();
        Date endDate = req.getEndDate();
        //分页
        PageHelper.startPage(req.getPageNo() != null ? req.getPageNo() :1, req.getPages() != null ? req.getPages() : 10);
        Map<String,Object> params = new HashMap<>();
        params.put("uid",req.getUid());
        params.put("startDate",startDate);
        params.put("endDate",endDate);
        params.put("type",req.getType());
        params.put("contactPersonName",req.getContactPersonName());
        params.put("handle",req.getHandle());
        params.put("operationResultDesc",req.getOperationResultDesc());
        params.put("nickName",req.getNickName());
        List<AmqueCuiJiHistoryDto> resultList= tCustomerInfoExtMapper.queryAmqueHistory(params);
        resultList.stream().forEach(a -> a.setContactPhoneNum(StringUtils.isNotBlank(a.getContactPhoneNum()) ? a.getContactPhoneNum().replaceAll("(\\d{3})\\d*(\\d{4})", "$1****$2") : a.getContactPhoneNum()));
        resultList.stream().forEach(a -> a.setContactPersonName(StringUtils.isNotBlank(a.getContactPersonName()) && EmojiUtil.containsEmoji(a.getContactPersonName()) ? EmojiParser.replaceAllEmojis(a.getContactPersonName(),StringUtils.EMPTY) :a.getContactPersonName() ));
        PageInfo<AmqueCuiJiHistoryDto> pageInfo = new PageInfo<>(resultList);
        result.put("totalPageSizes",resultList != null ? pageInfo.getTotal() : 0);
        result.put("data",resultList);
        return result;

    }
}
