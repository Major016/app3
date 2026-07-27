export const isDetailPage = (pathname) => {
  const isWaitCasePool = pathname.includes('/case-manage/wait-case-pool/');
  if (isWaitCasePool) {
    return [
      { title: '案件管理' },
      { title: '待分配案件池' },
      { title: '案件详情' },
    ];
  }
  const isMyCasePool = pathname.includes('/case-manage/my-case-pool/');
  if (isMyCasePool) {
    return [
      { title: '案件管理' },
      { title: '我的案件池' },
      { title: '案件详情' },
    ];
  }
  const isAllCasePool = pathname.includes('/case-manage/all-case-pool/');
  if (isAllCasePool) {
    return [
      { title: '案件管理' },
      { title: '全部案件池' },
      { title: '案件详情' },
    ];
  }
  const isEditDetail = pathname.includes('/law-company-manage-edit/');
  if (isEditDetail) {
    return [
      { title: '综合管理' },
      { title: '法诉公司管理' },
      { title: '编辑' },
    ];
  }
  const isConfigDetail = pathname.includes('/law-company-manage-config/');
  if (isConfigDetail) {
    return [
      { title: '综合管理' },
      { title: '法诉公司管理' },
      { title: '查看配置' },
    ];
  }

  const isAssetWaitCasePool = pathname.includes(
    '/asset-case-manage/wait-case-pool/',
  );
  if (isAssetWaitCasePool) {
    return [
      { title: '资处案件管理' },
      { title: '待出让案件池' },
      { title: '案件详情' },
    ];
  }

  const isAssetMyCasePool = pathname.includes(
    '/asset-case-manage/my-case-pool/',
  );
  if (isAssetMyCasePool) {
    return [
      { title: '资处案件管理' },
      { title: '我的案件池' },
      { title: '案件详情' },
    ];
  }

  const isAssetAllCasePool = pathname.includes(
    '/asset-case-manage/all-case-pool/',
  );
  if (isAssetAllCasePool) {
    return [
      { title: '资处案件管理' },
      { title: '全部案件池' },
      { title: '案件详情' },
    ];
  }
};
