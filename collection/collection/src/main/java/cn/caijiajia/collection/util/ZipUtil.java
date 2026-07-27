package cn.caijiajia.collection.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FileUtils;


/**
 * @author changyong
 * @date 2018/10/15 | 下午2:36
 * @Description
 */
@Slf4j
public class ZipUtil {

    /**
     * 将存放在sourceFilePath目录下的源文件，打包成fileName名称的zip文件，并存放到zipFilePath路径下
     *
     * @param sourceFilePath :待压缩的文件路径
     * @param zipFilePath    :压缩后存放路径
     * @param fileName       :压缩后文件的名称
     * @return
     */
    @SuppressWarnings("all")
    public static boolean file2Zip(String sourceFilePath, String zipFilePath, String fileName) {
        boolean flag = false;
        File sourceFile = new File(sourceFilePath);

        FileOutputStream fos = null;
        ZipOutputStream zos = null;

        try {
            if (sourceFile.exists() == false) {
                log.warn("待压缩的文件目录：" + sourceFilePath + "不存在.");
            } else {

                File zipFile = new File(zipFilePath + "/" + fileName + ".zip");
                if (zipFile.exists()) {
                    System.out.println(zipFilePath + "目录下存在名字为:" + fileName + ".zip" + "打包文件.");
                    zipFile.delete();
                }

                File[] sourceFiles = sourceFile.listFiles();
                if (null == sourceFiles || sourceFiles.length < 1) {
                    System.out.println("待压缩的文件目录：" + sourceFilePath + "里面不存在文件，无需压缩.");
                } else {
                    fos = new FileOutputStream(zipFile);
                    zos = new ZipOutputStream(new BufferedOutputStream(fos));
                    byte[] bufs = new byte[1024 * 10];
                    for (int i = 0; i < sourceFiles.length; i++) {
                        //创建ZIP实体，并添加进压缩包
                        ZipEntry zipEntry = new ZipEntry(sourceFiles[i].getName());
                        zos.putNextEntry(zipEntry);
                        //读取待压缩的文件并写进压缩包里
                        BufferedInputStream bis = null;

                        try {
                            bis = new BufferedInputStream(new FileInputStream(sourceFiles[i]), 1024 * 10);
                            int read = 0;
                            while ((read = bis.read(bufs, 0, 1024 * 10)) != -1) {
                                zos.write(bufs, 0, read);
                            }
                        } catch (Exception e) {
                        } finally {
                            try {
                                if (null != bis) {
                                    bis.close();
                                }
                            } catch (Exception e) {
                            }
                        }

                    }

                    flag = true;
                }

            }
        } catch (FileNotFoundException e) {
            log.error("zip打包失败：", e);
            throw new CjjServerException(500, "zip打包失败", e);
        } catch (IOException e) {
            log.error("zip打包失败：", e);
            throw new CjjServerException(500, "zip打包失败", e);
        } finally {
            //关闭流
            try {
                if (null != fos) {
                    fos.close();
                }
            } catch (IOException e) {
            }
            try {
                if (null != zos) {
                    zos.close();
                }
            } catch (IOException e) {
            }
        }
        return flag;
    }

    // d但文件解压，需要传入解压后文件路径和名称
    public static boolean zip2File(String zipFilePath, String fileName) {
        boolean flag = false;
        File zipFile = new File(zipFilePath);

        FileInputStream fis = null;
        ZipInputStream zis = null;

        try {
            if (zipFile.exists() == false) {
                log.warn("待解压的文件：" + zipFile + "不存在.");
            } else {

                File fileFile = new File(fileName);
                if (fileFile.exists()) {
                    log.warn(fileFile + "目录下存在名字为:" + fileName + "文件.");
                    fileFile.delete();
                }

                zis = new ZipInputStream(new FileInputStream(zipFile));
                try (BufferedInputStream bis = new BufferedInputStream(zis)) {
                    if(zis.getNextEntry() != null){
                        try (FileOutputStream out = new FileOutputStream(fileFile)) {
                            try (BufferedOutputStream bos = new BufferedOutputStream(out)) {
                                int b;
                                while ((b = bis.read()) != -1) {
                                    bos.write(b);
                                }
                            }

                        }

                    }
                }
            }
        } catch (FileNotFoundException e) {
            log.error("zip解压失败：", e);
            throw new CjjServerException(500, "zip解压失败", e);
        } catch (IOException e) {
            log.error("zip解压失败：", e);
            throw new CjjServerException(500, "zip解压失败", e);
        } finally {
            //关闭流
            try {
                if (null != fis) {
                    fis.close();
                }
            } catch (IOException e) {
            }
            try {
                if (null != zis) {
                    zis.close();
                }
            } catch (IOException e) {
            }
        }
        return flag;
    }


    private static final int  BUFFER_SIZE = 2 * 1024;


    /**
     * 压缩成ZIP
     * @param srcDir 待压缩文件夹路径
     * @param zipDir 压缩后文件夹路径
     * @param zipFileName 压缩后文件名
     * @param KeepDirStructure  是否保留原来的目录结构,true:保留目录结构;
     *                          false:所有文件跑到压缩包根目录下(注意：不保留目录结构可能会出现同名文件,会压缩失败)
     * @throws RuntimeException 压缩失败会抛出运行时异常
     */
    public static void toZip(String srcDir, String zipDir, String zipFileName, boolean KeepDirStructure) throws RuntimeException, IOException {
        long start = System.currentTimeMillis();
        File tmpFile = new File(zipDir + "/" + zipFileName + ".zip");
        if (!tmpFile.exists()) {
            File parentFile = tmpFile.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            tmpFile.createNewFile();
        }
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(tmpFile))) {
            File sourceFile = new File(srcDir);
            compress(sourceFile, zos, sourceFile.getName(), KeepDirStructure);

            long end = System.currentTimeMillis();
            System.out.println("压缩完成，耗时：" + (end - start) +" ms");
        } catch (Exception e) {
            throw new RuntimeException("zip error from ZipUtils",e);
        }

    }


    /**
     * 递归压缩方法
     * @param sourceFile 源文件
     * @param zos        zip输出流
     * @param name       压缩后的名称
     * @param KeepDirStructure  是否保留原来的目录结构,true:保留目录结构;
     *                          false:所有文件跑到压缩包根目录下(注意：不保留目录结构可能会出现同名文件,会压缩失败)
     * @throws Exception
     */
    private static void compress(File sourceFile, ZipOutputStream zos, String name,
                                 boolean KeepDirStructure) throws Exception{

        byte[] buf = new byte[BUFFER_SIZE];
        if(sourceFile.isFile()){
            // 向zip输出流中添加一个zip实体，构造器中name为zip实体的文件的名字
            zos.putNextEntry(new ZipEntry(name));
            // copy文件到zip输出流中
            int len;
            FileInputStream in = new FileInputStream(sourceFile);
            while ((len = in.read(buf)) != -1){
                zos.write(buf, 0, len);
            }
            // Complete the entry
            zos.closeEntry();
            in.close();
        } else {
            File[] listFiles = sourceFile.listFiles();
            if(listFiles == null || listFiles.length == 0){
                // 需要保留原来的文件结构时,需要对空文件夹进行处理
                if(KeepDirStructure){
                    // 空文件夹的处理
                    zos.putNextEntry(new ZipEntry(name + "/"));
                    // 没有文件，不需要文件的copy
                    zos.closeEntry();
                }

            }else {
                for (File file : listFiles) {
                    // 判断是否需要保留原来的文件结构
                    if (KeepDirStructure) {
                        // 注意：file.getName()前面需要带上父文件夹的名字加一斜杠,
                        // 不然最后压缩包中就不能保留原来的文件结构,即：所有文件都跑到压缩包根目录下了
                        compress(file, zos, name + "/" + file.getName(),KeepDirStructure);
                    } else {
                        compress(file, zos, file.getName(),KeepDirStructure);
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        /** 测试压缩方法 */
        toZip("/Users/guoxilong/Desktop/text/voice", "/Users/guoxilong/Desktop/text/zipTmp", System.currentTimeMillis() + "", false);
//        FileUtils.deleteDirectory(new File("/Users/guoxilong/Desktop/text/voice"));
//        FileUtils.deleteDirectory(new File("/Users/guoxilong/Desktop/text/zipTmp"));

    }

}
