package com.gal.afiliaciones.application.service.contract;

import com.gal.afiliaciones.infrastructure.dto.contract.ContractEmployerResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.contract.RequestStep1ContractPilaDTO;

import java.util.List;

public interface ContractService {

    List<ContractEmployerResponseDTO> findContractsByEmployer(String identificationType, String identificationNumber);
    Object getStep1Pila(RequestStep1ContractPilaDTO request);

}
