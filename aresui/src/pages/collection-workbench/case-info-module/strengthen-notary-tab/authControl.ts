export const authControl = type => {
  switch (type) {
    // 电催-个人
    case "0":
    case "9":
      return {
        applyNotary: 251560010165,
        signProgress: 251560010176,
        rembursement: 251560010187,
        execution: 251560010198,
        materials: 251560010209,
        fileLook: 251560010220,
        lookDetail: 251560010256
      };
    // 电催-团队
    case "1":
      return {
        applyNotary: 251560010164,
        signProgress: 251560010175,
        rembursement: 251560010186,
        execution: 251560010197,
        materials: 251560010208,
        fileLook: 251560010219,
        lookDetail: 251560010255
      };
    // 委外-个人
    case "2":
      return {
        applyNotary: 251560010162,
        signProgress: 251560010173,
        rembursement: 251560010184,
        execution: 251560010195,
        materials: 251560010206,
        fileLook: 251560010217,
        lookDetail: 251560010253
      };
    // 委外-团队
    case "3":
      return {
        applyNotary: 251560010163,
        signProgress: 251560010174,
        rembursement: 251560010185,
        execution: 251560010196,
        materials: 251560010207,
        fileLook: 251560010218,
        lookDetail: 251560010254
      };
    // 综合管理-综合查询
    case "4":
      return {
        applyNotary: 251560010161,
        signProgress: 251560010172,
        rembursement: 251560010183,
        execution: 251560010194,
        materials: 251560010205,
        fileLook: 251560010216,
        lookDetail: 251560010252
      };
    //电催作业-出催案件池
    case "6":
      return {
        applyNotary: 251560010169,
        signProgress: 251560010180,
        rembursement: 251560010191,
        execution: 251560010202,
        materials: 251560010213,
        fileLook: 251560010224,
        lookDetail: 251560010260
      };
    // 电催作业-全部案件池
    case "7":
      return {
        applyNotary: 251560010168,
        signProgress: 251560010179,
        rembursement: 251560010190,
        execution: 251560010201,
        materials: 251560010212,
        fileLook: 251560010223,
        lookDetail: 251560010259
      };
    // 委外管理-委外客户列表
    case "10":
      return {
        applyNotary: 251560010166,
        signProgress: 251560010177,
        rembursement: 251560010188,
        execution: 251560010199,
        materials: 251560010210,
        fileLook: 251560010221,
        lookDetail: 251560010257
      };
    // 委外管理-委外待分配池
    case "11":
      return {
        applyNotary: 251560010167,
        signProgress: 251560010178,
        rembursement: 251560010189,
        execution: 251560010200,
        materials: 251560010211,
        fileLook: 251560010222,
        lookDetail: 251560010258
      };
    // 呼入处理-进线列表
    case "INLETWIRE":
      return {
        applyNotary: 251560010171,
        signProgress: 251560010182,
        rembursement: 251560010193,
        execution: 251560010204,
        materials: 251560010215,
        fileLook: 251560010226,
        lookDetail: 251560010261
      };
    default:
      return {
        applyNotary: -999999,
        signProgress: -999999,
        rembursement: -999999,
        execution: -999999,
        materials: -999999,
        fileLook: -999999,
        lookDetail: -999999
      };
  }
};
