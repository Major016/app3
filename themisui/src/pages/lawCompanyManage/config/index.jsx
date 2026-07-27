import './index.less';

import { CheckCircleTwoTone } from '@ant-design/icons';
import { render as amisRender } from '@dataseed/amis';
import { Card, Col, message, Row, Tree } from 'antd';
import { useEffect, useState } from 'react';
import { history, useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { getStorageKey } from '@/utils/index';

import { companyConfigGet } from './service';

const { DirectoryTree } = Tree;

const Config = () => {
  const { env } = useOutletContext();
  const [detail, setDetail] = useState({});

  const title = (text) => {
    return {
      type: 'html',
      html: `<h3 style="margin-bottom: 20px;margin-right: 10px;font-weight: 500;">${text}</h3>`,
    };
  };

  const reqCompanyConfigGet = async () => {
    try {
      const companyCode = getStorageKey('detailCompanyCode');
      const res = await companyConfigGet({ companyCode });
      if (res.code === HTTP_CODE.SUCCESS) {
        setDetail({
          ...res.data,
        });
      }
    } catch (error) {
      message.error(error?.message);
    }
  };

  useEffect(() => {
    reqCompanyConfigGet();
  }, []);

  return (
    <div className="lawCompanyManageConfig">
      {amisRender(
        {
          type: 'page',
          data: { ...detail },
          body: [
            {
              type: 'form',
              title: '',
              mode: 'horizontal',
              horizontal: {
                leftFixed: 'md',
              },
              data: { ...detail },
              body: [
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      columnRatio: 4,
                      required: true,
                      clearable: true,
                      label: '公司简称',
                      type: 'input-text',
                      name: 'shortName',
                    },
                    {
                      disabled: true,
                      columnRatio: 4,
                      required: true,
                      clearable: true,
                      label: '公司代码',
                      type: 'input-text',
                      name: 'companyCode',
                    },
                  ],
                },
                title('Sftp配置'),
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      columnRatio: 4,
                      required: true,
                      clearable: true,
                      label: 'Sftp地址',
                      type: 'input-text',
                      name: 'sftpHost',
                    },
                    {
                      disabled: true,
                      columnRatio: 4,
                      required: true,
                      clearable: true,
                      label: 'Sftp端口',
                      type: 'input-text',
                      name: 'sftpPort',
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: 'Sftp账号',
                      type: 'input-text',
                      name: 'sftpAccount',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: 'Sftp密码',
                      type: 'input-text',
                      name: 'sftpPassword',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: 'Sftp路径',
                      type: 'input-text',
                      name: 'sftpPath',
                    },
                  ],
                },
                title('文件字段配置'),
                {
                  name: 'card',
                  children: () => {
                    return (
                      <Row>
                        <Col span={8}>
                          <h4
                            style={{
                              fontWeight: 500,
                              marginTop: 0,
                              marginButtom: 10,
                            }}
                          >
                            案件信息标准字段
                          </h4>
                          <Card
                            style={{
                              width: '90%',
                              height: '500px',
                              overflowY: 'scroll',
                            }}
                          >
                            {detail?.sftpFileConfig?.caseFieldConfig?.map(
                              (item, index) => {
                                return (
                                  <p
                                    style={{
                                      display: 'flex',
                                      justifyContent: 'space-between',
                                    }}
                                    key={index}
                                  >
                                    <span>{item}</span>
                                    <span>
                                      <CheckCircleTwoTone twoToneColor="#52c41a" />
                                    </span>
                                  </p>
                                );
                              },
                            )}
                          </Card>
                        </Col>
                        <Col span={8}>
                          <h4
                            style={{
                              fontWeight: 500,
                              marginTop: 0,
                              marginButtom: 10,
                            }}
                          >
                            还款信息标准字段
                          </h4>
                          <Card
                            style={{
                              width: '90%',
                              height: '500px',
                              overflowY: 'scroll',
                            }}
                          >
                            {detail?.sftpFileConfig?.repayFieldConfig?.map(
                              (v, i) => {
                                return (
                                  <p
                                    key={i}
                                    style={{
                                      display: 'flex',
                                      justifyContent: 'space-between',
                                    }}
                                  >
                                    <span>{v}</span>
                                    <span>
                                      <CheckCircleTwoTone twoToneColor="#52c41a" />
                                    </span>
                                  </p>
                                );
                              },
                            )}
                          </Card>
                        </Col>
                        <Col span={8}>
                          <h4
                            style={{
                              fontWeight: 500,
                              marginTop: 0,
                              marginButtom: 10,
                            }}
                          >
                            标准文件证据类型
                          </h4>
                          <Card
                            style={{
                              width: '90%',
                              height: '500px',
                              overflowY: 'scroll',
                            }}
                          >
                            {detail?.sftpFileConfig?.fileConfig.length > 0 ? (
                              <DirectoryTree
                                defaultExpandAll
                                selectable={false}
                                fieldNames={{ title: 'label', key: 'value' }}
                                treeData={detail?.sftpFileConfig?.fileConfig}
                              />
                            ) : null}
                          </Card>
                        </Col>
                      </Row>
                    );
                  },
                },
              ],
              actions: [
                {
                  type: 'reset',
                  label: '返回',
                  level: 'primary',
                  onClick: () => {
                    const route = getStorageKey('returnRoute');
                    history.push(route);
                  },
                },
              ],
            },
          ],
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default Config;
