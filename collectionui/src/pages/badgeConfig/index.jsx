/* eslint-disable */
import './register';
import './validate';

import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { useOutletContext } from 'umi';

import { PageSchema } from './schema/page';

const BadgeConfig = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;
  // 勋章配置-新增按钮
  const ADD = checkAuthority('config-badgeconfig-add');
  // 勋章配置-编辑按钮
  const EDIT = checkAuthority('config-badgeconfig-edit');
  // 勋章配置-详情按钮
  const DETAIL = checkAuthority('config-badgeconfig-detail');
  // 勋章配置-运行按钮
  const RUN = checkAuthority('config-badgeconfig-run');
  // 勋章配置-复制按钮
  const COPY = checkAuthority('config-badgeconfig-copy');
  // 勋章配置-试用运行按钮
  const TRIAL_RUN = checkAuthority('config-badgeconfig-trialRun');
  // 勋章配置-结束运行
  const END_RUN = checkAuthority('config-badgeconfig-endRun');

  return (
    <div>
      {amisRender(
        PageSchema,
        {
          standardMode: true,
          data: {
            ADD,
            EDIT,
            DETAIL,
            RUN,
            COPY,
            TRIAL_RUN,
            END_RUN,
          },
        },
        env,
      )}
    </div>
  );
};
/** eslint-disable-next-line */
export default Authorized.useAuthority('/collectionui/#/badgeConfig')(
  BadgeConfig,
);
