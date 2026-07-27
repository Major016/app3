package cn.caijiajia.collection.service.pipeline.outsource;

import cn.caijiajia.collection.common.req.daihoubang.DhbCase;
import cn.caijiajia.collection.common.req.daihoubang.ImportCaseReq;
import cn.caijiajia.collection.common.resp.daihoubang.CreateTaskResp;
import cn.caijiajia.collection.common.resp.daihoubang.DhbBaseResp;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.delegator.DhbDelegator;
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
public class DhbUploadProcess extends AbstractOutSourceUploadProcess {

    @Autowired
    private DhbDelegator dhbDelegator;

    @Override
    protected String uploadDataToOutSource(OutSourceBatch sourceBatch, List<OutSourceCustomer> outSourceCustomerList) {
        ImportCaseReq importCaseReq = buildImportCaseReq(outSourceCustomerList);
        DhbBaseResp dhbBaseResp = dhbDelegator.importCase(importCaseReq);
        if (!dhbBaseResp.isSuccess()) {
            String message = String.format(OUT_SOURCE_UPLOAD_ERROR_MESSAGE, OutSourceChannelEnum.DAI_HOU_BANG.toString(),
                    dhbBaseResp.getDescription(), JSONObject.toJSONString(sourceBatch));
            log.error(JSONObject.toJSONString(dhbBaseResp));
            //一个批次上传失败，不抛出异常，可以进行下一个批次
            return null;
        }
        return importCaseReq.getTaskId();
    }

    private ImportCaseReq buildImportCaseReq(List<OutSourceCustomer> outSourceCustomerList) {
        List<DhbCase> dhbCaseList = Lists.transform(outSourceCustomerList, new Function<OutSourceCustomer, DhbCase>() {
            @Override
            public DhbCase apply(OutSourceCustomer input) {
                return JSONObject.parseObject(input.getContent(), DhbCase.class);
            }
        });

        CreateTaskResp task = dhbDelegator.createTask();
        Preconditions.checkArgument(task.isSuccess());

        return ImportCaseReq.builder()
                .taskId(task.getTaskId())
                .dhbCases(dhbCaseList)
                .build();

    }

}
