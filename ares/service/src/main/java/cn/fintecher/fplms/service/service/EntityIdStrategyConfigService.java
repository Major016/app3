package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.common.model.strategy.StrategyDataKey;
import cn.fintecher.fplms.common.model.strategy.StrategyField;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.response.EntityStrategyDataModel;
import cn.fintecher.fplms.service.model.response.EntityStrategyFieldModel;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:42
 */
@Service("entityIdStrategyConfigService")
public class EntityIdStrategyConfigService {
    @Autowired
    private UserTagService userTagService;

    @Autowired
    ModelMapper modelMapper;

    /**
     * 获取支持的实体ID策略字段
     *
     * @return
     */
    public List<EntityStrategyFieldModel> getEntityFields(UserModel userModel) {
        List<EntityStrategyFieldModel> modelList = new ArrayList<>();
        Field[] fields = EntityStrategyConditionData.class.getDeclaredFields();
        for (Field field : fields) {
            modelListAdd(field, modelList,userModel);
        }
        modelList.sort(Comparator.comparingInt(EntityStrategyFieldModel::getOrder));
        return modelList;
    }

    /**
     * 转换实体里的属性为前端识别的规则数据
     *
     * @param field
     * @param modelList
     */
    public void modelListAdd(Field field, List<EntityStrategyFieldModel> modelList,UserModel userModel) {
        boolean annotationPresent = field.isAnnotationPresent(StrategyField.class);
        if (annotationPresent) {
            StrategyField annotation = field.getAnnotation(StrategyField.class);
            EntityStrategyFieldModel model = new EntityStrategyFieldModel();
            model.setField(field.getName());
            model.setName(annotation.name());
            model.setSymbol(annotation.symbol());
            model.setSource(annotation.dataSource());
            model.setKey(annotation.key());
            model.setOrder(annotation.order());
            switch (annotation.dataSource()) {
                case DATA: {
                    getDataList(model,userModel);
                    break;
                }
                default:
                    break;
            }
            modelList.add(model);
        }
    }

    /**
     * 获取实体ID数据列
     *
     * @param model
     */
    private void getDataList(EntityStrategyFieldModel model,UserModel userModel) {
        switch (model.getKey()) {
            case StrategyDataKey.BATCH_NUMBER: {
                List<EntityStrategyDataModel> dataList = new ArrayList<>();
                dataList.add(EntityStrategyDataModel.getInstance("测试1", "20180909"));
                dataList.add(EntityStrategyDataModel.getInstance("测试2", "20180910"));
                model.setDataList(dataList);
                break;
            }
            case StrategyDataKey.CT: {
                List<TagResponse> userTagsByType = userTagService.getEffectTags(TagLevel.CT,userModel);
                List<EntityStrategyDataModel> dataList = new ArrayList<>();
                userTagsByType.forEach(e -> {
                    dataList.add(EntityStrategyDataModel.getInstance(e.getCode() + "(" + e.getDescription() + ")", e.getCode()));
                });
                model.setDataList(dataList);
                break;
            }
            case StrategyDataKey.AT: {
                List<TagResponse> userTagsByType = userTagService.getEffectTags(TagLevel.AT,userModel);
                List<EntityStrategyDataModel> dataList = new ArrayList<>();
                userTagsByType.forEach(e -> {
                    dataList.add(EntityStrategyDataModel.getInstance(e.getCode() + "(" + e.getDescription() + ")", e.getCode()));
                });
                model.setDataList(dataList);
                break;
            }
            default:
                break;
        }
    }
}
