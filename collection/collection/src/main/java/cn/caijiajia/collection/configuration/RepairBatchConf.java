package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description RepairBatchConf
 * @date 2021/3/10 上午11:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepairBatchConf {
    public static final String TOKEN="Bearer %s";

    public static final String BATCH_DETAIL_DOWNLOAD_FILENAME="%s_%s.csv";

    public static final String WRITE_LINE="%s,%s,%s,%s,%s,%s,%s";

    private String egressCode="egress_test_114credit_com";

    private String tokenId="e7dde6a153fe95bd";

    private long fileMaxSize=3*1024*1024;//3M

    private int uploadMinRecord=50;

    private int uploadMaxRecord=1000;

    private int repairBatchBackDay=3;

    private int repairDetailUnbindHour=1;

    private int repairPendingNum=100;

    public static String getToken(String key){
        return String.format(TOKEN,key);
    }
}
