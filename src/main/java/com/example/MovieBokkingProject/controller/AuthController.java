package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.Dto.RegisterDto;
import com.example.MovieBokkingProject.entity.Movie;
import com.example.MovieBokkingProject.entity.Role;
import com.example.MovieBokkingProject.entity.User;
import com.example.MovieBokkingProject.repositery.MovieRepository;
import com.example.MovieBokkingProject.repositery.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MovieRepository movieRepo;
    BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();


    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("userDto", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/registeruser")
    public String registerUser(@Valid @ModelAttribute("userDto") RegisterDto userDto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        // Check if email already exists
        if (userRepository.findByEmail(userDto.getEmail()) != null) {
            result.rejectValue("email", null, "Email already exists.");
        }

        // Check if passwords match
        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", null, "Passwords do not match.");
        }

        // If validation errors, return to form with errors
        if (result.hasErrors()) {
            model.addAttribute("userDto", userDto);
            return "register"; // Thymeleaf template name
        }

        // Save the user
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone(userDto.getPhone());
        user.setAddress(userDto.getAddress());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRole(Role.USER); // Default user role

        userRepository.save(user);

        redirectAttributes.addFlashAttribute("success", "Registered successfully!");
        return "redirect:/";
    }

    @GetMapping("/image/{id}")
    @ResponseBody
    public byte[] showImage(@PathVariable Long id) {
        return movieRepo.findById(id).map(Movie::getImage).orElse(null);
    }

    @PostMapping("/create-order")
    @ResponseBody
    public Map<String, Object> createOrder(@RequestParam double amount) throws RazorpayException {
        RazorpayClient client = new RazorpayClient("YOUR_KEY_ID", "YOUR_SECRET");

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int)(amount * 100)); // in paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "order_rcptid_11");

        Order order = client.orders.create(orderRequest);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));
        return response;
    }

}
