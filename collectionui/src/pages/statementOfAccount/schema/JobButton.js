import { createDefaultValue, createSchemaByType } from '@/utils/amisHelper';
import { createOptions } from '@/utils/shared';

import { triggerJobServer } from '../apis';
import { JOB_ENUM, SCENE_ENUM } from '../constant';

/**
 * @description 对其界面 弹框-基础表单
 * @param { string } visibleOn
 * {@link http://moka.dmz.dev.caijj.net/dataseeddesigndocui/#/amis/examples/dialog/basicForm 基础表单(标准)}
 */
export const CreateJobButtonSchema = (visibleOn) =>
  createSchemaByType('button', {
    label: '跑数',
    actionType: 'dialog',
    visibleOn,
    dialog: {
      showErrorMsg: false,
      title: [
        {
          type: 'tpl',
          tpl: '跑数',
        },
      ],
      showCloseButton: false,
      body: {
        type: 'form',
        data: {
          jobOptions: createOptions(JOB_ENUM),
          sceneOptions: createOptions(SCENE_ENUM),
          batchNo: '',
        },
        api: triggerJobServer({
          // '&': '$$',
          jobName: createDefaultValue('${jobName}'),
          bizScene: createDefaultValue('${scene}'),
          batchNo: createDefaultValue('${batchNo}'),
        }),
        body: [
          {
            type: 'select',
            source: '${jobOptions}',
            name: 'jobName',
            placeholder: '请选择',
            required: true,
            label: '跑数任务',
          },
          {
            type: 'select',
            source: '${sceneOptions}',
            name: 'scene',
            placeholder: '请选择',
            required: true,
            label: '业务类型',
          },
          createSchemaByType('input-number', {
            name: 'batchNo',
            placeholder: '请输入',
            // @ts-ignore
            requiredOn: "${jobName === 'checkInfoImportJob'}",
            label: '批次号',
          }),
        ],
      },
    },
  });
