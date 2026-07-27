package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityBindSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.common.vo.QualityUnionPageVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemBindSelfParam;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.repository.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 质检项定义服务类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-08 18:05
 **/
@Slf4j
@Service
public class QualityItemDefineService {

    @Autowired
    private QualityItemDefineBoRepository qualityItemDefineBoRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private QualitySelfParamDefineBoRepository defineBoRepository;
    @Autowired
    private QualityIllegalItemDefineBoRepository itemDefineBoRepository;
    @Autowired
    private QualityIllegalItemService qualityIllegalItemService;


    /**
     * 根据质检项代码查询绑定的违规项信息
     * @param qualityItemCode
     * @return
     */
    public List<QualityIllegalItemResp> getItemBindIllegalItemRespList(String qualityItemCode) {
        return qualityItemDefineBoRepository.getItemBindIllegalItemRespList(qualityItemCode);
    }

    public List<QualityBindSelfParamVo> queryItemBindSelfParamList(String qualityItemCode) {
        return qualityItemDefineBoRepository.getItemBindSelfParamList(qualityItemCode);
    }

    public List<QualityItemDefineResp> getQualityItemSampleList(QualityItemDefineQueryReq req){
        if (req.getEnabledStatus() == null) {
            req.setEnabledStatus(1);
        }
        return qualityItemDefineBoRepository.getQualityItemSampleList(req);
    }

    /**
     * 分页查询质检项定义信息
     * @param req
     * @return
     */
    public PageBean<QualityItemDefineResp> queryItemDefinePageBean(QualityItemDefineQueryReq req){
       return qualityItemDefineBoRepository.queryItemDefinePageBean(req);
    }

    /**
     * 获取页面初始化信息
     * @return
     */
    public QualityItemDefinePageInitResp getAddItemDefinePageInitInfo() {
        QualityItemDefinePageInitResp pageInitResp = new QualityItemDefinePageInitResp();
        Map<String, QualityUnionPageVo> qualityUnionPageConfig = configs.getQualityUnionPageConfig();
        if (qualityUnionPageConfig != null) {
            List<QualityUnionPageVo> unionSysPageList = new ArrayList<>();
            for (Map.Entry<String, QualityUnionPageVo> entry : qualityUnionPageConfig.entrySet()) {
                unionSysPageList.add(QualityUnionPageVo.builder()
                        .unionPageCode(entry.getKey())
                        .unionName(entry.getValue().getUnionName())
                        .unionIdentity(entry.getValue().getUnionIdentity())
                        .urlPrefix(entry.getValue().getUrlPrefix())
                        .build());
            }
            pageInitResp.setUnionSysPageList(unionSysPageList);
        }
        Map<String, QualityProcessKeyVo> qualityBpmProcessKeyConfig = configs.getQualityBpmProcessKeyConfig();
        if (qualityBpmProcessKeyConfig != null) {
            List<QualityProcessKeyVo> bpmProcessKeyList = new ArrayList<>();
            QualityProcessKeyVo processKeyVo;
            for (Map.Entry<String, QualityProcessKeyVo> item : qualityBpmProcessKeyConfig.entrySet()) {
                processKeyVo = item.getValue();
                processKeyVo.setProcessKey(item.getKey());
                bpmProcessKeyList.add(processKeyVo);
            }
            pageInitResp.setBpmProcessKeyList(bpmProcessKeyList);
        }
        return pageInitResp;
    }

    public void addQualityItemDefine(QualityItemDefineSaveReq req) {
        /**
         * 1.校验质检项代码和质检项名称是否存在
         * 2.保存
         */
        if (qualityItemDefineBoRepository.queryQualityItemCode(req.getQualityItemCode())!=null) {
            // 重复code
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_CODENAME_DUPLICATE_ERROR_CODE, "该质检项代码重复！");
        }
        if (qualityItemDefineBoRepository.queryQualityItemName(req.getQualityItemName())!=null) {
            // 重复话术
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_CODENAME_DUPLICATE_ERROR_CODE, "该质检项名称重复！");
        }
        //查询该质检项code下面的自定义参数
        List<QualityItemBindSelfParam> selfParamList = defineBoRepository.queryByQualityItemCode(req.getQualityItemCode());
        if(CollectionUtils.isNotEmpty(selfParamList)){
            //存在自定义参数，先删除，再进行添加
            List<Long> ids = selfParamList.stream().map(QualityItemBindSelfParam::getId).collect(Collectors.toList());
            defineBoRepository.deleteByIds(ids);
        }
        //添加质检项
        try {
            qualityItemDefineBoRepository.addQualityItemDefine(req);
            //添加质检项code对应的参数
            defineBoRepository.addQualityItemBindSelfParams(req);
        }catch (Exception e){
            log.error("质检项添加异常e:{}",e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR_MSG);
        }
    }

    public int deleteQualityItemDefine(Long id) {
        return qualityItemDefineBoRepository.deleteQualityItemDefine(id);
    }

    public PageBean<QualityIllegalItemDefineQueryResp> querySceneCodeList(QualityIllegalItemDefineQueryReq req) {
        List<String> classifyCodes = qualityIllegalItemService.getSelfAndChildClassifyCodes(Arrays.asList(req.getSceneCode()), req.getClassifyCodes());
        log.info("业务场景下的违规项classifyCodes:{}", JSON.toJSONString(classifyCodes));
        req.setClassifyCodes(classifyCodes);
        PageBean<QualityIllegalItemDefineQueryResp> resultPage = itemDefineBoRepository.querySceneCodeList(req, req.getPageNum(), req.getPageSize());
        return resultPage;
    }

    public QualityItemDefineInfoVo queryQualityItemDefineData(String qualityItemCode) {
        return qualityItemDefineBoRepository.queryQualityItemDefineData(qualityItemCode);
    }

    public PageBean<QualityParamDefineResp> queryParamList(QualitySelfParamDefineQueryReq req) {
       return qualityItemDefineBoRepository.queryParamList(req,req.getPageNum(),req.getPageSize());
    }

    public void updateQualityItemDefine(QualityItemDefineSaveReq req) {
        //1、先修改质检项信息 2、修改质检项绑定的违规项信息 3、修改自定义参数信息
        /**
         * 1.校验质检项代码和质检项名称是否存在
         * 2.保存
         */
        QualityItemDefineInfo qualityItemDefineInfo = qualityItemDefineBoRepository.queryQualityItemCode(req.getQualityItemCode());
        if (qualityItemDefineInfo == null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_CODENAME_DUPLICATE_ERROR_CODE, "该质检项不存在");
        }
        String qualityItemName = req.getQualityItemName();
        if (!qualityItemName.equals(qualityItemDefineInfo.getQualityItemName())){
            if (qualityItemDefineBoRepository.queryQualityItemName(qualityItemName) != null) {
                throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_EXIST_ERROR_CODE, "该质检项名称重复！");
            }
        }
        qualityItemDefineBoRepository.updateQualityItemDefine(req);
        //修改自定义参数信息
        List<QualityItemBindSelfParam> selfParamList = defineBoRepository.queryByQualityItemCode(req.getQualityItemCode());
        if(org.apache.commons.collections4.CollectionUtils.isNotEmpty(selfParamList)){
            //先删除再做新增
            defineBoRepository.deleteByIds(selfParamList.stream().map(QualityItemBindSelfParam::getId).collect(Collectors.toList()));
        }
        defineBoRepository.updateSelfParamDefine(req.getQualityItemCode(), req.getSelfParams());
    }
}
