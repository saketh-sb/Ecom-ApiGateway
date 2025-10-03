package com.example.demo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FallbackController {
	
    @GetMapping("/fallback/products")
    public Mono<String> productServiceFallback() {
        return Mono.just("Service unavailable!");
    }
    
    @GetMapping("/fallback/customers")
    public Mono<String> customerServiceFallback() {
        return Mono.just("Customer Service is currently unavailable. Please try again later.");
    }

    @GetMapping("/fallback/orders")
    public Mono<String> orderServiceFallback() {
        return Mono.just("Order Service is currently unavailable. Please try again later.");
    }
    
}
