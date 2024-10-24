package com.gal.afiliaciones.infrastructure.controller.notifications;

import com.gal.afiliaciones.application.service.affiliate.FiledWebSocketService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class NotificationsController {

    private final FiledWebSocketService filedWebSocketService;

    @PostMapping("/userConnect")
    public void userConnect(@RequestBody String numberFiled){
        filedWebSocketService.connectUser(numberFiled, "connected");
    }

    @PostMapping("/officialConnect")
    public void officialConnect(@RequestBody String numberFiled){
        filedWebSocketService.connectOfficial(numberFiled, "connected");
    }

    @PostMapping("/userDisconnect")
    public void userDisconnect(@RequestBody String numberFiled){
        filedWebSocketService.connectUser(numberFiled, "disconnected");
    }

    @PostMapping("/officialDisconnect")
    public void officialDisconnect(@RequestBody String numberFiled){
        filedWebSocketService.connectOfficial(numberFiled, "disconnected");
    }


}
