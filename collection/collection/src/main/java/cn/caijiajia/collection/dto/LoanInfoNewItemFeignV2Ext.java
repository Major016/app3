package cn.caijiajia.collection.dto;

import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2024/1/22
 */
public class LoanInfoNewItemFeignV2Ext extends LoanInfoNewItemFeignV2 {

    /**
     * 二级渠道名称
     */
    private String channelLv2Name;

    public String getChannelLv2Name() {
        return channelLv2Name;
    }

    public void setChannelLv2Name(String channelLv2Name) {
        this.channelLv2Name = channelLv2Name;
    }
}
