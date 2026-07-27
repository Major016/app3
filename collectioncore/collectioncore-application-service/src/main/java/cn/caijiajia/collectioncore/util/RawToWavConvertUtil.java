package cn.caijiajia.collectioncore.util;


import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
/**
 * raw 转 wav
 * 文件名：RawToWavConvertUtil
 * 创建日期：2025/2/18
 * 作者：wangtianqi
 */
@Slf4j
public class RawToWavConvertUtil {

    /**
     * 将原始音频字节数组转换为 WAV 格式的字节数组
     *
     * @param rawData 原始音频数据字节数组
     * @return WAV 格式的字节数组
     */
    public static byte[] convertRawToWav(byte[] rawData) {
        if (rawData == null || rawData.length == 0) {
            return null;
        }
        int sampleRate = 8000; // 采样率 8000 Hz
        int channels = 1; // 单声道
        int bitDepth = 16; // 位深度 16 位

        // 计算 WAV 文件头
        byte[] wavHeader = createWavHeader(rawData.length, sampleRate, channels, bitDepth);

        // 创建一个 ByteArrayOutputStream 用于合并文件头和原始数据
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            // 写入文件头
            outputStream.write(wavHeader);
            // 写入原始音频数据
            outputStream.write(rawData);
        } catch (IOException e) {
            log.error("Error writing WAV header", e);
            return null;
        }

        // 将合并后的数据转换为字节数组返回
        return outputStream.toByteArray();
    }

    /**
     * 创建 WAV 文件头
     *
     * @param dataSize   原始音频数据的大小
     * @param sampleRate 采样率
     * @param channels   声道数
     * @param bitDepth   位深度
     * @return WAV 文件头的字节数组
     */
    private static byte[] createWavHeader(int dataSize, int sampleRate, int channels, int bitDepth) {
        byte[] header = new byte[44];

        // ChunkID: "RIFF"
        header[0] = 'R';
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';

        // ChunkSize: 36 + dataSize
        int chunkSize = 36 + dataSize;
        header[4] = (byte) (chunkSize & 0xff);
        header[5] = (byte) ((chunkSize >> 8) & 0xff);
        header[6] = (byte) ((chunkSize >> 16) & 0xff);
        header[7] = (byte) ((chunkSize >> 24) & 0xff);

        // Format: "WAVE"
        header[8] = 'W';
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';

        // Subchunk1ID: "fmt "
        header[12] = 'f';
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';

        // Subchunk1Size: 16 for PCM
        header[16] = 16;
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;

        // AudioFormat: 1 for PCM
        header[20] = 1;
        header[21] = 0;

        // NumChannels
        header[22] = (byte) channels;
        header[23] = 0;

        // SampleRate
        header[24] = (byte) (sampleRate & 0xff);
        header[25] = (byte) ((sampleRate >> 8) & 0xff);
        header[26] = (byte) ((sampleRate >> 16) & 0xff);
        header[27] = (byte) ((sampleRate >> 24) & 0xff);

        // ByteRate = SampleRate * NumChannels * BitDepth / 8
        int byteRate = sampleRate * channels * bitDepth / 8;
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);

        // BlockAlign = NumChannels * BitDepth / 8
        int blockAlign = channels * bitDepth / 8;
        header[32] = (byte) blockAlign;
        header[33] = 0;

        // BitsPerSample
        header[34] = (byte) bitDepth;
        header[35] = 0;

        // Subchunk2ID: "data"
        header[36] = 'd';
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';

        // Subchunk2Size = dataSize
        header[40] = (byte) (dataSize & 0xff);
        header[41] = (byte) ((dataSize >> 8) & 0xff);
        header[42] = (byte) ((dataSize >> 16) & 0xff);
        header[43] = (byte) ((dataSize >> 24) & 0xff);

        return header;
    }


}