package com.gal.afiliaciones.application.service.excelprocessingdata;

import com.gal.afiliaciones.infrastructure.dto.ExportDocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.afpeps.FundArlDTO;
import com.gal.afiliaciones.infrastructure.dto.afpeps.FundEpsDTO;
import com.gal.afiliaciones.infrastructure.dto.afpeps.FundPensionDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ErrorFileExcelDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

public interface ExcelProcessingServiceData {

    List<Map<String, Object>> converterExcelToMap(MultipartFile excel) throws IOException;
    <T> List<T> converterMapToClass(List<Map<String, Object>> data, Class<T> clazz) throws IOException;
    <T> List<Integer> findDataDuplicate(List<T> elementos, Function<T, String> getAttribute, ToIntFunction<T> getId);
    ExportDocumentsDTO createDocumentExcelErrors(List<ErrorFileExcelDTO> listErrors);
    List<LinkedHashMap<String, Object>> findByPension();
    List<LinkedHashMap<String, Object>> findByallEPS();
    List<LinkedHashMap<String, Object>> findByARL();

}
