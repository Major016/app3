package cn.fintecher.fplms.service.utils;

import com.alibaba.fastjson.util.IOUtils;

import java.io.*;
import java.nio.file.Files;

/**
 * Created by xuhualong on 2017/2/11.
 */
public class FileUtils {

    public static final void copyFile(final InputStream in, final File dst) throws IOException {
        final OutputStream out = new FileOutputStream(dst);
        copyFile(in, out);
    }

    public static final void copyFile(final InputStream in, String dst) throws IOException {
        File file = new File(dst);
        Boolean isFile = false;
        if (!file.exists()) {
            File parentFile = file.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            isFile = file.createNewFile();
        }
        if (Boolean.TRUE.equals(isFile)) {
            final OutputStream out = new FileOutputStream(file);
            copyFile(in, out);
        }
    }

    public static void writeFileToOutput(File file, OutputStream os) {
        FileInputStream is = null;
        try {
            is = new FileInputStream(file);
            copyFile(is, os);
            is.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            IOUtils.close(is);
        }
    }

    public static void copyFile(final InputStream in, final OutputStream out)
            throws IOException {
        final byte[] buf = new byte[1024];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }

    @SuppressWarnings("all")
    public static void deleteAllFilesOfDir(File path) {
        if (!path.exists()) {
            return;
        }
        if (path.isFile()) {
            path.delete();
            return;
        }
        File[] files = path.listFiles();
        for (int i = 0; i < files.length; i++) {
            deleteAllFilesOfDir(files[i]);
        }
        path.delete();
    }

    public static void deleteFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        if (file.isFile()) {
            try {
                Files.delete(file.toPath());
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
    }


    public static File writeStringToFile(String filePath, String content) {
        PrintStream ps = null;
        try {
            File file = new File(filePath);
            ps = new PrintStream(new FileOutputStream(file));
            ps.println(content);
            return file;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
        return null;
    }

    public static File createFile(String filePath) throws IOException {
        // 创建临时文件
        File file = new File(filePath);
        Boolean isFile = false;
        if (file.exists()) {
            try {
                Files.delete(file.toPath());
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
        isFile = file.createNewFile();
        return Boolean.TRUE.equals(isFile) ? file : null;
    }

    /**
     * 读取txt文件的内容
     *
     * @param file 想要读取的文件对象
     * @return 返回文件内容
     */
    public static String readTxt(File file) {
        StringBuilder result = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String s = null;
            while ((s = br.readLine()) != null) {
                result.append(s).append(System.lineSeparator());
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }

}
