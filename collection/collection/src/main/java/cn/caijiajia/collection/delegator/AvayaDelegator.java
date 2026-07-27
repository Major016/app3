package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.feign.discovery.ShuheServiceDiscovery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.ServiceInstanceChooser;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

@Component
public class AvayaDelegator {

    @Autowired
    private Configs configs;

    @Autowired
    private ShuheServiceDiscovery shuheServiceDiscovery;

    public File getRecordFile(String recordUrl, String sourceId) throws Exception {

        URL url = null;
        try {
            url = new URL(getUrlByApi(recordUrl, sourceId));
        } catch (MalformedURLException e) {
        }
        File folder = new File(CollectionConstants.TMP_AVAYA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }
        File dist=null;
        if(recordUrl.contains("/")) {
            String fileName = recordUrl.substring(recordUrl.lastIndexOf("/"));
             dist = new File(CollectionConstants.TMP_AVAYA_FOLDER + fileName);
            FileUtils.copyFile(url.openStream(), dist);
        }

        return dist;


    }

    public File getRecordFile(String recordUrl, String localPath, String fileName) throws Exception {

        URL url = null;
        try {
            url = new URL(getUrlByApi( recordUrl));
        } catch (MalformedURLException e) {
        }
        File folder = new File(localPath);
        if (!folder.exists()) {
            folder.mkdirs();

        }
        File dist=null;
        if(recordUrl.contains("/")) {
            fileName = recordUrl.substring(recordUrl.lastIndexOf("/"));
            dist = new File(localPath + "/" + fileName);
            FileUtils.copyFile(url.openStream(), dist);
        }
        return dist;
    }

    // 因为生产需要通过egressgateway调取，所以该ha方式去掉
//    @Deprecated
//    private String getUrl(String recordUrl) {
//        return configs.getAvayaDownConf().getAvayaRecordUrl() + recordUrl;
//    }
    private String getUrlByApi(String recordUrl) {
        return shuheServiceDiscovery.chooseUriByServiceId("egressgateway") + configs.getAvayaDownConf().getAvayaApi() + "/" + recordUrl;
    }

    // 因为生产需要通过egressgateway调取，所以该ha方式去掉
//    @Deprecated
//    private String getUrl(String recordUrl, String sourceId) {
//        return configs.getAvayaDownConf().getUrl(sourceId) + recordUrl;
//    }
    private String getUrlByApi(String recordUrl, String sourceId) {
        return shuheServiceDiscovery.chooseUriByServiceId("egressgateway") + configs.getAvayaDownConf().getApi(sourceId) + "/" + recordUrl;
    }

}
