/*
 * @Author: lushuaibing
 * @Date: 2024-11-06 11:18:25
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-11 14:23:33
 * @Description: 我的案件池
 */
import { useAuth } from '@/hooks';
import { exportAsset } from '@/services/assetAllCasePoolService';
import { getAssetMyCaseUrl } from '@/services/assetMyCasePool';
import { fileDownload } from '@/utils/fileDownload';
import { render as amisRender, toast } from '@dataseed/amis';
import { generateCommonPage, getBasicListSchemaV2 } from '@dataseed/amis-utils';
import { useOutletContext } from 'umi';
import { columns, isNoSearchExp, search, searchFields } from './constant';

const AssetMyCasePool = () => {
  const { env } = useOutletContext();
  /** 按钮权限 */
  const checkAuth = useAuth();
  /** 按钮权限 查看 导出 */
  const [LOOK, EXPORT] = checkAuth([1065, 1066]);

  /**
   * @description: 导出全部
   * @param {*} params 筛选条件
   * @return {*}
   */
  const exportAllCase = async (params) => {
    try {
      const res = await exportAsset(params);
      fileDownload(res);
    } catch (error) {
      console.log(error);
      toast.error(error?.message || '导出失败');
    }
  };

  return (
    <div className="asset-my-case-pool">
      {amisRender(
        generateCommonPage({
          type: 'page',
          id: 'assetMyPage',
          data: {
            isNoSearch: isNoSearchExp,
            formValues: {},
          },
          body: [
            getBasicListSchemaV2({
              filter: {
                title: '',
                mode: 'horizontal',
                body: search,
                actions: [
                  {
                    type: 'button',
                    label: '重置',
                    actionType: 'reset',
                    onEvent: {
                      click: {
                        actions: [
                          {
                            actionType: 'setValue',
                            componentId: 'assetMyPage',
                            args: {
                              value: {
                                formValues: {},
                                isNoSearch: true,
                              },
                            },
                          },
                        ],
                      },
                    },
                  },
                  {
                    type: 'button',
                    label: '查询',
                    level: 'primary',
                    actionType: 'submit',
                  },
                ],
                onEvent: {
                  change: {
                    actions: [
                      {
                        actionType: 'setValue',
                        componentId: 'assetMyPage',
                        args: {
                          value: {
                            formValues: searchFields,
                            isNoSearch: isNoSearchExp,
                          },
                        },
                      },
                    ],
                  },
                },
              },
              api: {
                url: getAssetMyCaseUrl,
                method: 'post',
                data: {
                  ...searchFields,
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                adaptor: (resData) => {
                  return {
                    items: resData?.list || [],
                    count: resData?.total || 0,
                  };
                },
              },
              headerToolbar: [
                {
                  type: 'button',
                  label: '导出',
                  level: 'primary',
                  disabledOn: '${isNoSearch}',
                  onClick: (e, data) => {
                    const { formValues } = data?.data || {};
                    exportAllCase(formValues);
                  },
                  visibleOn: '${EXPORT}',
                },
              ],
              columns,
            }),
          ],
        }),
        {
          data: {
            LOOK,
            EXPORT,
          },
        },
        env,
      )}
    </div>
  );
};

export default AssetMyCasePool;
