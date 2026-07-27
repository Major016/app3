package cn.fintecher.fplms.service.resource;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.OrgOut;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.repository.OrgOutRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.UserService;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 */
@Service("userResource")
public class UserResource {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private OrgOutRepository orgOutRepository;

    @Autowired
    private ModelMapper modelMapper;
    /**
     * 根据用户ID获取用户
     *
     * @param userId
     * @return
     */
    public UserModel getUserById(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在"));
        return userService.copyUserToModel(user);
    }

    /**
     * 根据用户ID List 获取用户
     *
     * @param userIds
     * @return
     */
    public List<UserModel> getUserById(@RequestParam List<Long> userIds) {
        List<User> userList = userRepository.findAllById(userIds);
        return userList.stream().map(userService::copyUserToModel).collect(Collectors.toList());
    }

    /**
     * 获取所有的用户
     *
     * @return
     */
     public List<UserModel> getAllUser() {
        List<User> userList = userRepository.findAll();
        return userList.stream().map(userService::copyUserToModel).collect(Collectors.toList());
    }

    /**
     * 获取当前规则码下经办信息
     * @param distributedMode
     * @return
     */
    public List<UserModel> getAllUserInfo(List<AllotRunningModel> distributedMode) {
        List<Long> userId = distributedMode.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        List<User> users = IterableUtils.toList(userRepository.findAll(new BooleanBuilder().and(QUser.user.id.in(userId))));
        return users.stream().map(userService::copyUserToModel).collect(Collectors.toList());
    }

    public List<OrgOutModel> getAllOrgOut(){
        List<OrgOut> all = orgOutRepository.findAll();
        Type listType = new TypeToken<List<OrgOutModel>>() {

        }.getType();
        return modelMapper.map(all,listType);
    }

}
