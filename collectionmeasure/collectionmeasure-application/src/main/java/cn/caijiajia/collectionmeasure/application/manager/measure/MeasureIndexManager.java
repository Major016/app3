package cn.caijiajia.collectionmeasure.application.manager.measure;

import cn.caijiajia.collectionmeasure.application.converter.MeasureIndexInfoConverter;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.RecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureIndexInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfoExample;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MeasureIndexManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MeasureIndexManager {
    @Resource
    private MeasureIndexInfoMapper measureIndexInfoMapper;
    @Lazy
    @Resource
    private MeasureIndexInfoConverter measureIndexInfoConverter;

    /**
     * 获取指标列表树
     *
     * @param indexCodes indexCodes
     * @return Set<MeasureIndexTreeVo>
     */
    public Set<MeasureIndexTreeVo> querySingleIndexTreeByIndexCodes(List<String> indexCodes) {
        return this.toIndexTree(this.getMeasureIndexTreeList(indexCodes));
    }

    /**
     * 获取指定层级的指标
     *
     * @param indexTreeVoSet indexTreeVoSet
     * @param level          level
     * @return List<MeasureIndexTreeVo>
     */
    public List<MeasureIndexTreeVo> getIndexTreeVosByLevel(Set<MeasureIndexTreeVo> indexTreeVoSet, Integer level) {
        List<MeasureIndexTreeVo> curList = new ArrayList<>();
        this.findSameLevelChildren(curList, new ArrayList<>(indexTreeVoSet), level);
        return curList;
    }

    /**
     * 查询相同层级的指标
     *
     * @param curList   curList
     * @param childList childList
     * @param level     level
     */
    private void findSameLevelChildren(List<MeasureIndexTreeVo> curList, List<MeasureIndexTreeVo> childList, Integer level) {
        if (CollectionUtils.isEmpty(childList)) {
            return;
        }
        childList.forEach(item -> {
            if (level.equals(item.getLevel())) {
                boolean isContains = curList.stream().anyMatch(cur -> cur.getIndexCode().equals(item.getIndexCode()));
                if (!isContains) {
                    curList.add(item);
                }
            } else {
                findSameLevelChildren(curList, item.getSubChildren(), level);
            }
        });
    }

    /**
     * 构造指标层级树
     *
     * @param items 条目列表
     * @return 字典树
     */
    private Set<MeasureIndexTreeVo> toIndexTree(List<MeasureIndexTreeVo> items) {
        Set<MeasureIndexTreeVo> retSet = new HashSet<>(items);
        retSet.addAll(this.findChildren(new HashSet<>(), items));
        return retSet;
    }

    /**
     * 递归获取子指标
     *
     * @param curSet       curSet
     * @param indexTreeVos indexTreeVos
     * @return Set<MeasureIndexTreeVo>
     */
    private Set<MeasureIndexTreeVo> findChildren(Set<MeasureIndexTreeVo> curSet, List<MeasureIndexTreeVo> indexTreeVos) {
        log.info("打印当前tree集合：{}", JSON.toJSONString(curSet));
        log.info("打印当前待遍历集合：{}", JSON.toJSONString(indexTreeVos));
        Set<MeasureIndexTreeVo> retSet = new HashSet<>(curSet);
        for (MeasureIndexTreeVo self : indexTreeVos) {
            String indexCodes = self.getSubIndexCodes();
            if (StringUtils.isBlank(indexCodes)) {
                continue;
            }
            List<MeasureIndexTreeVo> childList = this.getMeasureIndexTreeList(StringConvertUtil.str2List(indexCodes, Constants.COMMA_EN));
            if (CollectionUtils.isEmpty(childList)) {
                continue;
            }
            self.setSubChildren(childList);
            retSet.addAll(this.findChildren(retSet, childList));
        }
        return retSet;
    }

    /**
     * 获取指标列表
     *
     * @param indexCodes indexCodes
     * @return List<MeasureIndexTreeVo>
     */
    private List<MeasureIndexTreeVo> getMeasureIndexTreeList(List<String> indexCodes) {
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeIn(indexCodes).andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        List<MeasureIndexInfo> indexInfos = measureIndexInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            return null;
        }
        return indexInfos.stream().map(measureIndexInfoConverter::toIndexTreeVo).collect(Collectors.toList());
    }
}
