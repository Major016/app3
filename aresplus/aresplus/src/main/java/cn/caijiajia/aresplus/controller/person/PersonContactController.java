package cn.caijiajia.aresplus.controller.person;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.person.PersonContactService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.person.GetPersonalContactsReq;
import cn.caijiajia.aresplus.dto.req.person.PersonalContactRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.person.AddPersonUploadResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.collectionbase.resp.MultiCallPersonalResp;
import cn.caijiajia.collectionbase.resp.PersonalContactsResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;


@RestController
@RequestMapping("/case/personContact")
public class PersonContactController {

    @Autowired
    private PersonContactService personContactService;


    /**
     * 客户联系人信息查询
     *
     * @param caseNumber caseNumber
     * @param needSort needSort
     * @param userModel userModel
     * @return List<PersonalContactsResponse>
     */
    @ApiOperation(value = "客户联系人信息查询", notes = "客户联系人信息查询")
    @GetMapping(value = "/personalContacts")
    public List<PersonalContactsResponse> getPersonalContacts(@RequestParam("caseNumber") String caseNumber,
                                                                           @RequestParam(value = "needSort",required = false,defaultValue = "true") Boolean needSort,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        return personContactService.getPersonalContacts(caseNumber, needSort, userModel);
    }

    /**
     * 新客户联系人信息查询(策略版)
     * @param req req
     * @return List<PersonalContactsResponse>
     */
    @ApiOperation(value = "新客户联系人信息查询(策略版)", notes = "新客户联系人信息查询(策略版)")
    @PostMapping(value = "/personalContactsByNumberStrategy")
    public List<PersonalContactsResponse> getPersonalContactsByNumberStrategy(@RequestBody GetPersonalContactsReq req) {
        return personContactService.getPersonalContactsByNumberStrategy(req);
    }

    /**
     * 根据caseNumber获取客户联系人信息
     *
     * @param caseNumbers caseNumbers
     * @param roleIds roleIds
     * @param strategy strategy
     * @return List<MultiCallPersonalResp>
     */
    @ApiOperation(value = "根据caseNumber获取客户联系人信息", notes = "根据caseNumber获取客户联系人信息")
    @GetMapping(value = "/getPersonalList")
    public List<MultiCallPersonalResp> getPersonalList(@RequestParam("caseNumbers") List<String> caseNumbers,
                                                       @RequestParam("roleIds") Set<Long> roleIds,
                                                        @RequestParam("strategy") boolean strategy) {
        return personContactService.getMultiCallPersonalList(caseNumbers, roleIds, strategy);
    }

    /**
     * 上传文件
     *
     * @param file file
     * @param category category
     * @param userModel userModel
     * @return AddPersonUploadResp
     * @throws IOException IOException
     */
    @ApiOperation("上传文件")
    @PostMapping("/uploadFile")
    public AddPersonUploadResp uploadFile(@RequestPart("file") MultipartFile file,
                                                        @RequestParam("category") String category,
                                                        @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        return personContactService.uploadFile(file, category, userModel);
    }

    /**
     * 新增联系人
     *
     * @param req req
     * @param userModel userModel
     * @return Map<String, Object>
     */
    @ApiOperation("新增联系人")
    @PostMapping("/addPersonalContact")
    public Map<String, Object> addPersonalContact(@RequestBody PersonalContactRequest req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return personContactService.addPersonalContact(req, userModel);
    }
}
