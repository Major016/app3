package cn.caijiajia.collection.constant;

import cn.caijiajia.collection.service.outsource.AbstractOutSourceContentBuilder;
import cn.caijiajia.collection.service.outsource.DhbContentBuilder;
import cn.caijiajia.collection.service.outsource.ZytContentBuilder;
import cn.caijiajia.collection.service.pipeline.outsource.AbstractOutSourceUploadProcess;
import cn.caijiajia.collection.service.pipeline.outsource.DhbUploadProcess;
import cn.caijiajia.collection.service.pipeline.outsource.ZytUploadProcess;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;

import java.util.List;

@AllArgsConstructor
@Getter
public enum OutSourceChannelEnum {
    ZI_YI_TONG("资易通", 4L, ZytContentBuilder.class, ZytUploadProcess.class),
    DAI_HOU_BANG("贷后邦", 6L, DhbContentBuilder.class, DhbUploadProcess.class);

    private String chineseName;

    private Long unitId;

    private Class<? extends AbstractOutSourceContentBuilder> contentBuilderClazz;

    private Class<? extends AbstractOutSourceUploadProcess> uploadProcessClazz;

    public static List<Long> getUnitIdList() {
        List<Long> unitIdList = Lists.newArrayList();
        for (OutSourceChannelEnum channelEnum : OutSourceChannelEnum.values()) {
            unitIdList.add(channelEnum.unitId);
        }
        return unitIdList;

    }

    public static OutSourceChannelEnum getChannelEnumByUnitId(Long unitId) {
        Preconditions.checkNotNull(unitId);
        for (OutSourceChannelEnum channelEnum : OutSourceChannelEnum.values()) {
            if(channelEnum.unitId.equals(unitId)){
                return channelEnum;
            }
        }
        return null;

    }


    public static OutSourceChannelEnum getChannelEnumByChineseName(String chineseName) {
        Preconditions.checkArgument(StringUtils.isNotBlank(chineseName));
        for (OutSourceChannelEnum channelEnum : OutSourceChannelEnum.values()) {
            if (channelEnum.chineseName.equals(chineseName)) {
                return channelEnum;
            }
        }

        return null;
    }

    public AbstractOutSourceContentBuilder getOutSourceContentBuilder(ApplicationContext applicationContext) {
        return applicationContext.getBean(contentBuilderClazz);

    }

    public AbstractOutSourceUploadProcess getOutSourceUploadProcess(ApplicationContext applicationContext) {
        return applicationContext.getBean(uploadProcessClazz);

    }


    public String genCaseCode(String customerNo, Long outSourceBatchId) {
        Preconditions.checkArgument(StringUtils.isNotBlank(customerNo));
        return this.toString() + "_" +
                outSourceBatchId + "_" +
                customerNo + "_" +
                System.currentTimeMillis();
    }
}
