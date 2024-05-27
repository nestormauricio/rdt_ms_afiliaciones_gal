package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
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

    /**
     * View a user's data by document type and number.
     * If it is not in the local database, try to check with the National Registry if applicable.
     *
     * @param identificationType   User's document type.
     * @param identification User's document number.
     * @return User data or message not found.
     */
    @GetMapping("/consulting/{identificationType}/{identification}")
    public ResponseEntity<?> consultUser(@PathVariable String identificationType, @PathVariable String identification) {
        UserPreRegisterDto userPreRegisterDto = iUserRegisterService.consultUser(identificationType, identification);
        return ResponseEntity.ok(userPreRegisterDto);
    }

    /**
     * Register a new user in the system. If the data comes from the Registry, verify first and then save.
     *
     * @param userPreRegisterDto User data to be recorded.
     * @return Registered user or error message if something goes wrong.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Validated @RequestBody UserPreRegisterDto userPreRegisterDto) {
        User user = iUserRegisterService.userPreRegister(userPreRegisterDto);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/registerpassword")
    public ResponseEntity<?> registerPassword(@Valid @RequestBody UpdatePasswordDTO registerPassword) {
        return ResponseEntity.ok().body(iUserRegisterService.registerPassword(registerPassword));

    }

    @GetMapping("/registry/{identification}")
    public ResponseEntity<?> getByIdentification(@PathVariable String identification){
        return ResponseEntity.ok().body(iUserRegisterService.getByIdentification(identification));
    }
}
