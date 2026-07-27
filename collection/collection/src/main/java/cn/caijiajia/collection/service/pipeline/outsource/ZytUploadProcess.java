package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq;
import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq.BatchVoEntity;
import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq.CaseBaseInfoListEntity;
import cn.caijiajia.collection.common.resp.zixintong.ImportCaseResp;
import cn.caijiajia.collection.common.resp.zixintong.LoginResp;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.delegator.ZytDelegator;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Function;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.caijiajia.collection.common.constant.ErrorResponseConstants.OUT_SOURCE_UPLOAD_ERROR_MESSAGE;

@Component
@Slf4j
public class ZytUploadProcess extends AbstractOutSourceUploadProcess {

    @Autowired
    private ZytDelegator zytDelegator;

    @Override
    protected String uploadDataToOutSource(OutSourceBatch sourceBatch, List<OutSourceCustomer> outSourceCustomerList) {
        ImportCaseReq importCaseReq = buildImportCaseReq(outSourceCustomerList);
        ImportCaseResp caseResp = zytDelegator.importCase(importCaseReq);
        if (!caseResp.isSuccess()) {
            String message = String.format(OUT_SOURCE_UPLOAD_ERROR_MESSAGE, OutSourceChannelEnum.ZI_YI_TONG.toString(),
                    caseResp.getMsg(), JSONObject.toJSONString(sourceBatch));
            //批次上传异常，不抛出，继续下一个批次
            log.error(JSONObject.toJSONString(importCaseReq));
            return null;
        }
        return caseResp.getData().getBatchId();
    }

    private ImportCaseReq buildImportCaseReq(List<OutSourceCustomer> outSourceCustomerList) {
        List<CaseBaseInfoListEntity> baseInfoListEntities = Lists.transform(outSourceCustomerList, new Function<OutSourceCustomer, CaseBaseInfoListEntity>() {
            @Override
            public CaseBaseInfoListEntity apply(OutSourceCustomer input) {
                return JSONObject.parseObject(input.getContent(), CaseBaseInfoListEntity.class);
            }
        });

        LoginResp loginResp = zytDelegator.verifyLogin();
        Preconditions.checkArgument(loginResp.isSuccess());
        String token = loginResp.getData();

        return ImportCaseReq.builder()
                .batchVo(new BatchVoEntity())
                .caseBaseInfoList(baseInfoListEntities)
                .newBatch(true)
                .token(token)
                .build();
    }
}
