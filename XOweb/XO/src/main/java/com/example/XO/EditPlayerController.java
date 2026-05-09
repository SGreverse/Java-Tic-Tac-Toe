package com.example.XO;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.XO.ClientSideNetwork.NetworkInterface;
import com.example.XO.ClientSideNetwork.NetworkJsonParser;
import com.example.XO.ClientSideNetwork.StatusCode;
import com.example.XO.Model.Player;

import jakarta.servlet.http.HttpSession;

@Controller
public class EditPlayerController {


    @GetMapping("/edit_player")
    public String showEditPlayerPage(HttpSession session, Model model) {
        if (session.getAttribute("currentPlayer") == null) {
            return "redirect:/";
        }
        model.addAttribute("currentPlayer", session.getAttribute("currentPlayer"));
        return "edit_player.html"; 
    }

    @PostMapping("/save_changes")
    public String saveChanges(@ModelAttribute("currentPlayer") Player updatedPlayer, HttpSession session) {
        try{
            if (updatedPlayer != null) {
                NetworkInterface networkInterface = new NetworkInterface("localhost", 1234);
                StatusCode status = networkInterface.UpdatePlayer(updatedPlayer);
                networkInterface.close();
                if(status != null && status.code != 200) {
                    return "redirect:/edit_player?status=failed to update player";
                }
                Player playerFromServer = NetworkJsonParser.ParseJsonToData(status.JsonData, Player.class);
                session.setAttribute("currentPlayer", playerFromServer);

                return "redirect:/edit_player?status=successfully updated player";
            }
            return "redirect:/edit_player?status=invalid player data";

        } catch(Exception ex) {
            return "redirect:/edit_player?status=couldnt connect to server";
        }

    }
}
