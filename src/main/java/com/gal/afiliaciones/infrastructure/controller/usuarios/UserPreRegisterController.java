package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import jakarta.validation.Valid;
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
    private final GlobalExceptionHandler globalExceptionHandler;

    /**
     * View a user's data by document type and number.
     * If it is not in the local database, try to check with the National Registry if applicable.
     *
     * @param identificationType   User's document type.
     * @param identification User's document number.
     * @return User data or message not found.
     */
    @GetMapping("/consult/{identificationType}/{identification}")
    public ResponseEntity<?> consultUser(@PathVariable String identificationType, @PathVariable String identification) {
        try {
            UserPreRegisterDto userPreRegisterDto = iUserRegisterService.consultUser(identificationType, identification);
            return ResponseEntity.ok(userPreRegisterDto);
        } catch (IllegalStateException e) {
            return globalExceptionHandler.handleIllegalStateException(e);
        }
    }

    /**
     * Register a new user in the system. If the data comes from the Registry, verify first and then save.
     *
     * @param userPreRegisterDto User data to be recorded.
     * @return Registered user or error message if something goes wrong.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Validated @RequestBody UserPreRegisterDto userPreRegisterDto) {
        try {
            User user = iUserRegisterService.userPreRegister(userPreRegisterDto);
            return ResponseEntity.ok(user);
        } catch (IllegalStateException e) {
            return globalExceptionHandler.handleIllegalStateException(e);
        }
    }

    @PutMapping("/registerpassword")
    public ResponseEntity<?> registerPassword(@Valid @RequestBody UpdatePasswordDTO registerPassword) {

        try {
            return ResponseEntity.ok().body(iUserRegisterService.registerPassword(registerPassword));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("/registry/{identification}")
    public ResponseEntity<?> getByIdentification(@PathVariable String identification){
        return ResponseEntity.ok().body(iUserRegisterService.getByIdentification(identification));
    }
}
