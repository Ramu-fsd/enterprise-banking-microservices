package com.ram.fintech.platform.account;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/accounts")
public class AccountController {
 private final AccountQueryService service;
 public AccountController(AccountQueryService service){this.service=service;}
 @GetMapping("/{id}") public AccountSummary get(@PathVariable Long id){return service.get(id);}
}
