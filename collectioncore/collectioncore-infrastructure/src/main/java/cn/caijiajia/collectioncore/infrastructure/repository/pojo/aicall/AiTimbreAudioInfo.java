package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;

/**
 * 文件名：AiTimreAudioInfo
 * 创建日期：2025/2/6
 * 作者：wangtianqi
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AiTimbreAudioInfo {

    private String audioName;

    private InputStream audio;
}