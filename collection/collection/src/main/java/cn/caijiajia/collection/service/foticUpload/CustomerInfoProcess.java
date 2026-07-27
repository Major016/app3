package cn.caijiajia.collection.service.foticUpload;

import cn.caijiajia.collection.bo.ContentBuilder;
import cn.caijiajia.collection.bo.FoticUploadParam;
import cn.caijiajia.collection.constant.FoticUploadDataEnum;
import cn.caijiajia.collection.domain.FoticUploadOrder;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;

@Component
public class CustomerInfoProcess extends AbstractPipelineProcess {

    @Autowired
    private OrderInfoProcess orderInfoProcess;
    @Autowired
    private FoticUploadService foticUploadService;
    @Autowired
    private PersonService personService;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        FoticUploadParam param = (FoticUploadParam) processParameter.getRequestParam();
        List<FoticUploadOrder> orderList = foticUploadService.getUploadOrderList(param.getBatchNo());

        List<String> uidList = Lists.newArrayList();
        uidList.addAll(Lists.transform(orderList, new Function<FoticUploadOrder, String>() {
            @Override
            public String apply(FoticUploadOrder foticUploadOrder) {
                return foticUploadOrder.getUid();
            }
        }));

        Collections.sort(uidList);

        List<String> contentList = Lists.newArrayList();
        for (int i = 0; i < uidList.size(); i++) {
            if (i > 0 && uidList.get(i).equals(uidList.get(i - 1))) {
                continue;
            }

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(
                    UserApplyInfoReq.builder().uid(uidList.get(i)).build()
            );
            String content = null;
            if (!CollectionUtils.isEmpty(userApplyInfoResps)) {
                content = genCustomerContent(userApplyInfoResps.get(0), param.getEndDate());
                contentList.add(content);
            }
            try {
                Thread.sleep(50);
            } catch (Exception e) {
            }
        }

        String fileName = FoticUploadDataEnum.CUSTOMER_INFO.getFileName() + "_"
                + DateUtils.convert2Str(new Date()) + "_" + String.format("%02d", param.getBatchNo());
        foticUploadService.upload(contentList, fileName);
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(orderInfoProcess).build();
    }

    private String genCustomerContent(UserApplyInfoResp customer, Date endDate) {
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.appendWithComma(customer.getUid())
                .appendWithComma(customer.getName())
                .appendWithComma("0")
                .appendWithComma(CommonUtils.desensitize(customer.getIdentificationNo()))
                .appendWithComma("")
                .append(DateUtils.convert2Str(endDate));
        return contentBuilder.toString();
    }

    @Override
    public String getName() {
        return FoticUploadDataEnum.CUSTOMER_INFO.toString();
    }
}
