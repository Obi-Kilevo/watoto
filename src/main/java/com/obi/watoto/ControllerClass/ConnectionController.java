package com.obi.watoto.ControllerClass;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/plus")
public class ConnectionController {



    @RequestMapping
    public String connectButton() {
        return "MyBelovedTwins/ClasicButtons/buttons";
    }
}
