package com.jParty.jParty.Controller;


import com.jParty.jParty.Handler.AudioStreamWebSocketHandler;
import com.jParty.jParty.Service.AudioCaptureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

@Controller
public class WebController {

    @Autowired
    private  AudioCaptureService audioCaptureService;
    @Autowired
    private  AudioStreamWebSocketHandler webSocketHandler;

    public WebController(AudioCaptureService audioCaptureService,
                         AudioStreamWebSocketHandler webSocketHandler) {
        this.audioCaptureService = audioCaptureService;
        this.webSocketHandler = webSocketHandler;
    }

    @GetMapping("/")
    public String index(Model model) {
        try {
            String ipAddress = InetAddress.getLocalHost().getHostAddress();
            model.addAttribute("ipAddress", ipAddress);
        } catch (UnknownHostException e) {
            model.addAttribute("ipAddress", "localhost");
        }
        return "index";
    }

    @GetMapping("/api/status")
    @ResponseBody
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("capturing", audioCaptureService.isCapturing());
        status.put("connectedClients", webSocketHandler.getConnectedClients());
        return status;
    }

    @GetMapping("/admin")
    public String adminDashboard() {
        return "admin";
    }
}