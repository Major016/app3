package cn.caijiajia.aresjob.controller;

import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;

import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobOutInfoDfMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * template app 自己的controller
 */
@RestController
public class ApiController { // you may need rename to business related name, say UserController


    @Autowired
    PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    AdsAppCollectPushTobOutInfoDfMapper adsAppCollectPushTobOutInfoDfMapper;


    @GetMapping("/testAres")
    public String testAres() {

        return plcBatchJobStatusMapper.selectByPrimaryKey(1l).getBatchNo();

    }

    @GetMapping("/testCollectionChannel")
    public String testCollectionChannel() {
        return adsAppCollectPushTobOutInfoDfMapper.selectByPrimaryKey(1L).getBatchNo();

    }
}
