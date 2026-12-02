package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.response.DashboardResponse;
import com.example.bankingmanagement.service.CustomerService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {
    private final CustomerService customerService;
    public CustomerController(CustomerService customerService) { this.customerService = customerService; }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(@AuthenticationPrincipal UserDetails principal) {
        return customerService.getDashboard(principal.getUsername());
    }
}
