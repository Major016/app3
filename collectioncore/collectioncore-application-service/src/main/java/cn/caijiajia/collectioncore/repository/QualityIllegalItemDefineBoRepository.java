package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemDefineQueryResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyDto;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityIllegalItemDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * @author wdy
 * @date 2022-02-14
 */
@Slf4j
@Repository
public class QualityIllegalItemDefineBoRepository {

    @Autowired
    private QualityIllegalItemDefineMapper itemDefineMapper;
    @Autowired
    private QualityIllegalClassifyBoRepository qualityIllegalClassifyBoRepository;



    public PageBean<QualityIllegalItemDefineQueryResp> querySceneCodeList(QualityIllegalItemDefineQueryReq req,Integer pageNo,Integer pageSize) {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
        PageHelper.startPage(pageNo, pageSize);
        Condition<QualityIllegalItemDefine> condition = new Condition<>(QualityIllegalItemDefine.class);
        condition.and().andEqual(QualityIllegalItemDefine::getTenant,req.getSceneCode())
                       .andEqual(QualityIllegalItemDefine::getDelFlag,0)
                       .andEqual(QualityIllegalItemDefine::getEnabledStatus,1);
        if(StringUtils.isNotEmpty(req.getIllegalItemCode())){
            condition.and().andLike(QualityIllegalItemDefine::getIllegalItemCode,"%"+req.getIllegalItemCode()+"%");
        }
        if(StringUtils.isNotEmpty(req.getIllegalItemName())){
            condition.and().andLike(QualityIllegalItemDefine::getIllegalItemName,"%"+req.getIllegalItemName()+"%");
        }
        if(CollectionUtils.isNotEmpty(req.getClassifyCodes())){
            condition.and().andIn(QualityIllegalItemDefine::getClassifyCode,req.getClassifyCodes());
        }
        Page<QualityIllegalItemDefine> illegalItemDefinePage = (Page<QualityIllegalItemDefine>) itemDefineMapper.findAllByConditionHints(condition,
                new Hints<>().addSort("updated_at", Direction.DESC));
        //转换并返回
        PageBean<QualityIllegalItemDefineQueryResp> resultPage = new PageBean<>();
        List<QualityIllegalItemDefineQueryResp> list = new ArrayList<>();
        Map<String, String> classifyNamePath = getClassifyNamePath();
        illegalItemDefinePage.getResult().stream().forEach(s->{
            QualityIllegalItemDefineQueryResp queryResp = new QualityIllegalItemDefineQueryResp();
            BeanUtils.copyProperties(s,queryResp);
            //获取违规分类名称
            queryResp.setClassifyName(classifyNamePath.get(s.getClassifyCode()));
            list.add(queryResp);
        });
        resultPage.setList(list);
        resultPage.setTotal(illegalItemDefinePage.getTotal());
        return resultPage;
    }

    public Map<String,String> getClassifyNamePath(){
        // 获取违规分类名称
        Map<String, String> classifyMap = new HashMap<>();
        List<QualityIllegalClassifyDto> classifyDefineList = qualityIllegalClassifyBoRepository.getAllClassifyDtoTree();
        classifyDefineList.stream().forEach(classifyDef -> {
            classifyMap.put(classifyDef.getClassifyCode(), classifyDef.getClassifyNamePath());
        });
        return classifyMap;
    }
}
