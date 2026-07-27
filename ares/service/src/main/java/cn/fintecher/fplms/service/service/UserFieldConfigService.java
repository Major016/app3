package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.UserFieldConfig;
import cn.fintecher.fplms.service.repository.UserFieldConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserFieldConfigService {

    @Autowired
    private UserFieldConfigRepository userFieldConfigRepository;

    public List<UserFieldConfig> getFieldConfigs(String page) {
        List<UserFieldConfig> userFieldConfigs = userFieldConfigRepository.findByPage(page);
        List<UserFieldConfig> configs = userFieldConfigs.stream()
                .sorted(Comparator.comparing(UserFieldConfig::getSort))
                .collect(Collectors.toList());
        return configs;
    }
}
