package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.BaseTest;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CollectionCaseInfoServiceTest extends BaseTest {


    @InjectMocks
    private CollectionCaseInfoService collectionCaseInfoService;

    @Mock
    private CollectionCaseInfoMapper collectionCaseInfoMapper;


    private CaseDecisionContext context;

    @Before
    public void initMocks(){
       this.context=CaseDecisionContext.builder()
               .batchNo(DateUtils.convert2Str(new Date(), DateUtils.YMD) + "001")
               .successTotal(new AtomicLong(0))
               .batchSum(0)
               .build();
    }


    @Test
    public void initCollectionCaseInfo() {
    }

    @Test
    public void buildCollectionCaseInfo() {
    }


    @Test
    public void updateCaseInfoPartSuccessAndPartFail(){
        updateCaseInfoAllSuccess();
        updateCaseInfoAllFail();
    }

    @Test
    public void updateCaseInfoAllSuccess() {
        CollectionCaseInfo caseInfo = new CollectionCaseInfo();
        caseInfo.setId(1L);
        caseInfo.setStatus("CASE_INIT");
        caseInfo.setDecisionTryNum(0);
        when(collectionCaseInfoMapper.selectOne(any())).thenReturn(caseInfo);
        when(collectionCaseInfoMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        for (int i = 0; i < 100; i++) {
            new Thread(() -> {
                CaseInfoBo caseInfoBo = CaseInfoBo.builder().caseId("20211231001_144550736").uid(UUID.randomUUID().toString()).build();
                BizflowResp<Object> resp = BizflowResp.builder().result(BizFlowStatus.SUCCESS).facts(Maps.newHashMap()).build();
                collectionCaseInfoService.updateCaseInfo(context,caseInfoBo,resp);
                System.out.println("uid = " + caseInfoBo.getUid() + ",successTotal= " + context.getSuccessTotal());
            }
            ).start();
        }
    }


    @Test
    public void updateCaseInfoAllFail() {
        CollectionCaseInfo caseInfo = new CollectionCaseInfo();
        caseInfo.setId(1L);
        caseInfo.setStatus("CASE_INIT");
        caseInfo.setDecisionTryNum(0);
        when(collectionCaseInfoMapper.selectOne(any())).thenReturn(caseInfo);
        when(collectionCaseInfoMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        for (int i = 0; i < 100; i++) {
            new Thread(() -> {
                CaseInfoBo caseInfoBo = CaseInfoBo.builder().caseId("20211231001_14455073611").uid(UUID.randomUUID().toString()).build();
                BizflowResp<Object> resp = BizflowResp.builder().result(BizFlowStatus.ERROR).facts(Maps.newHashMap()).build();
                collectionCaseInfoService.updateCaseInfo(context,caseInfoBo,resp);
                System.out.println("uid = " + caseInfoBo.getUid() + ",successTotal= " + context.getSuccessTotal());
            }
            ).start();
        }
    }
}