package com.gal.afiliaciones.application.service.employeeupdateinfo.impl;

import com.gal.afiliaciones.application.service.employeeupdateinfo.IUpdateInfoEmployeeInfoService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dto.employeeupdateinfo.UpdateInfoEmployeeIndependentRequest;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateInfoEmployeeInfoServiceImpl implements IUpdateInfoEmployeeInfoService {


    private final AffiliationDependentRepository dependentRepository;
    private final EmailService emailService;

    @Override
    public String updateInfoEmployeeIndependet(UpdateInfoEmployeeIndependentRequest request) throws MessagingException, IOException {

        Optional<AffiliationDependent> optionalWorker = dependentRepository.findByFiledNumber(request.getFiledNumer());

        if (optionalWorker.isEmpty()) {
            throw new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND);
        }

        AffiliationDependent worker = optionalWorker.get();

        updateWorkerDetails(worker, request);

        sendEmail(worker);

        return "Actualización exitosa, La actualización de los datos se ha registrado correctamente";
    }

    private void updateWorkerDetails(AffiliationDependent worker, UpdateInfoEmployeeIndependentRequest request) {
        worker.setIdDepartment(Long.valueOf((request.getDepartment())));
        worker.setIdCity(Long.valueOf(request.getCity()));
        worker.setIdMainStreet(Long.valueOf(request.getMainStreet()));
        worker.setIdNumberMainStreet(Long.valueOf(request.getMainStreetNumber()));
        worker.setIdLetter1MainStreet(Long.valueOf(request.getMainStreetLetter1()));
        worker.setIdLetter2MainStreet(Long.valueOf(request.getMainStreetLetter2()));
        worker.setIsBis(request.isBis());
        worker.setIdCardinalPointMainStreet(Long.valueOf(request.getMainStreetDirection()));
        worker.setIdNum1SecondStreet(request.getIdNum1SecondStreet());
        worker.setIdLetterSecondStreet(request.getIdLetterSecondStreet());
        worker.setIdLetterSecondStreet(request.getIdNum2SecondStreet());
        worker.setIdCardinalPoint2(request.getIdCardinalPoint2());
        worker.setIdHorizontalProperty1(request.getAdditionalHorizontalProperty1());
        worker.setIdNumHorizontalProperty1(request.getAdditionalHorizontalProperty1Number());
        worker.setIdHorizontalProperty2(request.getAdditionalHorizontalProperty2());
        worker.setIdNumHorizontalProperty2(request.getAdditionalHorizontalProperty2Number());
        worker.setIdHorizontalProperty3(request.getAdditionalHorizontalProperty3());
        worker.setIdNumHorizontalProperty3(request.getAdditionalHorizontalProperty3Number());
        worker.setIdHorizontalProperty4(request.getAdditionalHorizontalProperty4());
        worker.setIdNumHorizontalProperty4(request.getAdditionalHorizontalProperty4Number());
        worker.setAddress(request.getFullAddress());
        worker.setPhone1(request.getPrimaryPhone());
        worker.setPhone2(request.getSecondaryPhone());
        worker.setEmail(request.getEmail());
        worker.setHealthPromotingEntity(request.getHealthPromoterEntity());
        worker.setPensionFundAdministrator(request.getPensionFund());
    }

    private void sendEmail(@NotNull AffiliationDependent worker) throws MessagingException, IOException {
        EmailDataDTO emailDto = buildEmailData(worker);
        emailService.sendSimpleMessage(emailDto, "Actualización de datos trabajador independiente");
    }

    private EmailDataDTO buildEmailData(AffiliationDependent worker) {
        EmailDataDTO emailDto = new EmailDataDTO();
        emailDto.setDestinatario(worker.getEmail());

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", worker.getFirstName() + " " + worker.getSecondName());
        data.put("currentDate", LocalDate.now());

        emailDto.setPlantilla("plantilla-actualizacion-datos-trabajador-independiente.html");
        emailDto.setDatos(data);

        return emailDto;
    }




}