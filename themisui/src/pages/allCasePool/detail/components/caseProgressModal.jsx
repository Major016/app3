/* eslint-disable  */
import { ExclamationCircleFilled } from '@ant-design/icons';
import {
  Button,
  Col,
  DatePicker,
  Form,
  Input,
  message,
  Modal,
  Row,
  Select,
  Table,
} from 'antd';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { v4 as uuidv4 } from 'uuid';

import PreviewModal from '@/components/pdfPreview';
import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { momentDate, momentFormat } from '@/utils/moment';

import {
  NUM,
  rembursementOptions,
  SAVEMONEY,
  statusOptions,
} from '../constant';
import {
  progressAdd,
  progressAttachView,
  progressEdit,
  progressNext,
} from '../service';
import FileModal from './fileModal';
import SearchSelect from './searchSelect';

const { confirm } = Modal;
const { TextArea } = Input;
const { Option } = Select;

// 新增案件进展
const CaseProgressModal = (props) => {
  const {
    detailInfo,
    isModalOpen,
    handleCancel,
    caseProgressList,
    caseProgressModalEditID,
    caseProgressModalType,
    caseProgressModalDetail,
  } = props;

  const checkAuth = useAuth();
  const [FILE_CASE_PROGRESS] = checkAuth([841]);

  const [messageApi, contextHolder] = message.useMessage();

  const [typeOption, setTypeOption] = useState([]);
  const [progressTypeChange, setProgressTypeChange] = useState('');
  const [progressTypeOptioins, progressTypeSetOptions] = useState([]);
  const [fileModalVisiable, setFileModalVisiable] = useState(false);
  const [fileList, setFileList] = useState([]);
  const [previewModalVisiable, setPreviewModalVisiable] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const [changeStatus, setChangeStatus] = useState('');
  const [sqtjStatus, setSqtjStatus] = useState('');
  const [sqtjHuankuanfangshi, setSqtjHuankuanfangshi] = useState('');
  const [szbqStatus, setSzbqStatus] = useState('');
  const [tqdjRembursementWay, setTqdjRembursementWay] = useState('');
  const [tqdjStatus, setTqdjStatus] = useState('');
  const [sfqrFqgzBusinessMode, setSfqrFqgzBusinessMode] = useState('');
  const [addModalForm] = Form.useForm();

  const formItemLayout = useMemo(() => {
    return {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 17 },
      },
    };
  }, []);

  const columns = useMemo(() => {
    return [
      {
        title: '文书类型',
        dataIndex: 'bizType',
        key: 'bizType',
      },
      {
        title: '附件名称',
        dataIndex: 'fileName',
        key: 'fileName',
      },
      {
        title: '创建人',
        dataIndex: 'createdBy',
        key: 'createdBy',
      },
      {
        title: '创建时间',
        dataIndex: 'createdAt',
        key: 'createdAt',
        render: (text, record) => (
          <>{record.createdAt !== undefined ? record.createdAt : '-'}</>
        ),
      },
      {
        title: '操作',
        dataIndex: 'operation',
        key: 'operation',
        render: (text, record) => (
          <>
            {FILE_CASE_PROGRESS ? (
              <Button
                key="look"
                type="link"
                onClick={() => {
                  handleClickPreviewModal(record);
                }}
              >
                查看
              </Button>
            ) : null}
          </>
        ),
      },
    ];
  }, []);

  useEffect(() => {
    if (previewModalVisiable) {
      document.oncontextmenu = () => {
        return false;
      };
    } else {
      document.oncontextmenu = () => {
        return true;
      };
    }
  }, [previewModalVisiable]);

  const modalTypeTitle = useMemo(() => {
    switch (caseProgressModalType) {
      case 'add':
        return '新增案件进展';
      case 'look':
        return '查看案件进展';
      case 'edit':
        return '编辑案件进展';
      default:
        return '';
    }
  }, [caseProgressModalType]);

  // 判断编辑的时候第一个禁用
  const isFirst = useMemo(() => {
    if (caseProgressModalType === 'edit') {
      return caseProgressList[0].id === caseProgressModalEditID;
    } else if (caseProgressModalType === 'look') {
      return false;
    } else {
      return true;
    }
  }, [caseProgressList, caseProgressModalEditID, caseProgressModalType]);

  const progressNextReq = useCallback(async (params) => {
    try {
      const res = await progressNext(params);
      if (res.code === HTTP_CODE.SUCCESS) {
        progressTypeSetOptions(res.data);
      }
    } catch (error) {
      console.log(error);
    }
  }, []);

  const handleClickPreviewModal = useCallback(async (record) => {
    if (record?.fileName?.toLowerCase().includes('.pdf')) {
      setPreviewUrl({
        url: `${location.origin}${CONTEXT_PATH}case/all/progress/attach/view?fileIdEn=${record.fileIdEn}`,
        httpHeaders: {
          'x-themis-token': localStorage.getItem('x-themis-token'),
          'x-themis-id': localStorage.getItem('x-themis-id'),
        },
      });
      setPreviewModalVisiable(true);
    } else {
      const res = await progressAttachView({ fileIdEn: record.fileIdEn });
      if (res.status === 200) {
        const imgType = record?.fileName.includes('.png')
          ? 'image/jpg'
          : 'image/png';
        const myBlob = new window.Blob([res.data], {
          type: imgType,
        });
        const qrUrl = window.URL.createObjectURL(myBlob);
        setPreviewUrl(qrUrl);
        setPreviewModalVisiable(true);
      }
    }
  }, []);

  const handleClickPreviewModalClose = useCallback(() => {
    setPreviewModalVisiable(false);
  }, []);

  const handleFileModalSubmit = useCallback(
    (obj) => {
      const list = JSON.parse(JSON.stringify(fileList));
      list.push(obj);
      setFileList(list);
    },
    [fileList],
  );

  const formValues = useMemo(() => {
    if (caseProgressModalType !== 'add') {
      const { progressType, progressContent } = caseProgressModalDetail;
      const JsonData = progressContent !== undefined ? progressContent : '{}';
      const values = JSON.parse(JsonData);
      setProgressTypeChange(progressType);
      switch (progressType) {
        case '仲裁司法确认/赋强公证':
        case '司法确认/赋强公证':
          setSfqrFqgzBusinessMode(values?.businessMode || '');
          return {
            ...values,
            progressType,
            confirmDate: momentFormat(values.confirmDate),
          };
        case '仲裁调解':
        case '诉前调解':
          setSqtjStatus(values?.sqtj_zhuangtai);
          setSqtjHuankuanfangshi(values?.sqtj_huankuanfangshi);
          return {
            ...values,
            progressType,
            sqtj_tiaojieDate: momentFormat(values.sqtj_tiaojieDate),
            sqtj_date: momentFormat(values.sqtj_date),
          };

        case '诉前保全':
          setChangeStatus(values?.sqbq_status);
          return {
            ...values,
            progressType,
            sqbq_rulingDate: momentFormat(values.sqbq_rulingDate),
            sqbq_freezeStartDate: momentFormat(values.sqbq_freezeStartDate),
            sqbq_freezeEndDate: momentFormat(values.sqbq_freezeEndDate),
          };

        case '诉中保全':
          setSzbqStatus(values.szbq_status);
          return {
            ...values,
            progressType,
            szbq_rulingDate: momentFormat(values.szbq_rulingDate),
            szbq_freezeStartDate: momentFormat(values.szbq_freezeStartDate),
            szbq_freezeEndDate: momentFormat(values.szbq_freezeEndDate),
          };
        case '仲裁材料准备':
        case '材料准备':
          return { progressType };

        case '申请仲裁':
        case '申请立案':
          return { progressType, ...values };
        case '仲裁立案':
        case '已立案':
          return {
            progressType,
            ...values,
            yla_date: momentFormat(values.yla_date),
          };

        case '裁中调解':
        case '庭前调解':
          setTqdjRembursementWay(values.tqdj_rembursementWay);
          setTqdjStatus(values.tqdj_status);
          return {
            progressType,
            ...values,
            tqdj_date: momentFormat(values.tqdj_date),
            tqdj_rembursementDate: momentFormat(values.tqdj_rembursementDate),
          };

        case '已开庭':
          return {
            progressType,
            ...values,
            ykt_startDate: momentFormat(values.ykt_startDate),
          };

        case '已出裁':
          return {
            progressType,
            ...values,
            tqdj_date: momentFormat(values.tqdj_date),
          };
        case '已判决':
          return {
            progressType,
            ...values,
            ypj_date: momentFormat(values.ypj_date),
          };

        case '仲裁执行':
          return {
            progressType,
            ...values,
            tqdj_date: momentFormat(values.tqdj_date),
          };
        case '已执行':
          return {
            progressType,
            ...values,
            yzx_zhixingriqi: momentFormat(values.yzx_zhixingriqi),
          };
        case '仲裁撤案':
        case '已撤诉':
          return {
            progressType,
            ...values,
          };
        case '仲裁结案':
        case '已结案':
          return {
            progressType,
            ...values,
          };
        default:
          return {};
      }
    }
  }, [caseProgressModalDetail, caseProgressModalType]);

  useEffect(() => {
    if (caseProgressModalType === 'add') {
      progressNextReq({ orderNo: detailInfo?.orderNo });
    } else {
      progressNextReq({
        orderNo: detailInfo?.orderNo,
        excludeProgressId: caseProgressModalEditID,
      });
    }
  }, [caseProgressModalType]);

  useEffect(() => {
    if (caseProgressModalType !== 'add') {
      const { attachContent, progressType } = caseProgressModalDetail;
      setFileList(attachContent || []);
      addModalForm.setFieldsValue(formValues);
      setTypeOption(mapTypeOptions(progressType));
    }
  }, [caseProgressModalDetail]);

  const clearData = useCallback((type) => {
    switch (type) {
      case '仲裁司法确认/赋强公证':
      case '司法确认/赋强公证':
        addModalForm.setFieldsValue({
          businessMode: '',
          certCode: '',
          confirmDate: '',
        });
        break;
      case '仲裁调解':
      case '诉前调解':
        addModalForm.setFieldsValue({
          sqtj_tiaojiejigou: '',
          sqtj_tiaojiehao: '',
          sqtj_tiaojieDate: '',
          sqtj_zhuangtai: '调解中',
          sqtj_huankuanfangshi: '',
          sqtj_date: '',
          sqtj_qishu: '',
          sqtj_shoucijine: '',
          sqtj_shoucihuankuanjine: '',
        });
        break;

      case '诉前保全':
        addModalForm.setFieldsValue({
          sqbq_courtInfo: '',
          sqbq_rulingDate: '',
          sqbq_warrantyNum: '',
          sqbq_status: '',
          sqbq_saveMoney: '',
          sqbq_freezeMoney: '',
          sqbq_freezeStartDate: '',
          sqbq_freezeEndDate: '',
        });
        break;

      case '诉中保全':
        addModalForm.setFieldsValue({
          szbq_rulingDate: '',
          szbq_warrantyNum: '',
          szbq_status: '',
          szbq_saveMoney: '',
          szbq_freezeMoney: '',
          szbq_freezeStartDate: '',
          szbq_freezeEndDate: '',
        });
        break;
      case '申请仲裁':
        addModalForm.setFieldsValue({
          sqla_courtInfo: '',
        });
        break;
      case '申请立案':
        addModalForm.setFieldsValue({
          sqla_courtInfo: '',
        });
        break;

      case '仲裁立案':
      case '已立案':
        addModalForm.setFieldsValue({
          yla_date: '',
          yla_num: '',
          yla_legalFare: '',
        });
        break;

      case '裁中调解':
      case '庭前调解':
        addModalForm.setFieldsValue({
          tqtj_tiaojiehao: '',
          tqdj_date: '',
          tqdj_status: '调解中',
          tqdj_rembursementWay: '',
          tqdj_rembursementDate: '',
          // tqdj_sfquequan: 'no',
          tqdj_qishu: '',
          tqdj_shoucihuankuanjine: '',
          tqdj_tiaojiemingxi: '',
        });
        break;

      case '已开庭':
        addModalForm.setFieldsValue({
          ykt_startDate: '',
          ykt_tingshenmingxi: '',
        });
        break;
      case '已出裁':
        addModalForm.setFieldsValue({
          tqtj_tiaojiehao: '',
          tqdj_date: '',
          tqdj_status: '',
          tqdj_detail: '',
        });
        break;
      case '已判决':
        addModalForm.setFieldsValue({
          ypj_pjsNum: '',
          ypj_date: '',
          ypj_panjuejieguo: '',
          ypj_mingxi: '',
        });
        break;
      case '仲裁执行':
        addModalForm.setFieldsValue({
          tqdj_date: '',
          tqdj_money: '',
          tqdj_status: '',
          tqdj_detail: '',
        });
        break;

      case '已执行':
        addModalForm.setFieldsValue({
          yzx_zhixingriqi: '',
          yzx_yihuakoujine: '',
          yzx_zhixingjieguo: '',
          yzx_zhixingmingxi: '',
        });
        break;
      case '仲裁撤案':
        addModalForm.setFieldsValue({
          tqdj_result: '',
        });
        break;
      case '已撤诉':
        addModalForm.setFieldsValue({
          ycs_chesuyuanyin: '',
        });
        break;
    }
  }, []);

  const handleProgressTypeChange = useCallback(
    (value) => {
      setProgressTypeChange(value);

      if (caseProgressModalType === 'edit') {
        confirm({
          title: '提示',
          icon: <ExclamationCircleFilled />,
          content: '若切换案件进展，历史数据将被清除！是否继续操作？',
          onOk() {
            setFileList([]);
            setTypeOption(mapTypeOptions(value));
            clearData(progressTypeChange);
          },
          onCancel() {
            setProgressTypeChange(caseProgressModalDetail.progressType);

            addModalForm.setFieldsValue({
              progressType: caseProgressModalDetail.progressType,
            });
          },
        });
      } else {
        setFileList([]);
        setTypeOption(mapTypeOptions(value));
      }
    },
    [caseProgressModalType, caseProgressModalDetail, progressTypeChange],
  );

  const handleStatusChange = useCallback((value) => {
    setChangeStatus(value);
    if (value !== '申请冻结中') {
      addModalForm.setFieldsValue({
        sqbq_freezeMoney: undefined,
        sqbq_freezeStartDate: '',
        sqbq_freezeEndDate: '',
      });
    }
  }, []);

  const handleSqtjStatus = useCallback((value) => {
    setSqtjStatus(value);
    if (!value) {
      setSqtjHuankuanfangshi('');
      addModalForm.setFieldsValue({
        sqtj_huankuanfangshi: undefined,
        sqtj_date: undefined,
        sqtj_qishu: undefined,
        sqtj_shoucijine: undefined,
      });
    }

    if (value !== '调解成功') {
      setSqtjHuankuanfangshi('');
      addModalForm.setFieldsValue({
        sqtj_huankuanfangshi: undefined,
      });
    }
  }, []);

  const handleSqtjHuankuanfangshi = useCallback((value) => {
    setSqtjHuankuanfangshi(value);
    if (!value) {
      addModalForm.setFieldsValue({
        sqtj_date: undefined,
        sqtj_qishu: undefined,
        sqtj_shoucijine: undefined,
        // tqdj_sfquequan: undefined,
      });
    }
    if (value !== '分期还款') {
      addModalForm.setFieldsValue({
        sqtj_qishu: undefined,
        sqtj_shoucijine: undefined,
      });
    }
  }, []);

  const handleSzbpStatusChange = useCallback((value) => {
    setSzbqStatus(value);
    if (value !== '申请冻结中') {
      addModalForm.setFieldsValue({
        szbq_freezeMoney: undefined,
        szbq_freezeStartDate: undefined,
        szbq_freezeEndDate: undefined,
      });
    }
  }, []);

  const handleChangeTqdjStatus = useCallback((value) => {
    setTqdjStatus(value);

    if (!value) {
      setTqdjRembursementWay('');
      addModalForm.setFieldsValue({
        tqdj_rembursementWay: undefined,
        tqdj_rembursementDate: undefined,
        // tqdj_sfquequan: undefined,
        tqdj_qishu: undefined,
        tqdj_shoucihuankuanjine: undefined,
      });
    }

    if (value !== '调解成功') {
      setTqdjRembursementWay('');
      addModalForm.setFieldsValue({
        tqdj_rembursementWay: '',
      });
    }
  }, []);

  const handleChangeTqdjRembursementWay = useCallback((value) => {
    setTqdjRembursementWay(value);
    if (!value) {
      addModalForm.setFieldsValue({
        tqdj_rembursementDate: undefined,
        // tqdj_sfquequan: undefined,
        tqdj_qishu: undefined,
        tqdj_shoucihuankuanjine: undefined,
      });
    }

    if (value !== '分期还款') {
      addModalForm.setFieldsValue({
        tqdj_qishu: undefined,
        tqdj_shoucihuankuanjine: undefined,
      });
    }
  }, []);

  const sfqrFqgzBusinessModeChange = useCallback((value) => {
    setSfqrFqgzBusinessMode(value);
    addModalForm.setFieldsValue({
      confirmDate: undefined,
    });
    const progressType = addModalForm.getFieldValue('progressType');
    setTypeOption(mapTypeOptions(progressType, value));
  }, []);

  const getFields = useCallback(() => {
    const type = addModalForm.getFieldValue('progressType');
    console.log(type === '仲裁立案', type, 'type');
    switch (type) {
      case '仲裁司法确认/赋强公证':
      case '司法确认/赋强公证':
        return (
          <>
            <Col span={8}>
              <Form.Item name="businessMode" label="业务模式">
                <Select
                  allowClear
                  onChange={sfqrFqgzBusinessModeChange}
                  placeholder="请选择"
                  options={[
                    {
                      label: '司法确认',
                      value: '司法确认',
                    },
                    {
                      label: '赋强公证',
                      value: '赋强公证',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="certCode" label="证书编号">
                <Input
                  allowClear
                  showCount
                  maxLength={50}
                  placeholder="请输入"
                />
              </Form.Item>
            </Col>

            {sfqrFqgzBusinessMode === '赋强公证' && (
              <Col span={8}>
                <Form.Item name="confirmDate" label="公证日期">
                  <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                </Form.Item>
              </Col>
            )}
            {sfqrFqgzBusinessMode === '司法确认' && (
              <Col span={8}>
                <Form.Item name="confirmDate" label="司法确认日期">
                  <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                </Form.Item>
              </Col>
            )}
          </>
        );
      case '诉前保全':
        return (
          <>
            <Col span={8}>
              <SearchSelect itemFormName={'sqbq_courtInfo'} />
            </Col>
            <Col span={8}>
              <Form.Item name="sqbq_rulingDate" label="裁定时间">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sqbq_warrantyNum" label="财保号">
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={50}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sqbq_status" label="状态">
                <Select
                  onChange={handleStatusChange}
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '申请保全中',
                      value: '申请保全中',
                    },
                    {
                      label: '申请冻结中',
                      value: '申请冻结中',
                    },
                    {
                      label: '申请失效',
                      value: '申请失效',
                    },
                    {
                      label: '冻结失败',
                      value: '冻结失败',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="sqbq_saveMoney"
                label="保全金额"
                rules={[
                  {
                    pattern: SAVEMONEY,
                    message: '请输入≥0正数，支持小数点后两位',
                  },
                ]}
              >
                <Input allowClear placeholder="请输入" />
              </Form.Item>
            </Col>
            {changeStatus === '申请冻结中' ? (
              <>
                <Col span={8}>
                  <Form.Item
                    name="sqbq_freezeMoney"
                    label="冻结金额"
                    rules={[
                      {
                        pattern: SAVEMONEY,
                        message: '请输入≥0正数，支持小数点后两位',
                      },
                    ]}
                  >
                    <Input allowClear placeholder="请输入" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="sqbq_freezeStartDate" label="冻结开始日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="sqbq_freezeEndDate" label="冻结失效日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
              </>
            ) : null}
          </>
        );

      case '诉中保全':
        return (
          <>
            <Col span={8}>
              <Form.Item name="szbq_rulingDate" label="裁定时间">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="szbq_warrantyNum" label="财保号">
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={50}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="szbq_status" label="状态">
                <Select
                  onChange={handleSzbpStatusChange}
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '申请保全中',
                      value: '申请保全中',
                    },
                    {
                      label: '申请冻结中',
                      value: '申请冻结中',
                    },
                    {
                      label: '申请失效',
                      value: '申请失效',
                    },
                    {
                      label: '冻结失败',
                      value: '冻结失败',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="szbq_saveMoney"
                label="保全金额"
                rules={[
                  {
                    pattern: SAVEMONEY,
                    message: '请输入≥0正数，支持小数点后两位',
                  },
                ]}
              >
                <Input allowClear placeholder="请输入" />
              </Form.Item>
            </Col>
            {szbqStatus === '申请冻结中' ? (
              <>
                <Col span={8}>
                  <Form.Item
                    name="szbq_freezeMoney"
                    label="冻结金额"
                    rules={[
                      {
                        pattern: SAVEMONEY,
                        message: '请输入≥0正数，支持小数点后两位',
                      },
                    ]}
                  >
                    <Input allowClear placeholder="请输入" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="szbq_freezeStartDate" label="冻结开始日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="szbq_freezeEndDate" label="冻结失效日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
              </>
            ) : null}
          </>
        );

      case '申请仲裁':
        return (
          <Col span={8}>
            <Form.Item name="sqla_courtInfo" label="仲裁委信息">
              <Input allowClear placeholder="请输入" showCount maxLength={50} />
            </Form.Item>
          </Col>
        );
      case '申请立案':
        return (
          <Col span={8}>
            <SearchSelect itemFormName={'sqla_courtInfo'} />
          </Col>
        );

      case '仲裁立案':
      case '已立案':
        return (
          <>
            <Col span={8}>
              <Form.Item name="yla_date" label="立案日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="yla_num"
                label={type === '仲裁立案' ? '仲裁立案号' : '立案号'}
              >
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={50}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="yla_legalFare"
                label={type === '仲裁立案' ? '仲裁费' : '诉讼费'}
                rules={[
                  {
                    pattern: SAVEMONEY,
                    message: '请输入≥0正数，支持小数点后两位',
                  },
                ]}
              >
                <Input allowClear placeholder="请输入" />
              </Form.Item>
            </Col>
          </>
        );
      case '裁中调解':
      case '庭前调解':
        return (
          <>
            <Col span={8}>
              <Form.Item name="tqtj_tiaojiehao" label="调解号">
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={50}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_date" label="调解日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_status" label="状态" initialValue="调解中">
                <Select
                  onChange={handleChangeTqdjStatus}
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '调解中',
                      value: '调解中',
                    },
                    {
                      label: '调解失败',
                      value: '调解失败',
                    },
                    {
                      label: '调解成功',
                      value: '调解成功',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            {tqdjStatus === '调解成功' ? (
              <Col span={8}>
                <Form.Item name="tqdj_rembursementWay" label="还款方式">
                  <Select
                    onChange={handleChangeTqdjRembursementWay}
                    allowClear
                    placeholder="请选择"
                    options={[
                      {
                        label: '一次性还款',
                        value: '一次性还款',
                      },
                      {
                        label: '分期还款',
                        value: '分期还款',
                      },
                    ]}
                  />
                </Form.Item>
              </Col>
            ) : null}
            {tqdjRembursementWay ? (
              <>
                <Col span={8}>
                  <Form.Item name="tqdj_rembursementDate" label="还款日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                {/* <Col span={8}>
                  <Form.Item
                    name="tqdj_sfquequan"
                    label="是否确权"
                    initialValue="no"
                  >
                    <Radio.Group>
                      <Radio value="yes">是</Radio>
                      <Radio value="no">否</Radio>
                    </Radio.Group>
                  </Form.Item>
                </Col> */}
                {tqdjRembursementWay === '分期还款' ? (
                  <>
                    <Col span={8}>
                      <Form.Item
                        name="tqdj_qishu"
                        label="期数"
                        rules={[
                          {
                            pattern: NUM,
                            message: '请输入>0正整数',
                          },
                        ]}
                      >
                        <Input allowClear placeholder="请输入" />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item
                        name="tqdj_shoucihuankuanjine"
                        label="首次还款金额"
                        rules={[
                          {
                            pattern: SAVEMONEY,
                            message: '请输入≥0正数，支持小数点后两位',
                          },
                        ]}
                      >
                        <Input allowClear placeholder="请输入" />
                      </Form.Item>
                    </Col>
                  </>
                ) : null}
              </>
            ) : null}

            <Col span={8}>
              <Form.Item name="tqdj_tiaojiemingxi" label="调解明细">
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '已开庭':
        return (
          <>
            <Col span={8}>
              <Form.Item name="ykt_startDate" label="开庭日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="ykt_tingshenmingxi" label="庭审明细">
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '已出裁':
        return (
          <>
            <Col span={8}>
              <Form.Item name="tqtj_tiaojiehao" label={'裁决书编号'}>
                <Input
                  allowClear
                  showCount
                  maxLength={50}
                  placeholder="请输入"
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_date" label={'裁决日期'}>
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_status" label={'裁决结果'}>
                <Select
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '胜诉',
                      value: '胜诉',
                    },
                    {
                      label: '败诉',
                      value: '败诉',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_detail" label={'裁决明细'}>
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '已判决':
        return (
          <>
            <Col span={8}>
              <Form.Item name="ypj_pjsNum" label={'判决书编号'}>
                <Input
                  allowClear
                  showCount
                  maxLength={50}
                  placeholder="请输入"
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="ypj_date" label={'判决日期'}>
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="ypj_panjuejieguo" label={'判决结果'}>
                <Select
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '胜诉',
                      value: '胜诉',
                    },
                    {
                      label: '败诉',
                      value: '败诉',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="ypj_mingxi" label={'判决明细'}>
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );

      case '仲裁执行':
        return (
          <>
            <Col span={8}>
              <Form.Item name="tqdj_date" label="执行日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="tqdj_money"
                label="已划扣金额"
                rules={[
                  {
                    pattern: SAVEMONEY,
                    message: '请输入≥0正数，支持小数点后两位',
                  },
                ]}
              >
                <Input allowClear placeholder="请输入" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_status" label="执行结果">
                <Select
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '已执行',
                      value: '已执行',
                    },
                    {
                      label: '未执行',
                      value: '未执行',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tqdj_detail" label="执行明细">
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '已执行':
        return (
          <>
            <Col span={8}>
              <Form.Item name="yzx_zhixingriqi" label="执行日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="yzx_yihuakoujine"
                label="已划扣金额"
                rules={[
                  {
                    pattern: SAVEMONEY,
                    message: '请输入≥0正数，支持小数点后两位',
                  },
                ]}
              >
                <Input allowClear placeholder="请输入" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="yzx_zhixingjieguo" label="执行结果">
                <Select
                  allowClear
                  placeholder="请选择"
                  options={[
                    {
                      label: '已执行',
                      value: '已执行',
                    },
                    {
                      label: '未执行',
                      value: '未执行',
                    },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="yzx_zhixingmingxi" label="执行明细">
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '仲裁撤案':
        return (
          <>
            <Col span={8}>
              <Form.Item name="tqdj_result" label={'撤案原因'}>
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '已撤诉':
        return (
          <>
            <Col span={8}>
              <Form.Item name="ycs_chesuyuanyin" label={'撤诉原因'}>
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );
      case '仲裁结案':
      case '已结案':
        return null;
      case '仲裁调解':
      case '诉前调解':
        return (
          <>
            <Col span={8}>
              <Form.Item name="sqtj_tiaojiejigou" label="调解机构">
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={100}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sqtj_tiaojiehao" label="调解号">
                <Input
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={50}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sqtj_tiaojieDate" label="调解日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="sqtj_zhuangtai"
                initialValue="调解中"
                label="状态"
              >
                <Select
                  allowClear
                  placeholder="请选择"
                  onChange={handleSqtjStatus}
                  options={statusOptions}
                />
              </Form.Item>
            </Col>
            {sqtjStatus === '调解成功' ? (
              <Col span={8}>
                <Form.Item name="sqtj_huankuanfangshi" label="还款方式">
                  <Select
                    allowClear
                    placeholder="请选择"
                    onChange={handleSqtjHuankuanfangshi}
                    options={rembursementOptions}
                  />
                </Form.Item>
              </Col>
            ) : null}
            {sqtjHuankuanfangshi ? (
              <>
                <Col span={8}>
                  <Form.Item name="sqtj_date" label="还款日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                {sqtjHuankuanfangshi === '分期还款' ? (
                  <>
                    <Col span={8}>
                      <Form.Item
                        name="sqtj_qishu"
                        label="期数"
                        rules={[
                          {
                            pattern: NUM,
                            message: '请输入>0正整数',
                          },
                        ]}
                      >
                        <Input allowClear placeholder="请输入" />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item
                        name="sqtj_shoucijine"
                        label="首次还款金额"
                        rules={[
                          {
                            pattern: SAVEMONEY,
                            message: '请输入≥0正数，支持小数点后两位',
                          },
                        ]}
                      >
                        <Input allowClear placeholder="请输入" />
                      </Form.Item>
                    </Col>
                  </>
                ) : null}

                {/* <Col span={8}>
                  <Form.Item
                    name="sqtj_sfquequan"
                    initialValue="no"
                    label="是否确权"
                  >
                    <Radio.Group>
                      <Radio value="yes">是</Radio>
                      <Radio value="no">否</Radio>
                    </Radio.Group>
                  </Form.Item>
                </Col> */}
              </>
            ) : null}
            <Col span={8}>
              <Form.Item name="sqtj_shoucihuankuanjine" label="调解明细">
                <TextArea
                  rows={4}
                  allowClear
                  placeholder="请输入"
                  showCount
                  maxLength={1000}
                />
              </Form.Item>
            </Col>
          </>
        );

      case '仲裁材料准备':
      case '材料准备':
        return null;

      default:
        return null;
    }
  }, [
    changeStatus,
    sqtjStatus,
    sqtjHuankuanfangshi,
    szbqStatus,
    tqdjStatus,
    tqdjRembursementWay,
    sfqrFqgzBusinessMode,
  ]);

  const mapTypeOptions = useCallback(
    (value, businessMode) => {
      switch (value) {
        case '仲裁司法确认/赋强公证':
        case '司法确认/赋强公证': {
          if ((businessMode || sfqrFqgzBusinessMode) === '赋强公证') {
            return [{ label: '公证书', value: '公证书' }];
          }
          if ((businessMode || sfqrFqgzBusinessMode) === '司法确认') {
            return [
              { label: '司法确认申请书', value: '司法确认申请书' },
              { label: '司法确认裁定书', value: '司法确认裁定书' },
            ];
          }
          return [];
        }
        case '诉前保全':
          return [{ label: '保全裁定书', value: '保全裁定书' }];
        case '仲裁调解':
        case '诉前调解':
          return [{ label: '调解书', value: '调解书' }];
        case '仲裁材料准备':
          return [{ label: '仲裁申请书', value: '仲裁申请书' }];
        case '材料准备':
          return [{ label: '诉讼申请书', value: '诉讼申请书' }];
        case '仲裁立案':
          return [
            { label: '预缴仲裁费用通知书', value: '预缴仲裁费用通知书' },
            { label: '缴费回单', value: '缴费回单' },
          ];
        case '已立案':
          return [
            { label: '受理通知书', value: '受理通知书' },
            {
              label: '诉讼费缴纳通知书',
              value: '诉讼费缴纳通知书',
            },
            {
              label: '送达地址确认书',
              value: '送达地址确认书',
            },
            {
              label: '收据',
              value: '收据',
            },
          ];
        case '诉中保全':
          return [
            {
              label: '保全裁定书',
              value: '保全裁定书',
            },
          ];
        case '裁中调解':
        case '庭前调解':
          return [
            {
              label: '调解书',
              value: '调解书',
            },
          ];

        case '已出裁':
          return [{ label: '裁决书', value: '裁决书' }];
        case '已判决':
          return [
            {
              label: '判决书',
              value: '判决书',
            },
          ];
        case '仲裁执行':
          return [
            {
              label: '立案通知书',
              value: '立案通知书',
            },
          ];
        case '已执行':
          return [
            {
              label: '执行裁定书',
              value: '执行裁定书',
            },
          ];
        case '仲裁撤案':
          return [
            {
              label: '撤案申请书',
              value: '撤案申请书',
            },
          ];
        case '已撤诉':
          return [
            {
              label: '撤诉裁定书',
              value: '撤诉裁定书',
            },
          ];
        case '仲裁结案':
        case '已结案':
          return [
            {
              label: '执行结案书',
              value: '执行结案书',
            },
          ];
        default:
          return [];
      }
    },
    [sfqrFqgzBusinessMode],
  );

  const mapTypeParams = useCallback(
    (type) => {
      switch (type) {
        case '仲裁司法确认/赋强公证':
        case '司法确认/赋强公证': {
          const values = addModalForm.getFieldsValue([
            'businessMode',
            'certCode',
            'confirmDate',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: JSON.stringify({
              ...values,
              confirmDate: momentDate(values.confirmDate),
            }),
            attachContent: fileList,
          };
        }

        case '仲裁调解':
        case '诉前调解': {
          const values = addModalForm.getFieldsValue([
            'sqtj_tiaojiejigou',
            'sqtj_tiaojiehao',
            'sqtj_tiaojieDate',
            'sqtj_zhuangtai',
            'sqtj_huankuanfangshi',
            'sqtj_date',
            'sqtj_qishu',
            'sqtj_shoucijine',
            // 'sqtj_sfquequan',
            'sqtj_shoucihuankuanjine',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: JSON.stringify({
              ...values,
              // sqtj_sfquequan: values?.sqtj_huankuanfangshi
              //   ? values?.sqtj_sfquequan
              //   : undefined,
              sqtj_date: momentDate(values.sqtj_date),
              sqtj_tiaojieDate: momentDate(values.sqtj_tiaojieDate),
            }),
            attachContent: fileList,
          };
        }

        case '诉前保全': {
          const values = addModalForm.getFieldsValue([
            'sqbq_courtInfo',
            'sqbq_rulingDate',
            'sqbq_warrantyNum',
            'sqbq_status',
            'sqbq_saveMoney',
            'sqbq_freezeMoney',
            'sqbq_freezeStartDate',
            'sqbq_freezeEndDate',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: JSON.stringify({
              ...values,
              sqbq_rulingDate: momentDate(values.sqbq_rulingDate),
              sqbq_freezeStartDate: momentDate(values.sqbq_freezeStartDate),
              sqbq_freezeEndDate: momentDate(values.sqbq_freezeEndDate),
            }),
            attachContent: fileList,
          };
        }

        case '诉中保全': {
          const values = addModalForm.getFieldsValue([
            'szbq_rulingDate',
            'szbq_warrantyNum',
            'szbq_status',
            'szbq_saveMoney',
            'szbq_freezeMoney',
            'szbq_freezeStartDate',
            'szbq_freezeEndDate',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: JSON.stringify({
              ...values,
              szbq_rulingDate: momentDate(values.szbq_rulingDate),
              szbq_freezeStartDate: momentDate(values.szbq_freezeStartDate),
              szbq_freezeEndDate: momentDate(values.szbq_freezeEndDate),
            }),
            attachContent: fileList,
          };
        }

        case '仲裁材料准备':
        case '材料准备': {
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
          };
        }

        case '申请仲裁': {
          const values = addModalForm.getFieldsValue(['sqla_courtInfo']);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: { ...values },
          };
        }
        case '申请立案': {
          const values = addModalForm.getFieldsValue(['sqla_courtInfo']);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            progressContent: { ...values },
          };
        }

        case '仲裁立案':
        case '已立案': {
          const values = addModalForm.getFieldsValue([
            'yla_date',
            'yla_num',
            'yla_legalFare',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              yla_date: momentDate(values.yla_date),
            },
          };
        }

        case '裁中调解':
        case '庭前调解': {
          const values = addModalForm.getFieldsValue([
            'tqtj_tiaojiehao',
            'tqdj_date',
            'tqdj_status',
            'tqdj_rembursementWay',
            'tqdj_rembursementDate',
            // 'tqdj_sfquequan',
            'tqdj_qishu',
            'tqdj_shoucihuankuanjine',
            'tqdj_tiaojiemingxi',
          ]);

          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              // tqdj_sfquequan: values?.tqdj_rembursementWay
              //   ? values?.tqdj_sfquequan
              //   : undefined,
              tqdj_date: momentDate(values.tqdj_date),
              tqdj_rembursementDate: momentDate(values.tqdj_rembursementDate),
            },
          };
        }

        case '已开庭': {
          const values = addModalForm.getFieldsValue([
            'ykt_startDate',
            'ykt_tingshenmingxi',
          ]);
          return {
            ...values,
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              ykt_startDate: momentDate(values.ykt_startDate),
            },
          };
        }

        case '已出裁': {
          const values = addModalForm.getFieldsValue([
            'tqtj_tiaojiehao',
            'tqdj_date',
            'tqdj_status',
            'tqdj_detail',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              tqdj_date: momentDate(values.tqdj_date),
            },
          };
        }
        case '已判决': {
          const values = addModalForm.getFieldsValue([
            'ypj_pjsNum',
            'ypj_date',
            'ypj_panjuejieguo',
            'ypj_mingxi',
          ]);
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              ypj_date: momentDate(values.ypj_date),
            },
          };
        }

        case '仲裁执行': {
          const values = addModalForm.getFieldsValue([
            'tqdj_date',
            'tqdj_money',
            'tqdj_status',
            'tqdj_detail',
          ]);
          console.log(values, 'values');
          return {
            ...values,
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              tqdj_date: momentDate(values.tqdj_date),
            },
          };
        }
        case '已执行': {
          const values = addModalForm.getFieldsValue([
            'yzx_zhixingriqi',
            'yzx_yihuakoujine',
            'yzx_zhixingjieguo',
            'yzx_zhixingmingxi',
          ]);
          return {
            ...values,
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
              yzx_zhixingriqi: momentDate(values.yzx_zhixingriqi),
            },
          };
        }

        case '仲裁撤案': {
          const values = addModalForm.getFieldsValue(['tqdj_result']);
          return {
            ...values,
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
            },
          };
        }

        case '已撤诉': {
          const values = addModalForm.getFieldsValue(['ycs_chesuyuanyin']);
          return {
            ...values,
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
            progressContent: {
              ...values,
            },
          };
        }

        case '仲裁结案':
        case '已结案':
          return {
            orderNo: detailInfo?.orderNo,
            progressType: type,
            attachContent: fileList,
          };

        default:
          return {};
      }
    },
    [addModalForm, detailInfo, fileList],
  );

  const handleModalFinish = useCallback(async () => {
    try {
      const values = await addModalForm.validateFields();
      if (values) {
        const progressType = addModalForm.getFieldValue('progressType');
        const params = mapTypeParams(progressType);
        const res =
          caseProgressModalType === 'edit'
            ? await progressEdit({ ...params, id: caseProgressModalEditID })
            : await progressAdd(params);

        if (res.code === HTTP_CODE.SUCCESS) {
          message.success(res.message);

          handleCancel(uuidv4());
        }
      }
    } catch (error) {
      if (error.message) {
        messageApi.error(error.message);
      }
    }
  }, [fileList, caseProgressModalEditID, caseProgressModalType]);

  const handleClickModal = useCallback(() => {
    setFileModalVisiable(true);
  }, []);

  const handleFileModalCancel = useCallback(() => {
    setFileModalVisiable(false);
  }, []);

  const modalFooter = useMemo(() => {
    return caseProgressModalType === 'look'
      ? [
          <Button
            key="back"
            onClick={() => {
              handleCancel(uuidv4());
            }}
          >
            返回
          </Button>,
        ]
      : [
          <Button
            key="back"
            onClick={() => {
              handleCancel(uuidv4());
            }}
          >
            取消
          </Button>,
          <Button key="submit" type="primary" onClick={handleModalFinish}>
            确认
          </Button>,
        ];
  }, [fileList, caseProgressModalType, caseProgressModalEditID]);

  return (
    <>
      {contextHolder}
      <Modal
        maskClosable={false}
        width={1100}
        title={modalTypeTitle}
        open={isModalOpen}
        footer={modalFooter}
      >
        <Form
          form={addModalForm}
          {...formItemLayout}
          disabled={caseProgressModalType === 'look'}
          name="advanced_search"
        >
          <Row gutter={24}>
            <Col span={8}>
              <Form.Item
                name="progressType"
                label="案件进展"
                rules={[{ required: true, message: '请选择' }]}
              >
                <Select
                  disabled={!isFirst}
                  allowClear
                  placeholder="请选择"
                  onChange={handleProgressTypeChange}
                >
                  {progressTypeOptioins.map((item, index) => {
                    return <Option value={item} label={item} key={index} />;
                  })}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={24}>{getFields()}</Row>
          {progressTypeChange &&
          !['申请立案', '申请仲裁', '已开庭'].includes(progressTypeChange) ? (
            <Row gutter={24}>
              <Col span={8}>
                <Form.Item name="file" label="附件">
                  <Button type="primary" onClick={handleClickModal}>
                    上传
                  </Button>
                </Form.Item>
              </Col>
            </Row>
          ) : null}
        </Form>
        {progressTypeChange &&
        !['申请立案', '申请仲裁', '已开庭'].includes(progressTypeChange) ? (
          <Table
            rowKey="fileName"
            bordered
            columns={columns}
            dataSource={fileList}
            pagination={false}
            scroll={{ y: 500 }}
          />
        ) : null}
      </Modal>
      {fileModalVisiable ? (
        <FileModal
          fileModalVisiable={fileModalVisiable}
          handleFileModalCancel={handleFileModalCancel}
          handleFileModalSubmit={handleFileModalSubmit}
          typeOption={typeOption}
        />
      ) : null}
      <PreviewModal
        previewUrl={previewUrl}
        previewModalVisiable={previewModalVisiable}
        handleClickModalClose={handleClickPreviewModalClose}
      />
    </>
  );
};
export default CaseProgressModal;
