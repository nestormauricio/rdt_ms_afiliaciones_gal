package com.gal.afiliaciones.application.service.excelprocessingdata.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.affiliate.recordloadbulk.DetailRecordLoadBulkService;
import com.gal.afiliaciones.application.service.excelprocessingdata.ExcelProcessingServiceData;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.affiliate.DetailRecordLoadBulk;
import com.gal.afiliaciones.infrastructure.dto.ExportDocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ErrorFileExcelDTO;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ExcelProcessingDataServiceImpl implements ExcelProcessingServiceData {

    private final WebClient webClient;
    private final CollectProperties properties;
    private final DetailRecordLoadBulkService recordLoadBulkService;

    @Override
    public List<Map<String, Object>> converterExcelToMap(MultipartFile excel) throws IOException {

        List<Map<String, Object>> dataList = new ArrayList<>();
        InputStream is = excel.getInputStream();

        try(Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int counterRow = countRow(sheet, 1, sheet.getLastRowNum());

            if(counterRow <= -1)
                throw new AffiliationError("Error al leer el documento cargado.");

            Row headerRow = sheet.getRow(counterRow);

            for (int i = counterRow; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if(row == null)
                    continue;

                Map<String, Object> data = new HashMap<>();
                int numFiled = i;
                ++numFiled;

                for (int j = 0; j < headerRow.getLastCellNum(); j++) {

                    if(headerRow.getCell(j).getStringCellValue().equals(getCellValue(row.getCell(j)))){
                        break;
                    }

                    String columnName = headerRow.getCell(j).getStringCellValue();
                    String nameColumn = columnName(columnName);
                    data.put(nameColumn, getCellValue(row.getCell(j)));

                }


                if(!data.isEmpty()){
                    data.put("ID REGISTRO", numFiled);
                    dataList.add(data);
                }

            }

            return dataList;

        } catch (Exception e) {
            throw new AffiliationError("Error al leer el documento cargado.");
        }
    }

    @Override
    public <T> List<T> converterMapToClass(List<Map<String, Object>> dataMap, Class<T> clazz) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        return dataMap.stream().map(data -> mapper.convertValue(data,clazz)).toList();
    }

    @Override
    public  <T> List<Integer> findDataDuplicate(List<T> elementos, Function<T, String> getAttribute, ToIntFunction<T> getId) {

        // Agrupar por el atributo y contar las ocurrencias
        Map<String, Long> countByAttribute = elementos.stream()
                .collect(Collectors.groupingBy(getAttribute, Collectors.counting()));

        // Filtrar los elementos con el atributo repetido y obtener los ids correspondientes
        return elementos.stream()
                .filter(elemento -> countByAttribute.get(getAttribute.apply(elemento)) > 1)  // Verificar si el atributo se repite
                .map(getId::applyAsInt)  // Mapear a los ids
                .distinct()  // Para que no se repitan los ids
                .toList();
    }

    @Override
    public <T> ExportDocumentsDTO createDocumentExcelErrors(List<T> listErrors){

        try {

            String url = properties.getUrlTransversal().concat("download/exportDataGrid");

            Map<String, Object> data = new HashMap<>();
            data.put("data", listErrors);
            data.put("format", "Excel");
            data.put("prefixNameFile", "ErrorReport");

            return webClient.post()
                    .uri(url)
                    .bodyValue(data)
                    .retrieve()
                    .bodyToMono(ExportDocumentsDTO.class)
                    .onErrorResume(e -> Mono.empty())
                    .block();

        }catch (Exception e){
            throw  new AffiliationError("Error, no se pudo generar el documento con los errores presentados durante la carga masiva");
        }

    }

    @Override
    public List<LinkedHashMap<String, Object>> findByPension(){

        String url = properties.getUrlTransversal().concat("WS_Parametrica_AFP/fondoPensiones");

        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(List.class).block();

    }

    @Override
    public List<LinkedHashMap<String, Object>> findByallEPS(){

        String url = properties.getUrlTransversal().concat("health/allEPS");

        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(List.class).block();

    }

    @Override
    public List<LinkedHashMap<String, Object>> findByARL(){

        String url = properties.getUrlTransversal().concat("occupationriskadministrator/findAll");

        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(List.class).block();

    }

    @Override
    public void saveDetailRecordLoadBulk(List<ErrorFileExcelDTO> dataDetail, Long idRecodLoadBulk) {

        dataDetail.forEach(data -> {

            DetailRecordLoadBulk recordLoadBulk = new DetailRecordLoadBulk();

            BeanUtils.copyProperties(data, recordLoadBulk);
            recordLoadBulk.setIdRecordLoadBulk(idRecodLoadBulk);
            recordLoadBulkService.saveDetail(recordLoadBulk);

        });

    }

    private String columnName(String name){

        name = name.replaceAll("\\(.*?\\)","");
        String[] vec = name.split("\\n");
        return ((vec.length >= 3) ? vec[0].concat(vec[1]) : vec[0]).replace("Obligatorio", "").trim();

    }

    private int countRow(Sheet sheet, int counterRow, int totalRow){

        if(counterRow <= totalRow){

            Row row = sheet.getRow(counterRow);

            for (int j = 0; j < row.getLastCellNum(); j++) {

                if(row.getCell(j).getStringCellValue() != null && !Objects.equals(row.getCell(j).getStringCellValue(),"")){
                    return counterRow;
                }

            }

            return countRow(sheet, ++counterRow, totalRow);
        }

        return -1;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return ""; // Devuelve una cadena vacía para celdas nulas o vacías

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim(); // Devuelve el valor como cadena, eliminando espacios adicionales
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    // Formatear las fechas como cadenas
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // Ajusta el formato según tus necesidades
                    return dateFormat.format(cell.getDateCellValue());
                } else {

                    try{
                        return String.valueOf(Integer.parseInt(String.valueOf(cell.getNumericCellValue())));
                    }catch (Exception e){
                        // Convertir números a cadenas sin formato científico
                        return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue()); // Convierte el valor booleano a cadena
            case FORMULA:
                // Evaluar las fórmulas como cadenas
                try {
                    FormulaEvaluator evaluator = cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
                    return getCellValue(evaluator.evaluateInCell(cell)); // Llama recursivamente para evaluar el resultado
                } catch (Exception e) {
                    return cell.getCellFormula(); // Devuelve la fórmula como texto en caso de error
                }
            default:
                return ""; // Para celdas vacías u otros tipos no manejados
        }
    }


}
