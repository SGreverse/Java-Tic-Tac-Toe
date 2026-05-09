package com.example.XO;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.XO.ClientSideNetwork.NetworkInterface;
import com.example.XO.ClientSideNetwork.StatusCode;
import com.example.XO.Model.GameRecord;
import com.example.XO.Model.Player;

import jakarta.servlet.http.HttpSession;

@Controller
public class HistoryController {

    @GetMapping("/history")
    public String showHistoryPage(HttpSession session) {
        // Security Check: If the backpack is empty, kick them out
        if (session.getAttribute("currentPlayer") == null) {
            return "redirect:/";
        }
        return "history"; 
    }

    @GetMapping("/api/my-history")
    @ResponseBody 
    public List<GameRecord> getHistoryData(HttpSession session) {
        
        Player player = (Player) session.getAttribute("currentPlayer");
        
        if (player == null) {
            return new ArrayList<>(); 
        }

        try {
            NetworkInterface networkInterface = new NetworkInterface("localhost", 1234);
            StatusCode status = networkInterface.GetAllGamesOfUser(player.id);
            networkInterface.close();
            if (status != null && status.code == 200) {
                List<GameRecord> history = new com.google.gson.Gson().fromJson(
                    status.JsonData, 
                    new com.google.gson.reflect.TypeToken<List<GameRecord>>(){}.getType()
                );
                return history;
            }
            return new ArrayList<>(); 
            
        } catch (Exception e) {
            System.out.println("Error fetching history: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
}