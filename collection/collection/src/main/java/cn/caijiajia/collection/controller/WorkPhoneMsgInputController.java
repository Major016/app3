package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.feign.CollectioncoreClient;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author andone1024
 */
@Slf4j
@RestController
@RequestMapping(value = "/workphone")
public class WorkPhoneMsgInputController {

    @Autowired
    private CollectioncoreClient collectioncoreClient;

    @ApiOperation(value = "客户最后一次回复后经办发送短信的次数", notes = "客户最后一次回复后经办发送短信的次数", httpMethod = "GET")
    @GetMapping(value = "/msg/replyCount")
    public String replyCount(@RequestParam(value = "phone",required = false) String phone){
        String result= CollectionConstants.DEFAULT_ERROR;;
        if (StringUtils.isBlank(phone)) {
            return result;
        }
        try {
            result = collectioncoreClient.replyCount(phone);
        }catch (Exception e){
            log.error("/workphone/msg/replyCount error", e);
        }
        return result;
    }




}