package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.SendELayerLetterReq;
import cn.caijiajia.collection.common.resp.ELawyerLetterResp;
import cn.caijiajia.collection.service.ELawyerLetterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * @author xiongzixuan.
 * @date 2021/3/10.
 */
@RestController
public class ELawyerLetterController {

    @Autowired
    private ELawyerLetterService eLawyerLetterService;

    /**
     * 发送电子律师函
     * @param sendELayerLetterReq
     * @return
     */
    @PostMapping("/electronic/lawyerLetter")
    public String sendELawyerLetter(@Validated@RequestBody SendELayerLetterReq sendELayerLetterReq){
        return eLawyerLetterService.sendELawyerLetter(sendELayerLetterReq);
    }



    /**
     * 查询用户已发送的电子律师函
     * @return
     */
    @GetMapping("/electronic/lawyerLetter/list")
    public ELawyerLetterResp listELawyerLetter(@RequestParam("uid") String uid,
                                               @RequestParam("pageNum") Integer pageNum,
                                               @RequestParam("pageSize") Integer pageSize){
        return eLawyerLetterService.listELawyerLetter(uid,pageNum,pageSize);
    }


    /**
     * 下载电子律师函
     * @param lawyerLetterSerial
     * @param response
     */
    @GetMapping("/electronic/lawyerLetter/download")
    public void downLoadELawyerLetter(@RequestParam("serial")String lawyerLetterSerial, HttpServletResponse response){
        eLawyerLetterService.downLoadELawyerLetter(lawyerLetterSerial,response);
    }

    @GetMapping("/electronic/lawyerLetter/inner/download")
    public void innerDownLoadELawyerLetter(@RequestParam("serial")String serial, HttpServletResponse response){
        eLawyerLetterService.innerDownLoadELawyerLetter(serial,response);

    }




}
