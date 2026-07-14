package uangharian;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import repository.ProfileRepository;
import uangharian.model.UserProfile;
import org.springframework.ui.Model;

@Controller
public class AuthController {

    @Autowired
    private ProfileRepository profileRepo;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "setup_profile";
    }
    
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot_password";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session) {

        UserProfile user =
                profileRepo.findByUsernameAndPassword(username, password);

        if (user == null) {
            return "redirect:/login?error";
        }

        session.setAttribute("user", user);

        return "redirect:/";
    }
    
    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String username,
                                 @RequestParam String passwordBaru,
                                 @RequestParam String konfirmasiPassword,
                                 Model model) {

        UserProfile user = profileRepo.findByUsername(username);

        if (user == null) {
            model.addAttribute("error", "Username tidak ditemukan.");
            return "forgot_password";
        }

        if (!passwordBaru.equals(konfirmasiPassword)) {
            model.addAttribute("error", "Konfirmasi password tidak cocok.");
            return "forgot_password";
        }

        user.setPassword(passwordBaru);
        profileRepo.save(user);

        return "redirect:/login?reset";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}