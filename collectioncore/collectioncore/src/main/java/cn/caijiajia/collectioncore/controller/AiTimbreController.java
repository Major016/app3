package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.aibotengine.common.bo.TimbreConfig;
import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotManageCreateReq;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTimbreInfoCreateReq;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTimbreTrialListeningReq;
import cn.caijiajia.collectioncore.common.resp.AiTimbreTaskPageQueryResp;
import cn.caijiajia.collectioncore.common.resp.AiTimbreTrainAudioUploadResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTimbreConfigsResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import cn.caijiajia.collectioncore.common.vo.TimbreSimpleVo;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreAudioInfo;
import cn.caijiajia.collectioncore.service.aicall.AiTimbreService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;


/**
 * 音色管理接口
 * @author wangtianqi
 * @createTime 2025年01月05日 09:06:00
 */
@RestController
@Api(tags = "AI音色")
@RequestMapping("/aiTimbre")
@Slf4j
public class AiTimbreController {

    private static final long TIMBRE_AUDIO_MAX_SIZE =  1024 * 1024 * 100;

    @Autowired
    private AiTimbreService aiTimbreService;

    /**
     * 处理音色库管理页面的查询请求
     *
     * 该接口用于音色库管理页面，根据用户的查询条件返回相应的音色任务列表
     * 它要求请求体中必须包含有效的页码和每页条数，否则将返回错误信息
     *
     * @param req 包含页码、每页条数、音色名称、音色键和类型的请求对象
     * @return 返回一个包含音色任务列表的分页对象，或者在参数校验失败时返回错误信息
     */
    @PostMapping("/manage")
    @ApiOperation("音色库管理页面查询接口")
    public ResultDto<PageBean<AiTimbreTaskPageQueryResp>> manageQueryAiTimbreTaskList(@RequestBody AiTimbreTaskPageQueryReq req) {
        if(req.getPageNum() == null || req.getPageNum() < 1) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "页码不能为空");
        }
        if(req.getPageSize() == null || req.getPageSize() < 1) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "每页条数不能为空");
        }
        PageBean<AiTimbreTaskPageQueryResp> pageBean = aiTimbreService.manageQueryAiTimbreTaskList(req.getPageNum(), req.getPageSize(), req.getTimbreName(), req.getTimbreKey(), req.getType(),req.getPlatform());
        return ResultDto.success(pageBean);
    }

    /**
     * 处理自研音色训练查询请求
     * 该接口用于分页查询自研音色训练任务列表
     *
     * @param req 包含查询条件的请求对象，包括页码、每页条数、音色名称、音色标识和状态
     * @return 返回一个包含分页查询结果的ResultDto对象，包括音色训练任务列表
     */
    @PostMapping("/train")
    @ApiOperation("自研音色训练查询接口")
    public ResultDto<PageBean<AiTimbreTaskPageQueryResp>> aiTimbreTrainTaskList(@RequestBody AiTimbreTaskTrainPageQueryReq req) {
        if(req.getPageNum() == null || req.getPageNum() < 1) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "页码不能为空");
        }
        if(req.getPageSize() == null || req.getPageSize() < 1) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "每页条数不能为空");
        }
        PageBean<AiTimbreTaskPageQueryResp> pageBean = aiTimbreService.queryAiTimbreTrainTaskByPage(req.getPageNum(), req.getPageSize(), req.getTimbreName(), req.getTimbreKey(), req.getStatus());
        return ResultDto.success(pageBean);
    }



    /**
     * 新增音色训练任务接口
     * 该接口用于接收音色训练任务请求，验证请求数据的合法性，然后调用服务层进行任务添加
     *
     * @param req 音色训练任务添加请求对象，包含音色名称、音色说明和文件列表
     * @return 返回结果对象，包含操作状态码和消息
     */
    @PostMapping("/task/add")
    @ApiOperation("新增音色训练任务")
    public ResultDto aiTimbreTaskAdd(@RequestBody AiTimbreTaskAddReq req) {
        if (CollectionUtils.isEmpty(req.getFiles()) || req.getFiles().size() > 3) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "文件不能为空且文件数量不能超过3个");
        }
        if (StringUtils.isEmpty(req.getTimbreName()) || req.getTimbreName().length() > 100) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "音色名称不能为空且长度不能超过100");
        }
        if (StringUtils.isNotEmpty(req.getTimbreInfo()) && req.getTimbreInfo().length() > 100) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "音色说明长度不能超过100");
        }
        log.info("AiTimbreTaskAddReq req:{}", JSON.toJSONString(req));
        aiTimbreService.addAiTimbreTrainTask(req.getTimbreName(), req.getTimbreInfo(), req.getFiles());
        return new ResultDto();
    }

    /**
     * 修改音色训练任务接口
     * @param req 修改音色训练任务请求对象，包含音色ID、音色名称、音色说明、文件列表和最近音频名称列表
     * @return 返回结果对象，包含操作状态码和消息
     */
    @PostMapping("/task/modify")
    @ApiOperation("修改音色训练任务")
    public ResultDto aiTimbreTaskModify(@RequestBody AiTimbreTaskModifyReq req) {
        if (StringUtils.isEmpty(req.getTimbreName()) || req.getTimbreName().length() > 100) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "音色名称不能为空且长度不能超过100");
        }
        if (StringUtils.isNotEmpty(req.getTimbreInfo()) && req.getTimbreInfo().length() > 100) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "音色说明长度不能超过100");
        }
        if (CollectionUtils.isNotEmpty(req.getFiles())) {
            if (CollectionUtils.isEmpty(req.getRecentAudioNameList())) {
                if (req.getFiles().size() > 3) {
                    return ResultDto.fail(ResultDto.CODE_FAIL, "文件数量不能超过3个");
                }
            } else {
                if (req.getRecentAudioNameList().size() + req.getFiles().size() > 3) {
                    return ResultDto.fail(ResultDto.CODE_FAIL, "文件数量不能超过3个");
                }
            }
        } else {
            if (CollectionUtils.isEmpty(req.getRecentAudioNameList())) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "文件不能为空且文件数量不能超过3个");
            }
        }
        aiTimbreService.aiTimbreTaskModify(req.getTimbreId(), req.getTimbreName(), req.getTimbreInfo(), req.getFiles(), req.getRecentAudioNameList());
        return new ResultDto();
    }

    /**
     * 删除音色训练任务
     *
     * @param id 音色训练任务的唯一标识符
     * @return 返回一个表示操作结果的ResultDto对象
     */
    @GetMapping("/task/delete/{id}")
    @ApiOperation("删除音色训练任务")
    public ResultDto aiTimbreTaskDelete(@PathVariable("id") Long id) {
        aiTimbreService.deleteAiTimbreTrainTask(id);
        return new ResultDto();
    }



    /**
     * 开始音色训练任务的接口
     * 当访问此接口时，会触发音色训练任务的开始
     * 此接口需要一个特定的id作为参数，用以指定要开始训练的音色任务
     *
     * @param id 音色训练任务的唯一标识符
     * @return 返回一个表示操作结果的ResultDto对象
     */
    @GetMapping("/task/startTrain/{id}")
    @ApiOperation("音色训练任务开始训练")
    public ResultDto aiTimbreTaskStartTrain(@PathVariable("id") Long id) {
        aiTimbreService.aiTimbreTrainTaskStartTrain(id);
        return new ResultDto();
    }

    /**
     * 处理音色训练任务结束训练的请求
     * 当音色训练任务完成时，调用此接口来结束训练过程
     *
     * @param id 音色训练任务的ID，通过URL路径传递
     * @param timbreKey 音色的键值，通过请求参数传递
     * @return 返回一个表示操作结果的ResultDto对象
     */
    @GetMapping("/task/finishTrain/{id}")
    @ApiOperation("音色训练任务结束训练")
    public ResultDto aiTimbreTaskFinishTrain(@PathVariable("id") Long id, @RequestParam(value = "timbreKey") String timbreKey) {
        aiTimbreService.aiTimbreTrainTaskFinishTrain(id, timbreKey);
        return new ResultDto();
    }


    /**
     * 处理音色训练任务的重新训练请求
     * 当需要对已有的音色训练任务进行重新训练时，通过此接口发起请求
     *
     * @param id 音色训练任务的唯一标识符，通过URL路径参数传递
     * @return 返回一个表示操作结果的ResultDto对象，用于告知客户端操作成功或失败
     */
    @GetMapping("/task/reTrain/{id}")
    @ApiOperation("音色训练任务重新训练")
    public ResultDto aiTimbreTaskReTrain(@PathVariable("id") Long id) {
        aiTimbreService.aiTimbreTrainTaskReTrain(id);
        return new ResultDto();
    }

    /**
     * 音色上线接口
     * 当需要将某个音色标记为在线状态时，可以通过此接口进行操作
     * 主要用于更新音色的在线状态，通知系统或用户该音色已上线
     *
     * @param id 需要上线的音色的ID，通过URL路径参数传递
     * @return 返回一个表示操作结果的ResultDto对象，包含操作成功或失败的信息
     */
    @GetMapping("/task/online/{id}")
    @ApiOperation("音色上线")
    public ResultDto aiTimbreTaskOnline(@PathVariable("id") Long id) {
        aiTimbreService.aiTimbreTrainTaskOnline(id);
        return new ResultDto();
    }


    /**
     * 获取音频下载列表接口
     * 根据提供的任务ID，获取与该任务相关的音频文件下载链接列表
     *
     * @param id 任务ID，用于标识特定的音频任务
     * @return 返回一个ResultDto对象，其中包含音频下载链接的列表如果找不到相关的音频列表，将返回空列表
     */
    @GetMapping("/task/getAudios/{id}")
    @ApiOperation("获取音频下载列表")
    public ResultDto<List<String>> getAiTimbreTaskAudios(@PathVariable("id") Long id) {
        List<String> audioList = aiTimbreService.getAiTimbreTrainTaskAudio(id);
        return ResultDto.success(audioList);
    }

    /**
     * 音色训练音频文件下载接口
     * 该接口允许用户通过提供音色ID和文件名来下载音色训练用的音频文件
     *
     * @param timbreId 音色ID，用于标识特定的音色训练
     * @param file 音频文件名，指定需要下载的文件
     * @param response 用于输出流响应，通过此对象将文件流返回给客户端
     * @return ResponseEntity 表示HTTP响应的实体，包含下载文件或错误信息
     */
    @GetMapping("/downloadFileOss")
    @ApiOperation(value = "音色训练音频文件下载", notes = "音色训练音频文件下载")
    public ResponseEntity downloadFileOss(@RequestParam(value = "timbreId") Long timbreId, @RequestParam(value = "file") String file, HttpServletResponse response) {
        //文件下载
        AiTimbreAudioInfo audioInfo = aiTimbreService.downloadAudioFile(timbreId, file);
        OutputStream out = null;
        try {
            out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(audioInfo.getAudio());
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(audioInfo.getAudioName(), "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            log.error("音色训练音频文件下载", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("下载失败！");
        }finally {
            if(Objects.nonNull(audioInfo.getAudio())){
                try {
                    audioInfo.getAudio().close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
        return ResponseEntity.ok().body(null);
    }


     /**
     * 预览音色接口
     * 该接口用于提供音色试听功能，根据用户选择的音色、输入的文本、音量和语速等参数，生成并返回试听音频文件
     *
     * @param req 包含预览请求参数的对象，包括音色key、预览文本、音量和语速等
     * @param response 用于输出音频流的HttpServletResponse对象
     * @return 返回一个ResponseEntity对象，包含执行结果
     */
     @PostMapping("/preview")
     @ApiOperation(value = "音色试听", notes = "音色试听")
     public ResponseEntity preview(@RequestBody AiTimbrePreviewReq req, HttpServletResponse response) {
        // 检查音色key是否为空
        if (StringUtils.isEmpty(req.getTimbreKey())) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音色key不能为空！");
        }
        // 检查预览文本是否为空
        if (StringUtils.isEmpty(req.getPreviewText())) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("试听文本不能为空");
        }
        // 如果音量不为空，检查音量是否在有效范围内
        if (Objects.nonNull(req.getVolume())) {
            if (req.getVolume() < 0 || req.getVolume() > 100) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音量需要为0~100");
            }
        }
        // 如果语速不为空，检查语速是否在有效范围内
        if (Objects.nonNull(req.getSpeechRate()))  {
            if (req.getSpeechRate() < -500 || req.getSpeechRate() > 500) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音量需要为-500~500");
            }
        }
        OutputStream out = null;
        try {
            // 获取输出流，用于输出音频数据
            out = response.getOutputStream();
            // 调用服务方法生成预览音频数据
            byte[] bytes = aiTimbreService.previewTimbre(req.getPreviewText(), req.getTimbreKey(), req.getSpeechRate(), req.getVolume());
            // 重置响应，准备输出音频流
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            // 写入音频数据到输出流
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            // 记录错误日志
            log.error("音色试听", e);
            // 返回下载失败信息
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("下载失败！");
        }
        // 返回成功响应
        return ResponseEntity.ok().body(null);

    }



    /**
     * 删除指定名称的音频文件
     *
     * @param name 音频文件的名称，不能为空
     * @return 返回一个ResultDto对象，包含一个字符串列表如果删除成功，列表为null
     * @throws CjjServerException 如果文件名为空，抛出此异常
     */
    @GetMapping("/task/deleteAudio/{name}")
    @ApiOperation("删除音频文件")
    public ResultDto<List<String>> deleteAudio(@PathVariable("name") String name) {
        // 检查文件名是否为空，如果为空，则抛出异常
        if(StringUtils.isEmpty(name)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "文件名不能为空");
        }
        // 调用服务方法删除音频文件
        aiTimbreService.deleteAudioFile(name);
        // 返回成功结果，由于删除操作没有返回数据，所以传入null
        return ResultDto.success(null);
    }





    /**
     * 上传音频文件接口
     * 该接口接收一个音频上传请求，包含音频文件及相关信息，并尝试将音频文件上传至服务器
     * 如果上传成功，返回包含音频文件信息的响应对象；如果上传失败，返回错误信息
     *
     * @param trainAudioUploadReq 音频上传请求对象，包含音频文件、文件名、上传ID、当前分片编号等信息
     * @return 返回一个ResultDto对象，包含上传结果或错误信息
     */
    @PostMapping("/task/uploadAudio")
    @ApiOperation(value = "分片上传音频文件")
    public ResultDto<AiTimbreTrainAudioUploadResp> uploadAudio(@Validated AiTimbreTrainAudioUploadReq trainAudioUploadReq) {
        try {
            // 记录上传音频文件的日志信息
            log.info("上传音频文件:{}", trainAudioUploadReq.getFilename());
            // 调用服务层方法处理音频文件上传逻辑
            AiTimbreTrainAudioUploadResp aiTimbreTrainAudioUploadResp = aiTimbreService.uploadTrainAudio(trainAudioUploadReq);
            // 如果上传成功，返回成功响应
            return ResultDto.success(aiTimbreTrainAudioUploadResp);
        } catch (Exception e) {
            // 如果上传失败，记录错误日志并返回错误响应
            log.error("uploadId:{}，第{}个分片上传失败", trainAudioUploadReq.getUploadId(), trainAudioUploadReq.getPartNumber(), e);
            return ResultDto.fail();
        }
    }



    /**
     * 处理音频文件上传完成的请求
     * 此方法用于接收客户端发送的音频文件上传完成请求，并调用服务层方法进行处理
     *
     * @param finishReq 包含上传完成请求信息的对象，包括上传ID和密钥
     * @return 返回一个ResultDto对象，包含上传结果信息
     */
    @PostMapping("/task/uploadAudioFinish")
    @ApiOperation(value = "完成上传音频文件")
    public ResultDto<AiTimbreTrainAudioUploadResp> uploadAudio(@RequestBody AiTimbreTrainAudioUploadFinishReq finishReq) {
        try {
            // 记录上传音频文件的日志信息
            log.info("上传音频文件完成:uploadId{}", finishReq.getUploadId());
            // 调用服务层方法处理音频文件上传逻辑
            AiTimbreTrainAudioUploadResp aiTimbreTrainAudioUploadResp = aiTimbreService.uploadAudioFileFinish(finishReq.getUploadId(), finishReq.getKey(), finishReq.getPartList());
            // 如果上传成功，返回成功响应
            return ResultDto.success(aiTimbreTrainAudioUploadResp);
        } catch (Exception e) {
            // 如果上传失败，记录错误日志并返回错误响应
            log.error("uploadId:{}，合并分片失败", finishReq.getUploadId(), e);
            return ResultDto.fail();
        }
    }


    /**
     * 刷新缓存接口
     * 当接收到特定的语音识别请求时，此接口用于更新或刷新缓存中的语音数据
     * 主要目的是确保语音处理的准确性和时效性
     *
     * @param req 包含刷新缓存所需信息的请求对象，包括音色键和缓存文本
     * @return 返回操作结果封装对象，表示缓存刷新是否成功
     */
    @PostMapping("/refresh")
    @ApiOperation("刷新缓存")
    public ResultDto<Boolean> refreshCache(@RequestBody AiTimbreCacheRefreshReq req) {
        // 调用服务层方法刷新缓存，传入音色键、缓存文本和一个表示是否强制刷新的标志
        return ResultDto.success(aiTimbreService.refreshCache(req.getTimbreKey(), req.getCacheText(), true));
    }


    /**
     * 查询缓存文本接口
     *
     * @param req 包含查询信息的请求对象，包括音色键和缓存文本
     * @return 返回一个包含缓存文本列表的ResultDto对象
     */
    @PostMapping("/queryCacheText")
    @ApiOperation("查询缓存文本")
    public ResultDto<List<String>> queryCacheText(@RequestBody AiTimbreCacheTextReq req) {
        // 调用服务层方法查询缓存文本
        List<String> list = aiTimbreService.queryCacheText(req.getTimbreKey(), req.getCacheText());
        return ResultDto.success(list);
    }

    /**
     * 获取外呼机器人音色下拉框数据
     *[
     *     {
     *         "timbreKey": "zh_female_qinqienvsheng_moon_bigtts",
     *         "timbreName": "亲切女声"
     *     }
     *]
     * @return 返回所有使用平台是机器人平台的音色列表数据
     */
    @GetMapping("/get/timbre/list")
    @ApiOperation("获取音色下拉列表")
    public ResultDto<List<AiTimbreConfigsResp>> timbreConfigList() {
       return aiTimbreService.timbreConfigList();
    }

    /**
     * 新增音色。
     * @param aiRobotManageCreateReq 新增机器人配置请求
     * @return 结果DTO
     */
    @PostMapping("/create")
    @ApiOperation(value = "新增音色")
    public ResultDto<TimbreSimpleVo> create(@RequestBody AiTimbreInfoCreateReq aiRobotManageCreateReq) {
        return aiTimbreService.createTts(aiRobotManageCreateReq);
    }

    /**
     * 供应商音色试听接口
     * <p>
     * 根据请求参数生成指定音色的音频数据并返回。支持不同供应商（数禾、捷通等）的音色试听，
     * 对数禾供应商会进行音量（0-100）和语速（-500到500）的参数校验，并返回PCM格式音频；
     * 其他供应商返回WAV格式音频。
     * </p>
     *
     * @param req 音色试听请求参数，包含：
     *            - type: 供应商类型（shuhe=数禾，jietong=捷通等）
     *            - text: 待转换的文本内容
     *            - timbreKey: 音色键值
     *            - speechRate: 语速（可选，仅数禾供应商有效，范围-500~500）
     *            - volume: 音量（可选，仅数禾供应商有效，范围0~100）
     * @param response HTTP响应对象，用于输出音频流数据
     * @return ResponseEntity 返回处理结果：
     *                        - 成功时返回200状态码和null body（音频数据已写入response输出流）
     *                        - 失败时返回500状态码和错误提示信息
     */
    @PostMapping("/trial/listening")
    @ApiOperation(value = "供应商音色试听")
    public ResponseEntity listening(@RequestBody @Validated AiTimbreTrialListeningReq req, HttpServletResponse response) {
        OutputStream out = null;
        try {
            String  type = req.getType();
            if (type.equals("shuhe")) {
                // 如果音量不为空，检查音量是否在有效范围内
                if (Objects.nonNull(req.getVolume())) {
                    if (req.getVolume() < 0 || req.getVolume() > 100) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音量需要为0~100");
                    }
                }
                // 如果语速不为空，检查语速是否在有效范围内
                if (Objects.nonNull(req.getSpeechRate()))  {
                    if (req.getSpeechRate() < -500 || req.getSpeechRate() > 500) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("语速需要为-500~500");
                    }
                }
                // 获取输出流，用于输出音频数据
                out = response.getOutputStream();
                // 调用服务方法生成预览音频数据
                byte[] bytes = aiTimbreService.previewTimbre(req.getText(), req.getTimbreKey(), req.getSpeechRate(), req.getVolume());
                // 重置响应，准备输出音频流
                response.reset();
                response.setContentType("application/octet-stream; charset=utf-8");
                // 写入音频数据到输出流
                out.write(bytes);
                out.flush();
            } else if (type.equals("jietong")){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("试听失败！");
            }else {
                out = response.getOutputStream();
                byte[] bytes = aiTimbreService.listening(req);
                response.reset();
                response.setContentType("audio/wav");
                out.write(bytes);
                out.flush();
            }
        } catch (IOException e) {
            log.error("供应商音色试听失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("试听失败！");
        }
        return ResponseEntity.ok().body(null);
    }


}
