package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.common.enums.EnumMessage;
import cn.fintecher.fplms.common.model.DataDict;
import cn.fintecher.fplms.common.utils.Constants;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ClassUtils;
import org.springframework.util.SystemPropertyUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 *  @author
 * Created by ChenChang on 2017/10/11.
 */
@RestController
@RequestMapping("/api/dataDictController")
@Api(value = "数据字典相关")
public class DataDictController {

    private static final String BASE_PACKAGE = "cn.fintecher.fplms.common.enums";

    private static final String DEFAULT_RESOURCE_PATTERN = "**/*.class";

    private static final Logger LOGGER = LoggerFactory.getLogger(DataDictController.class);
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    @Autowired
    private MessageSource messageSource;

    private static Class loadClass(MetadataReaderFactory metadataReaderFactory, Resource resource) throws IOException, ClassNotFoundException {
        if (resource.isReadable()) {
            MetadataReader metadataReader = metadataReaderFactory.getMetadataReader(resource);
            return Class.forName(metadataReader.getClassMetadata().getClassName());
        }
        return null;
    }

    @ApiOperation(value = "获取数据字典", notes = "获取数据字典")
    @GetMapping("/getAll")
    public ResponseEntity<Map<String, Collection<DataDict>>> getAll(WebRequest request) throws ClassNotFoundException {
        LOGGER.debug("获取数据字典项目 local为：{}", request.getLocale());
        Multimap<String, DataDict> dictMultimap = ArrayListMultimap.create();

        Set<Class> list = findDictAnnotationClass();
        list = list.stream().filter(Class::isEnum).collect(Collectors.toSet());

        for (Class<?> l : list) {

            Class c = Class.forName(l.getName());
            if (Objects.isNull(c.getEnumConstants())) {
                continue;
            }

            for (Object obj : c.getEnumConstants()) {
                String message = null;
                try {
                    message = messageSource.getMessage(((EnumMessage) obj).getMessageKey((Enum<?>) obj), null, Locale.CHINA);
                } catch (NoSuchMessageException e) {
//                    log.error(e.getMessage(), e);
                }
                if (Objects.nonNull(message)) {
                    DataDict dataDict = new DataDict(((Enum<?>) obj).name(), message);
                    dictMultimap.put(c.getSimpleName(), dataDict);
                }
            }

        }
        jacksonObjectRedisTemplate.opsForValue().set(Constants.DATA_DICT_REIDS, dictMultimap.hashCode());
        return ResponseEntity.ok().body(dictMultimap.asMap());
    }

    @ApiOperation(value = "获取数据字典的hashCode", notes = "获取数据字典的hashCode")
    @GetMapping("/getDataDictHashCode")
    public ResponseEntity<Integer> getDataDictHashCode() {
        if (!jacksonObjectRedisTemplate.hasKey(Constants.DATA_DICT_REIDS)) {
            return null;
        }
        int hashCode = (int) jacksonObjectRedisTemplate.opsForValue().get(Constants.DATA_DICT_REIDS);
        return ResponseEntity.ok().body(hashCode);
    }

    private Set<Class> findDictAnnotationClass() {
        ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();
        MetadataReaderFactory metadataReaderFactory = new CachingMetadataReaderFactory(resourcePatternResolver);
        Set<Class> clazzSet = new HashSet<>();
        String packageSearchPath = ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX +
                ClassUtils.convertClassNameToResourcePath(SystemPropertyUtils.resolvePlaceholders(BASE_PACKAGE)) + "/" + DEFAULT_RESOURCE_PATTERN;
        try {
            Resource[] resources = resourcePatternResolver.getResources(packageSearchPath);
            for (Resource resource : resources) {
                //检查resource，这里的resource都是class
                Class clazz = loadClass(metadataReaderFactory, resource);
                if (clazz != null) {
                    clazzSet.add(clazz);
                }
            }
        } catch (Exception ex) {
            LOGGER.error("加载数据字典类出现错误", ex);
        }
        return clazzSet;
    }

}
