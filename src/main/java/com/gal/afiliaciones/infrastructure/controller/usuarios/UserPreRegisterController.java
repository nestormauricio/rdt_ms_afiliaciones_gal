package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserPreRegisterController {

    private final IUserRegisterService iUserRegisterService;
    /**
     * View a user's data by document type and number.
     * If it is not in the local database, try to check with the National Registry if applicable.
     * @param documentType User's document type.
     * @param documentNumber User's document number.
     * @return User data or message not found.
     */
    @GetMapping("/consult/{documentType}/{documentNumber}")
    public ResponseEntity<?> consultUser(@PathVariable DocumentTypeEnumExclNI documentType, @PathVariable String documentNumber) {
        try {
            UserPreRegisterDto userPreRegisterDto = iUserRegisterService.consultUser(documentType, documentNumber);
            return ResponseEntity.ok(userPreRegisterDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Constant.ERROR_CONSULT_USER + e.getMessage());
        }
    }

    /**
     * Register a new user in the system. If the data comes from the Registry, verify first and then save.
     * @param userPreRegisterDto User data to be recorded.
     * @return Registered user or error message if something goes wrong.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Validated @RequestBody UserPreRegisterDto userPreRegisterDto) {
        try {
            User user = iUserRegisterService.userPreRegister(userPreRegisterDto);
            return ResponseEntity.ok(user);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Constant.ERROR_REGISTER_USER + e.getMessage());
        }
    }
    /**
     * View a user's data by and document number.
     * If it is not in the local database, try to check with the National Registry if applicable.
     * @param documentNumber User's document number.
     * @return User data or message not found.
     */
    @GetMapping("/consult/{documentNumber}")
    public ResponseEntity<?> consultRegistry(@PathVariable String documentNumber) {
        try {
            RegistryConsultationDto userPreRegisterDto = iUserRegisterService.consultRegistry(documentNumber);
            return ResponseEntity.ok(userPreRegisterDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Constant.ERROR_CONSULT_USER + e.getMessage());
        }
    }
}
