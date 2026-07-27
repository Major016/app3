package cn.caijiajia.collectionchannel.application.service.bpoFile;

import cn.caijiajia.collectionchannel.dto.req.file.BpoFileCheckReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileUploadReq;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileCheckResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileListResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileUploadResp;

/**
 * Bpo数据文件
 *
 * @author shijianpeng
 */
public interface BpoFile {
    
    /**
     * 文件校验接口
     *
     * @param req req
     * @return BpoFileCheckResp resp
     */
    BpoFileCheckResp checkBpoFile(BpoFileCheckReq req);

    /**
     * 文件上传及跑批确认接口
     *
     * @param req req
     * @return BpoFileUploadResp resp
     */
    BpoFileUploadResp uploadBpoFile(BpoFileUploadReq req);

    /**
     * 文件列表查询接口
     *
     * @param req req
     * @return BpoFileListResp resp
     */
    BpoFileListResp getBpoFileList(BpoFileListReq req);

}
