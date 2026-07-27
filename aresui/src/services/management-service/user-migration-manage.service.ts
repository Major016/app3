import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class UserMigrationManageService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 用户递补
   */
  @Debounce()
  public migrateUserData(data) {
    return this.netService.send({
      server: managementService.userMigrationManageController.migrateUser,
      data
    });
  }
}
