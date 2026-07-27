/* eslint-disable no-template-curly-in-string */

import {
  generateBasicFormV2,
  generateCustomPaddingTabs,
  getMiddleSizeDialogSchema,
} from '@dataseed/amis-utils';
import moment from 'moment';

import { apiUserMangeMedGet } from '../service';
import { outputArray } from '../utils';
import { baseInfo } from './detailTabs/baseInfo';
import { beisenInfo } from './detailTabs/beisenInfo';
import { caseInfo } from './detailTabs/caseInfo';
import { featureInfo } from './detailTabs/featureInfo';
import { lifeCycle } from './detailTabs/lifeCycle';

// 查看信息
export const detailTabBtn = (config = {}) => {
  return {
    type: 'button',
    label: '查看',
    level: 'link',
    actionType: 'dialog',
    dialog: getMiddleSizeDialogSchema({
      title: '查看调解员信息',
      actions: [],
      body: {
        type: 'form',
        data: {
          tabType: 'a',
        },
        /** 获取详情 */
        initApi: {
          method: 'get',
          url: apiUserMangeMedGet,
          data: {
            id: '${id}',
          },
          adaptor(payload = {}, res) {
            const isSuccess = res.code === 17000200;

            const { entryTime, userFields = [], ...rest } = payload;

            const lifeCycleSource = userFields.filter(
              (item) => item.page === 'life_cycle',
            );
            const featureInfoSource = userFields.filter(
              (item) => item.page === 'feature',
            );

            return {
              status: isSuccess ? 0 : 1,
              msg: isSuccess ? undefined : res.message,
              data: {
                ...rest,
                entryTime: entryTime
                  ? moment(entryTime).format('YYYY-MM-DD')
                  : undefined,
                lifeCycle: outputArray([
                  ...lifeCycleSource,
                  {
                    name: 'jobLabelDesc',
                    label: '作业标签',
                  },
                ]),
                featureInfo: outputArray(featureInfoSource),
              },
            };
          },
        },
        body: [
          generateBasicFormV2({
            type: 'form',
            noPadding: true,
            static: true,
            actions: [],
            wrapWithPanel: false,
            body: [
              generateCustomPaddingTabs({
                noPadding: true,
                noPaddingContent: {
                  top: false,
                  bottom: true,
                },
                tabs: [
                  {
                    title: '基础信息',
                    body: [baseInfo()],
                  },
                  {
                    title: '北森信息',
                    body: [beisenInfo()],
                  },
                  {
                    title: '生命周期',
                    body: [lifeCycle()],
                  },
                  {
                    title: '特征信息',
                    body: [featureInfo()],
                  },
                  {
                    title: '分案信息',
                    body: [caseInfo()],
                  },
                ],
              }),
            ],
          }),
        ],
      },
    }),
    ...config,
  };
};
