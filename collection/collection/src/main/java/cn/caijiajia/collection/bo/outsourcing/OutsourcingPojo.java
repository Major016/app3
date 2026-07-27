package cn.caijiajia.collection.bo.outsourcing;


import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;

import java.util.List;

/**
 *
 * @author changyong
 * @date 2019/5/8 | 10:06 AM
 *
 * @Description
 */
public abstract class OutsourcingPojo {

    // 映射数据
    abstract public List<OutsourcingCollectionRecords> getOutsourcingCol();

    // 获取外包id SourceIdEnum
    abstract public String getSourceId();

}
