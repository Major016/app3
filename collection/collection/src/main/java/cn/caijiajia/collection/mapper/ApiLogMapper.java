package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.ApiLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApiLogMapper extends BaseMapper<ApiLog> {
}