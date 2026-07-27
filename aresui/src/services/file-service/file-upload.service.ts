import { fileService, commonService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { Service } from '~/core/service'
import uploadFileController from "~/config/server/common-service/upload-file.controller";

export class FileUploadService extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 文件在线查看
   */
  public view() {
    return this.netService.send({
      server: fileService.fileUploadController.view
    })
  }
  /**
   * 上传压缩文件，后台进行解压缩
   */
  public unZipCaseFile(data) {
    return this.netService.send({
      server: fileService.fileUploadController.unZipCaseFile,
      data
    })
  }
  /**
   * 根据id查看文件
   */
  public getUploadFile(data) {
    return this.netService.send({
      server: commonService.uploadFileController.getUploadFile,
      append: data
    })
  }
  /**
   * 获取文件列表信息
   * @param ids 
   */
  public getAllUploadFileByIds(ids) {
    return this.netService.send({
      server: commonService.uploadFileController.getAllUploadFileByIds,
      append: ids
    })
  }

  /**
   * 获取文件流 
   */
  public getFileStreamById(fileId: string) {
    return this.netService.send({
      server: commonService.uploadFileController.getFileStreamById,
      append: fileId
    })
  }

  public deleteById(fileId) {
    return this.netService.send({
      server: commonService.uploadFileController.deleteById,
      data: {
        fileId
      }
    })
  }

  /**
   * 根据文件名下载文件
   */
  public getFileByName(name,data?) {
    return this.netService.send({
      server: commonService.uploadFileController.getFileByName,
      append: name,
      data
    })
  }

  /**
   * 根据文件名下载文件
   */
  public getRunFileByName(name) {
    return this.netService.send({
      server: commonService.uploadFileController.getRunFileByName,
      append: name,
      responseType: 'blob',
    })
  }

  /**
   * 上传文件
   */
     public getImportSchedulingTemplate(data,info) {
      return this.netService.send({
        server: commonService.uploadFileController.getImportSchedulingTemplate,
        append: data,
        info,
      })
    }
}
