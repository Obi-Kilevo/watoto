package com.obi.watoto.ControllerClass;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicReference;

@Controller
@RequestMapping("/times")
public class TimeController {

    private final AtomicReference<LocalTime> breakTime = new AtomicReference<>(LocalTime.of(10, 30));
    private final AtomicReference<LocalTime> classOverTime = new AtomicReference<>(LocalTime.of(12, 0));
    private final AtomicReference<String> currentStatus = new AtomicReference<>("Class Running");

    @GetMapping("/schedule")
    public String showSchedule(Model model) {
        model.addAttribute("breakTime", breakTime.get());
        model.addAttribute("classOverTime", classOverTime.get());
        model.addAttribute("currentStatus", currentStatus.get());
        return "MyBelovedTwins/time/schedule";
    }

    @PostMapping("/set-times")
    @ResponseBody
    public String setTimes(@RequestParam String breakTimeInput,
                           @RequestParam String classOverInput) {
        try {
            breakTime.set(LocalTime.parse(breakTimeInput));
            classOverTime.set(LocalTime.parse(classOverInput));
            return "Times updated successfully!";
        } catch (Exception e) {
            return "Error: Invalid time format. Use HH:mm (e.g., 10:30)";
        }
    }

    @GetMapping("/check-time")
    @ResponseBody
    public TimeResponse checkCurrentTime() {
        LocalTime now = LocalTime.now();
        LocalTime breakT = breakTime.get();
        LocalTime overT = classOverTime.get();

        String status;
        if (now.isBefore(breakT)) {
            status = "Class Running - Break at: " + breakT;
        } else if (now.isBefore(overT)) {
            status = "BREAK TIME - Class over at: " + overT;
        } else {
            status = "CLASS OVER - Well done! 🎉";
        }

        currentStatus.set(status);

        return new TimeResponse(status, now.toString(),
                breakT.toString(), overT.toString());
    }

    // Helper class for JSON response
    public static class TimeResponse {
        public String status;
        public String currentTime;
        public String breakTime;
        public String classOverTime;

        public TimeResponse(String status, String currentTime, String breakTime, String classOverTime) {
            this.status = status;
            this.currentTime = currentTime;
            this.breakTime = breakTime;
            this.classOverTime = classOverTime;
        }
    }
}