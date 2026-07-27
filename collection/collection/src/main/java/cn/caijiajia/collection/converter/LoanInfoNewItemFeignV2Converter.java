package cn.caijiajia.collection.converter;

import cn.caijiajia.collection.dto.LoanInfoNewItemFeignV2Ext;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2024/1/22
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LoanInfoNewItemFeignV2Converter {
    /**
     * loanInfoNewItemFeignV2LoanInfoNewItemFeignV2Ext
     * @param loanInfoNewItemFeignV2
     * @return LoanInfoNewItemFeignV2Ext
     */
    LoanInfoNewItemFeignV2Ext loanInfoNewItemFeignV2LoanInfoNewItemFeignV2Ext(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2);
}
