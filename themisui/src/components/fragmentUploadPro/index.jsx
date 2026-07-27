import {
  DeleteOutlined,
  DownloadOutlined,
  LoadingOutlined,
  PaperClipOutlined,
  UploadOutlined,
} from '@ant-design/icons';
import { Button, message, Tooltip, Upload } from 'antd';
import cls from 'classnames';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { v4 as uuidv4 } from 'uuid';

import { HTTP_CODE } from '@/constant/httpCode';
import { filePartUpload } from '@/services/fragmentUploadPro';

import styles from './index.less';

const LIMIT_FILE_SIZE = 200 * 1024 * 1024;

const FragmentUploadPro = (props) => {
  const {
    limitSize = LIMIT_FILE_SIZE,
    limitCount,
    acceptType = [],
    multiple = true,
    isDownload,
    handleloading,
    handleClickDownload,
    value = [],
    onChange,
    formatValue,
    maxCount = false,
  } = props;

  const [uploading, setUploading] = useState(false);
  const [filesList, setFilesList] = useState(value);

  useEffect(() => {
    if (value?.length > 0) {
      setFilesList(value);
    }
  }, []);

  useEffect(() => {
    handleloading?.(uploading);
  }, [uploading]);

  const beforeUpload = (info) => {
    const fileName = info.name.substring(info.name.lastIndexOf('.'));
    const transitionFileName = fileName?.toLowerCase();

    if (!acceptType.includes(transitionFileName)) {
      message.error('文件类型错误，请重新上传');
      return false;
    }

    const isLt200M = info.size < limitSize;
    if (!isLt200M) {
      message.error('文件大小不能超过200MB!');
      return false;
    }
  };

  const handleChange = useCallback((info) => {
    setFilesList(info?.fileList);

    let newValue = { ...value, fileList: info?.fileList };
    newValue = formatValue ? formatValue(newValue) : newValue;
    onChange?.(newValue);
    if (info.file.status === 'uploading') {
      setUploading(true);
    } else {
      setUploading(false);
    }
  }, []);

  const sliceFileChunk = useCallback((file) => {
    const fileList = [];
    for (let i = 0; i < file.size; i += 5 * 1024 * 1024) {
      const endSize =
        i + 5 * 1024 * 1024 > file.size ? file.size : i + 5 * 1024 * 1024;
      const curFile = file.slice(i, endSize > file.size ? file.size : endSize);
      fileList.push(curFile);
    }
    return fileList;
  }, []);

  const uploadChunkFile = async (
    curChunkIndex,
    fileId,
    chunkFileList,
    totalSize,
    fileName,
    onSuccess,
    onError,
  ) => {
    const chunkFile = chunkFileList[curChunkIndex - 1];
    const formData = new FormData();
    formData.append('fileTmpId', fileId);
    formData.append('file', chunkFile);
    formData.append('fileName', fileName);
    formData.append('totalPart', String(chunkFileList.length));
    formData.append('currentPart', String(curChunkIndex));

    try {
      const res = await filePartUpload(formData);

      if (curChunkIndex < chunkFileList.length) {
        uploadChunkFile(
          ++curChunkIndex,
          fileId,
          chunkFileList,
          totalSize,
          fileName,
          onSuccess,
          onError,
        );
      }

      if (
        curChunkIndex === chunkFileList.length &&
        res.code === HTTP_CODE.SUCCESS &&
        res.data
      ) {
        onSuccess(res);
      }
    } catch (error) {
      onError(error);
    }
  };

  const customRequest = async ({
    data,
    file,
    filename,
    onSuccess,
    onError,
  }) => {
    const { size, name } = file;
    const formData = new FormData();
    if (data) {
      Object.keys(data).forEach((keyData) => {
        formData.append(keyData, data[keyData]);
      });
    }
    formData.append(filename, file);
    const fileId = uuidv4();
    const chunkFileList = sliceFileChunk(file);
    uploadChunkFile(1, fileId, chunkFileList, size, name, onSuccess, onError);
  };

  const itemRender = useCallback(
    (originNode, file, fileList, actions) => {
      return (
        <div className={styles.fileBox}>
          {file.status === 'uploading' ? (
            <>
              <LoadingOutlined />
              <Tooltip placement="top" title={file.name}>
                <span className={styles.fileName}>{file.name}</span>
              </Tooltip>
            </>
          ) : null}
          {file.status === 'done' ? (
            <>
              <PaperClipOutlined />
              <Tooltip placement="top" title={file.name}>
                <span className={cls(styles.done, styles.fileName)}>
                  {file.name}
                </span>
              </Tooltip>
              <div>
                {console.log('isDownload', isDownload)}
                {isDownload ? (
                  <DownloadOutlined
                    className={cls(styles.icon)}
                    onClick={() => {
                      handleClickDownload(file?.response?.data);
                    }}
                  />
                ) : null}

                <DeleteOutlined
                  className={cls(styles.icon)}
                  onClick={() => {
                    actions.remove();
                  }}
                />
              </div>
            </>
          ) : null}
          {file.status === 'error' ? (
            <>
              <PaperClipOutlined className={styles.err} />
              <Tooltip placement="top" title={file?.error?.message}>
                <span className={cls(styles.fileName, styles.err)}>
                  {file.name}
                </span>
              </Tooltip>

              <DeleteOutlined
                className={cls(styles.err, styles.icon)}
                onClick={() => {
                  actions.remove();
                }}
              />
            </>
          ) : null}
        </div>
      );
    },
    [uploading],
  );

  const successCount = useMemo(() => {
    return filesList?.filter((item) => item.status === 'done').length;
  }, [filesList]);

  const limitDisabled = limitCount ? successCount >= limitCount : false;

  return (
    <Upload
      name="file"
      maxCount={maxCount}
      accept={acceptType}
      multiple={multiple}
      fileList={filesList}
      beforeUpload={beforeUpload}
      onChange={handleChange}
      customRequest={customRequest}
      itemRender={itemRender}
    >
      <Button
        disabled={uploading || limitDisabled}
        loading={uploading}
        icon={<UploadOutlined />}
      >
        {uploading ? '上传中' : '选择文件'}
      </Button>
    </Upload>
  );
};

export default FragmentUploadPro;
