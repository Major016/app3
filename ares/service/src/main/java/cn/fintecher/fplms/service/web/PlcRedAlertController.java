package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.PlcRedModel;
import cn.fintecher.fplms.service.model.request.AddRedAlertRequest;
import cn.fintecher.fplms.service.model.request.DelRedAlertRequest;
import cn.fintecher.fplms.service.model.request.ModelRedAlertRequest;
import cn.fintecher.fplms.service.model.response.RedAlertResponse;
import cn.fintecher.fplms.service.service.PlcRedAlertService;
import cn.fintecher.fplms.service.utils.CheckVerifyUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * @Author tzl
 * @Date 2021/6/23 16:37
 * @Desc
 */
@RestController
@RequestMapping("/api/PlcRedAlertController")
@Api(value = "红警名单相关接口")
public class PlcRedAlertController {

    @Autowired
    private PlcRedAlertService plcRedAlertService;

    private static final String XLS = "xls";
    private static final String XLSK = "xlsx";


    @ApiOperation(value = "红警查询", notes = "红警查询")
    @GetMapping(value = "/listRedalert")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<RedAlertResponse>> listRedalert(@RequestParam (value = "contValue", required = false) String  contValue,
                                                               @RequestParam(value  = "unitName", required = false) String  unitName,
                                                               @RequestParam(value  = "agilityType", required = false) String  agilityType,
                                                               @RequestParam(value  = "fromSource", required = false) String  fromSource,
                                                               @ApiIgnore Pageable pageable) {

        Page<RedAlertResponse> redAlertResponses = plcRedAlertService.listRedalert(contValue,unitName,agilityType,fromSource, pageable);
        return ResponseEntity.ok().body(redAlertResponses);
    }


    @ApiOperation(value = "红警名单添加", notes = "红警名单添加")
    @PutMapping(value = "/saveRedAlert")
    public ResponseEntity<Void> saveRedAlert(@Validated @RequestBody AddRedAlertRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        plcRedAlertService.saveRedAlert(request, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "红警名单修改", notes = "红警名单修改")
    @PutMapping(value = "/modelRedAlert")
    public ResponseEntity<Void> modelRedAlert(@Validated @RequestBody ModelRedAlertRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        plcRedAlertService.modelRedAlert(request, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "红警名单删除", notes = "红警名单删除")
    @PutMapping(value = "/delredAlert")
    public ResponseEntity<Void> delredAlert(@RequestBody DelRedAlertRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        plcRedAlertService.delredAlert(request, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "红警数据批量导入")
    @PostMapping(value = "/Import")
    public ResponseEntity<Map<String,Object>> importRed(@RequestParam("file") MultipartFile multipartFile, @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        List<PlcRedModel> plcRedModels = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        Workbook workbook = null;
        String fileName = multipartFile.getOriginalFilename();
        if(fileName.endsWith(XLS)) {
            //2003
            try {
                workbook = new HSSFWorkbook(multipartFile.getInputStream());
            } catch (Exception e) {
                e.printStackTrace( );
            }

        }else if(fileName.endsWith(XLSK)) {
            try {
                //2007
                workbook = new XSSFWorkbook(multipartFile.getInputStream());
            } catch (Exception e) {
                e.printStackTrace( );
            }
        }else {
            throw new CjjClientException(ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_NONSUPPORT_CODE, ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_NONSUPPORT_MSG);
        }
        Sheet sheet = workbook.getSheet("Sheet1");
        //指定行数。一共多少+
        int rows = sheet.getLastRowNum();

        if(rows==0) {
            throw new CjjClientException(ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_EMPTY_CODE, ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_EMPTY_MSG);
        }

        for (int i = 2; i < rows+1; i++) {
            //读取左上端单元格
            Row row = sheet.getRow(i);
            if (i>20003){
                throw new CjjClientException(ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_DATA_MAX_CODE, ErrorResponseConstant.CALL_OUT_RED_ALERT_FILE_DATA_MAX_MSG);
            }
            //行不为空
            if(row != null) {
                //读取cell
                PlcRedModel tblFixChange = new PlcRedModel();
                //电话号码
                String contValue = getCellValue(row.getCell(0));

                tblFixChange.setContValue(contValue);
                //单位名称
                String unitName = getCellValue(row.getCell(1));

                tblFixChange.setUnitName(unitName);


                //敏感类型
                String agilityType = getCellValue(row.getCell(2));
                tblFixChange.setAgilityType(agilityType);

                if(Objects.isNull(contValue)||"".equals(contValue)&&Objects.isNull(unitName)||"".equals(unitName)){
                    break;
                }
                if ( !CheckVerifyUtils.isChinaPhoneLegal(contValue)){
                    text.append("第");
                    text.append(i+1);
                    text.append("行号码格式错误");
                    text.append("￥");
                }
                if (Objects.isNull(unitName)||"".equals(unitName)){
                    text.append("第");
                    text.append(i+1);
                    text.append("行单位名称为空");
                    text.append("￥");
                }
                //数据来源
                String fromSource = getCellValue(row.getCell(3));
                tblFixChange.setFromSource(fromSource);
                //把实数据放入集合里
                plcRedModels.add(tblFixChange);
            }
        }
        Map<String,Object> map = new HashMap<>();
        if (text.length() > 0){
            map.put("data",text);
            return ResponseEntity.ok().body(map);
        }else {
            plcRedAlertService.addolad(plcRedModels,userModel);
            map.put("msg","succeed");
            return ResponseEntity.ok().body(map);
        }

    }


    //获取Cell内容
    private String getCellValue(Cell cell) {
        String value = "";
        if(cell != null) {
            //以下是判断数据的类型
            switch (cell.getCellType()) {
                case NUMERIC://数字
                    value = cell.getNumericCellValue() + "";
                    if(HSSFDateUtil.isCellDateFormatted(cell)) {
                        Date date = cell.getDateCellValue();
                        if(date != null) {
                            value = new SimpleDateFormat("yyyy-MM-dd").format(date);
                        }else {
                            value = "";
                        }
                    }else {
                        value = new DecimalFormat("0").format(cell.getNumericCellValue());
                    }
                    break;
                case STRING: //字符串
                    value = cell.getStringCellValue();
                    break;
                case BOOLEAN: //boolean
                    value = cell.getBooleanCellValue() + "";
                    break;
                case FORMULA: //公式
                    value = cell.getCellFormula() + "";
                    break;
                case BLANK: //空值
                    value = "";
                    break;
                case ERROR: //故障
                    value = "非法字符";
                    break;
                default:
                    value = "未知类型";
                    break;
            }
        }
        return value.trim();
    }


}
