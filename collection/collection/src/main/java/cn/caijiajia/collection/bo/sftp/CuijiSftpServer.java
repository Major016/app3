package cn.caijiajia.collection.bo.sftp;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * created by cy
 * sftp信息
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CuijiSftpServer {

    private Map<String, SftpAccount> sftpAccount = Maps.newHashMap();

    Map<String, String> sftpFileParse = Maps.newHashMap();

    List<String> collectionType = Lists.newArrayList();

    /**
     * 录音来源
     */
    List<String> callRecordsType = Lists.newArrayList();

    private String charset = "GBK";

    /**
     * 录音补偿天数
     */
    private int complementDays = 10;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class SftpAccount {

        private String username;

        private String password;

        private String host;

        private Integer port;

        private String path1;

        private String path2;

        private boolean isOpen;

        // 是否处理后手段催记
        private boolean isHandleHouSCJ;

    }

}
