package cn.fintecher.fplms.service.service;


import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.entity.managentment.QResource;
import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.service.auth.UserAuthComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.ResourceCreateRequest;
import cn.fintecher.fplms.service.model.request.ResourceModelRequestBase;
import cn.fintecher.fplms.service.model.response.ResourceModelResponse;
import cn.fintecher.fplms.service.model.response.ResourceResponse;
import cn.fintecher.fplms.service.repository.ResourceRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName ResourceService
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/12/19 10:45
 **/
@Service
public class ResourceService {

    private static Logger LOGGER = LoggerFactory.getLogger(ResourceService.class);

    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private UserAuthComponent userAuthComponent;

    @Autowired
    private Configs configs;


    /**
     * @return java.util.List<cn.fintecher.fplms.service.management.model.response.ResourceModelResponse>
     * @Author fan.cheng
     * 功能描述: 查询全部资源
     * 方法名:<getResourceAll>
     * @Date 2019/12/20 11:27
     * @Param []
     **/
    public List<ResourceModelResponse> getResourceAll() {
        List<Resource> resourceList = resourceRepository.findAll();
        List<ResourceModelResponse> resourceResponses = resourceList.stream().map(e -> {
            ResourceModelResponse resourceResponse = new ResourceModelResponse();
            resourceResponse.setParentId(e.getParent());
            BeanUtils.copyProperties(e, resourceResponse);
            return resourceResponse;
        }).collect(Collectors.toList());
        return resourceResponses;
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.management.model.response.ResourceModelResponse>
     * @Author fan.cheng
     * 功能描述: 资源分页
     * 方法名:<getResourceAllPage>
     * @Date 2019/12/20 11:27
     * @Param [userModel, pageable, resourceModelRequest]
     **/
    public Page<ResourceModelResponse> getResourceAllPage(UserModel userModel, Pageable pageable, ResourceModelRequestBase resourceModelRequest) {
        BooleanBuilder booleanBuilder = resourceModelRequest.generateQueryBuilder();
        Sort sort = new Sort(Sort.Direction.ASC, "resoSort");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<Resource> resourcePage = resourceRepository.findAll(booleanBuilder, pageable);
        Page<ResourceModelResponse> page = resourcePage.map(e -> {
            ResourceModelResponse resourceResponse = new ResourceModelResponse();
            resourceResponse.setParentId(e.getParent());
            if (Objects.nonNull(resourceModelRequest.getId())) {
                if (resourceModelRequest.getId() == -1) {
                    resourceResponse.setParentName("贷后催收系统4.5");
                } else {
                    Resource resource = resourceRepository.getOne(e.getParent());
                    resourceResponse.setParentName(resource.getName());
                }
            }
            BeanUtils.copyProperties(e, resourceResponse);
            return resourceResponse;
        });
        return page;
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 创建修改资源
     * 方法名:<createResource>
     * @Date 2019/12/20 11:27
     * @Param [userModel, resourceModelRequest]
     **/
    public void createResource(UserModel userModel, ResourceCreateRequest resourceModelRequest) {
        Resource resource = new Resource();
        BeanUtils.copyProperties(resourceModelRequest, resource);
        resource.setParent(resourceModelRequest.getParentId());
        resource.setTimeCreated(new Date());
        resource.setOperatorId(userModel.getUserId());
        resource.setOperatorRealName(userModel.getRealName());
        resourceRepository.save(resource);
        Multimap<String, Set<ResourceResponse>> roleModelListMultimap = ArrayListMultimap.create();
        userModel.getRoleIds().forEach(e -> {
            String key = Constants.ROLE_RESOURCES_REDIS.concat(e.toString());
            Role role = roleRepository.getOne(e);
            role.getResources().add(resource);
            roleRepository.save(role);
            Set<Resource> resources = role.getResources();
            Type listType = new TypeToken<Set<ResourceResponse>>() {
            }.getType();
            Set<ResourceResponse> resourceModelsTemp = modelMapper.map(resources, listType);
            roleModelListMultimap.put(e.toString(), resourceModelsTemp);
            jacksonObjectRedisTemplate.opsForValue().set(key, resourceModelsTemp, 1, TimeUnit.MINUTES);
        });

        // 垂直权限开关
        Integer isVerticalAuthSwitch = configs.getIsVerticalAuthSwitch();
        if (null == isVerticalAuthSwitch || isVerticalAuthSwitch == 0) {
            return;
        }
        // 更新缓存
        cacheResourceToRedis();
    }

    /**
     * 写入需要鉴权的资源
     */
    public void cacheResourceToRedisBySwitch() {
        Integer isVerticalAuthSwitch = configs.getIsVerticalAuthSwitch();
        if (null != isVerticalAuthSwitch && isVerticalAuthSwitch == 1) {
            this.cacheResourceToRedis();
        }
    }

    /**
     * 优化HgetAll Redis
     */
    public void cacheResourceToRedis() {
        List<Resource> yesResourceList = this.getIsAuthenticationAllByResource("Y");
        List<ResourceAuthVo> resourceAuthVoList = new ArrayList<>();
        for (Resource res: yesResourceList) {
            ResourceAuthVo vo = new ResourceAuthVo();
            vo.setId(res.getId());
            vo.setName(res.getName());
            vo.setIsAuthentication(res.getIsAuthentication());
            vo.setRestMethod(res.getRestMethod());
            vo.setRestUrl(res.getRestUrl());
            resourceAuthVoList.add(vo);
        }
        userAuthComponent.setResourceAuthVo(resourceAuthVoList);
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 删除资源
     * 方法名:<deleteResourceById>
     * @Date 2019/12/20 11:26
     * @Param [userModel, id]
     **/
    public void deleteResourceById(UserModel userModel, Long id) {
        List<Resource> iterable = Lists.newArrayList(resourceRepository.findAll(QResource.resource.parent.eq(id)));
        List<Long> longList = iterable.stream().map(e -> e.getId()).collect(Collectors.toList());
        longList.add(id);
        List<Role> roleList = roleRepository.findAll();
        for (Role role : roleList) {
            Set<Resource> resourceList = role.getResources().stream().filter(e -> !longList.contains(e.getId())).collect(Collectors.toSet());
            role.setResources(resourceList);
        }
        roleRepository.saveAll(roleList);
        longList.forEach(e -> resourceRepository.deleteById(e));
        Multimap<String, Set<ResourceResponse>> roleModelListMultimap = ArrayListMultimap.create();
        userModel.getRoleIds().forEach(e -> {
            String key = Constants.ROLE_RESOURCES_REDIS.concat(e.toString());
            Role role = roleRepository.getOne(e);
            roleRepository.save(role);
            Set<Resource> resources = role.getResources();
            Type listType = new TypeToken<Set<ResourceResponse>>() {
            }.getType();
            Set<ResourceResponse> resourceModelsTemp = modelMapper.map(resources, listType);
            roleModelListMultimap.put(e.toString(), resourceModelsTemp);
            jacksonObjectRedisTemplate.opsForValue().set(key, resourceModelsTemp, 1, TimeUnit.MINUTES);
        });

        // 垂直权限开关
        Integer isVerticalAuthSwitch = configs.getIsVerticalAuthSwitch();
        if (null == isVerticalAuthSwitch || isVerticalAuthSwitch == 0) {
            return;
        }
        // 更新缓存
        cacheResourceToRedis();
    }



    /**
     * @Author 功能描述: 查询指定角色所拥有的全部资源
     * 方法名:<getAllByResource>
     * @Date
     * @Param
     **/
    public List<Resource> getAllByResource(String isAuthentication, List<Long> roleIds) {
        return resourceRepository.getAllByResource(isAuthentication, roleIds);
    }

    /**
     * 功能描述: 查询是否需要验证的全部资源
     * 方法名:<getIsAuthenticationAllByResource>
     *
     * @Param isAuthentication "Y" or "N"
     **/
    public List<Resource> getIsAuthenticationAllByResource(String isAuthentication) {
        return resourceRepository.getIsAuthenticationAllByResource(isAuthentication);
    }

    /**
     * 功能描述：项目启动加载所有不需要验证的URL
     * 过期时间 及 自动延期 如果有不需要验证的URL变化或新增，需要更新此redis
     * 方法名：refreshIsAuthenticationAllByResourceCache
     */
    @Async
    public void refreshIsAuthenticationAllByResourceCache() {
        cacheResourceToRedis();
    }

    /**
     * @param ids 指定的IDS
     * @Author 功能描述: 根据IDS查询是否需要验证的依赖
     * 方法名:<getDependenciesByResource>
     * @Param isAuthentication "Y" or "N"
     **/
    public List<Resource> getDependenciesByResource(String isAuthentication, List<Long> ids) {
        return resourceRepository.getDependenciesByResource(isAuthentication, ids);
    }


}
