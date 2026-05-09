package com.example.XO;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.XO.ClientSideNetwork.NetworkInterface;
import com.example.XO.ClientSideNetwork.NetworkJsonParser;
import com.example.XO.ClientSideNetwork.StatusCode;
import com.example.XO.Model.Player;

import jakarta.servlet.http.HttpSession;


@Controller
public class LoginController {

    @GetMapping("/")
    public String showLoginPage() {
        return "login.html"; 
    }

    @PostMapping("/perform_login")
    public String processLogin(@RequestParam String username, HttpSession session) {
        try {
            NetworkInterface networkInterface = new NetworkInterface("localhost", 1234);
            StatusCode loginStatus = networkInterface.Login(username);
            networkInterface.close();
            if (loginStatus != null && loginStatus.code == 200) {
                Player player = NetworkJsonParser.ParseJsonToData(loginStatus.JsonData, Player.class);
                session.setAttribute("currentPlayer", player);
                
                return "redirect:/history?userId=" + player.id; 
            } else {
                 return "redirect:/?error=Invalid%20credentials"; 
            }
        } catch(Exception ex) {
            System.out.println("Error connecting to server: " + ex.getMessage());
            return "redirect:/?error=Connection%20failed";
        }
    }
}