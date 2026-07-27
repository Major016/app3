package cn.caijiajia.collection.amque.mapper;

import cn.caijiajia.collection.amque.domain.AmqueCustRemark;
import cn.caijiajia.collection.datahub.domain.CollectionCustRemark;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

import java.util.List;

public interface AmqueCustRemarkMapper extends BaseMapper<AmqueCustRemark> {

    void batchInsert(List<CollectionCustRemark> list);
}