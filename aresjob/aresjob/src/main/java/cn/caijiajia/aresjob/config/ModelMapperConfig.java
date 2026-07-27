package cn.caijiajia.aresjob.config;

import cn.caijiajia.aresjob.ares.domain.PlcUserScheduling;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper strictModelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setFullTypeMatchingRequired(true);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        modelMapper.addMappings(new PropertyMap<UserSchedulingExcelModel, PlcUserScheduling>() {
            @Override
            protected void configure() {
                skip(destination.getSchedulingDate());//忽略属性转换
            }
        });
        return modelMapper;
    }


}
