package com.gal.afiliaciones.infrastructure.controller.notifications;

import com.gal.afiliaciones.application.service.affiliate.FiledWebSocketService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class NotificationsController {

    private final FiledWebSocketService filedWebSocketService;

    private static final String FILED_NUMBER = "numberFiled";

    @PostMapping("/userConnect")
    public void userConnect(@RequestBody Map<String, String> numberFiled){
        filedWebSocketService.connectUser(numberFiled.get(FILED_NUMBER), "connected");
    }

    @PostMapping("/officialConnect")
    public void officialConnect(@RequestBody Map<String, String> numberFiled){
        filedWebSocketService.connectOfficial(numberFiled.get(FILED_NUMBER), "connected");
    }

    @PostMapping("/userDisconnect")
    public void userDisconnect(@RequestBody Map<String, String> numberFiled){
        filedWebSocketService.connectUser(numberFiled.get(FILED_NUMBER), "disconnected");
    }

    @PostMapping("/officialDisconnect")
    public void officialDisconnect(@RequestBody Map<String, String> numberFiled){
        filedWebSocketService.connectOfficial(numberFiled.get(FILED_NUMBER), "disconnected");
    }


}
